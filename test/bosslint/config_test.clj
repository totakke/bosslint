(ns bosslint.config-test
  (:require [babashka.fs :as fs]
            [bosslint.config :as config]
            [bosslint.test-helper :refer [write!]]
            [clojure.test :refer [are deftest is testing]]))

(deftest merge-configs-test
  (is (= {:a {:disabled? true, :version "2"}
          :b {:command-options ["--new"]}
          :c {:disabled? true}}
         (config/merge-configs
          {:a {:disabled? false, :version "2"}
           :b {:command-options ["--old" "--older"]}}
          {:a {:disabled? true}
           :b {:command-options ["--new"]}
           :c {:disabled? true}})))
  (testing "returns an empty map without configs"
    (is (= {} (config/merge-configs)))
    (is (= {} (config/merge-configs nil)))
    (is (= {} (config/merge-configs {} {}))))
  (testing "ignores empty and nil configs"
    (are [configs] (= {:a {:disabled? true}}
                      (apply config/merge-configs configs))
      [{} {:a {:disabled? true}}]
      [{:a {:disabled? true}} {}]
      [nil {:a {:disabled? true}}]
      [{:a {:disabled? true}} nil])))

(deftest load-config-test
  (fs/with-temp-dir [tmp {:prefix "bosslint-config"}]
    (let [dir (fs/canonicalize tmp)
          user-dir (fs/file dir "user")
          project-dir (fs/file dir "project")
          other-file (fs/file dir "other.edn")]
      (write! user-dir "config.edn"
              (pr-str {:cljfmt {:disabled? true, :version "0.13.0"}
                       :eastwood {:disabled? true}}))
      (write! project-dir ".bosslint/config.edn"
              (pr-str {:cljfmt {:disabled? false}
                       :yamllint {:command-options ["--strict"]}}))
      (spit other-file (pr-str {:yamllint {:disabled? true}}))
      (with-redefs [config/user-config-dirs (constantly [user-dir])]
        (testing "loads only the user config outside a project"
          (is (= {:cljfmt {:disabled? true, :version "0.13.0"}
                  :eastwood {:disabled? true}}
                 (config/load-config))))
        (testing "merges the project config over the user config"
          (is (= {:cljfmt {:disabled? false, :version "0.13.0"}
                  :eastwood {:disabled? true}
                  :yamllint {:command-options ["--strict"]}}
                 (config/load-config {:project-dir project-dir}))))
        (testing "ignores a project without a config"
          (is (= {:cljfmt {:disabled? true, :version "0.13.0"}
                  :eastwood {:disabled? true}}
                 (config/load-config {:project-dir (fs/file dir "none")}))))
        (testing "loads only :file if given"
          (is (= {:yamllint {:disabled? true}}
                 (config/load-config {:file (str other-file)
                                      :project-dir project-dir})))))
      (testing "loads the same file only once"
        (let [read-files (atom [])
              read-config config/read-config]
          (with-redefs [config/user-config-dirs
                        (constantly [(fs/file project-dir ".bosslint")])
                        config/read-config (fn [file]
                                             (swap! read-files conj file)
                                             (read-config file))]
            (config/load-config {:project-dir project-dir})
            (is (= 1 (count @read-files))))))
      (testing "returns an empty map without any config"
        (with-redefs [config/user-config-dirs (constantly [])]
          (is (= {} (config/load-config {:project-dir (fs/file dir "none")})))))
      (testing "treats an empty config as an empty map"
        (let [empty-dir (fs/file dir "empty")]
          (write! empty-dir "config.edn" ";; no settings\n")
          (with-redefs [config/user-config-dirs (constantly [empty-dir])]
            (is (= {} (config/load-config)))
            (is (= {:cljfmt {:disabled? false}
                    :yamllint {:command-options ["--strict"]}}
                   (config/load-config {:project-dir project-dir}))))
          (is (= {} (config/load-config
                     {:file (str (fs/file empty-dir "config.edn"))}))))))))
