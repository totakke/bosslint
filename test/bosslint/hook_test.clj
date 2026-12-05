(ns bosslint.hook-test
  (:require [bosslint.hook :as hook]
            [bosslint.process :as process]
            [clojure.java.io :as io]
            [clojure.string :as string]
            [clojure.test :refer [deftest is testing]])
  (:import [java.nio.file Files]
           [java.nio.file.attribute FileAttribute]))

(defn- temp-git-repo []
  (let [dir (.toFile (Files/createTempDirectory "bosslint-hook"
                                                (make-array FileAttribute 0)))]
    (process/exec {:dir (str dir)} "git" "init" "-q" "--template=")
    dir))

(deftest install-test
  (let [dir (temp-git-repo)
        hook-file (io/file dir ".git" "hooks" "pre-commit")]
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
        (is (string/includes? (slurp hook-file) "[ $status -eq 2 ] && exit 0"))))))
