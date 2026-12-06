(ns bosslint.linter.eastwood-test
  (:require [babashka.fs :as fs]
            [bosslint.linter :as linter]
            [bosslint.linter.eastwood :as e]
            [bosslint.process :as process]
            [clojure.string :as string]
            [clojure.test :refer [are deftest is testing]]))

(deftest path->ns-test
  (are [path ns] (= (#'e/path->ns path) ns)
    "src/foo/bar/foobar.clj"                    "foo.bar.foobar"
    "src/foo/bar/foobar.cljc"                   "foo.bar.foobar"
    "test/foo/bar/foobar_test.clj"              "foo.bar.foobar-test"
    "src/foo/foo_bar/foobar.clj"                "foo.foo-bar.foobar"
    "src/clj/foo/bar/foobar.clj"                "foo.bar.foobar"
    "src/cljc/foo/bar/foobar.cljc"              "foo.bar.foobar"
    "dev/clj/dev.clj"                           "dev"
    "src/main/clojure/foo/bar/foobar.clj"       "foo.bar.foobar"
    "test/main/clojure/foo/bar/foobar_test.clj" "foo.bar.foobar-test")
  (are [path] (nil? (#'e/path->ns path))
    "src/foo/bar/foobar.cljs"
    "src/cljs/foo/bar/foobar.cljs"))

(deftest lint-test
  (fs/with-temp-dir [tmp {:prefix "bosslint-eastwood"}]
    (let [dir (fs/canonicalize tmp)
          sub-dir (fs/create-dirs (fs/path dir "src" "foo"))
          calls (atom [])]
      (process/exec {:dir (str dir)} "git" "init" "-q" "--template=")
      (spit (fs/file dir "deps.edn")
            (pr-str {:aliases {:dev {:extra-paths ["dev"]}}}))
      (with-redefs [process/command-exists? #{"clojure"}
                    linter/leiningen-project? (constantly false)
                    linter/clojure-project? (constantly true)
                    process/run (fn [& args]
                                  (swap! calls conj
                                         {:dir process/*working-directory*
                                          :args (vec args)})
                                  0)]
        (binding [process/*working-directory* (str sub-dir)]
          (testing "runs Eastwood at the top directory of the repository"
            (is (= :success
                   (linter/lint :linter/eastwood
                                {:files [{:git-path "src/foo/bar.clj"}]}
                                {:version "1.4.3"})))
            (let [[{run-dir :dir, args :args}] @calls]
              (is (= 1 (count @calls)))
              (is (= (str dir) run-dir))
              (is (= "clojure" (first args)))
              (is (some #(string/includes? % "jonase/eastwood {:mvn/version \"1.4.3\"}")
                        args))
              (is (some #{"-M:dev:eastwood"} args))
              (is (= '(foo.bar)
                     (:namespaces (read-string (last args))))))))))))
