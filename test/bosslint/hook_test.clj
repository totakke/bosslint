(ns bosslint.hook-test
  (:require [babashka.fs :as fs]
            [bosslint.hook :as hook]
            [bosslint.process :as process]
            [clojure.string :as string]
            [clojure.test :refer [deftest is testing]]))

(deftest install-test
  (fs/with-temp-dir [dir {:prefix "bosslint-hook"}]
    (process/exec {:dir (str dir)} "git" "init" "-q" "--template=")
    (let [hook-file (fs/file dir ".git" "hooks" "pre-commit")]
      (binding [process/*working-directory* (str dir)]
        (testing "installs an executable pre-commit hook"
          (is (= (.getCanonicalFile hook-file) (hook/install {})))
          (is (.canExecute hook-file))
          (is (string/includes? (slurp hook-file) "exec bosslint check :staged")))
        (testing "refuses to overwrite an existing hook"
          (is (thrown-with-msg? clojure.lang.ExceptionInfo #"Hook already exists"
                                (hook/install {})))
          (is (thrown-with-msg? clojure.lang.ExceptionInfo
                                #"(?m)^  bosslint check :staged \|\| exit \$\?$"
                                (hook/install {})))
          (is (thrown-with-msg? clojure.lang.ExceptionInfo
                                #"(?m)^  \[ \$status -eq 0 \] \|\| \[ \$status -eq 2 \]"
                                (hook/install {:allow-warnings true}))))
        (testing "overwrites an existing hook with :force"
          (hook/install {:force true, :allow-warnings true})
          (is (string/includes? (slurp hook-file) "[ $status -eq 2 ] && exit 0")))))))
