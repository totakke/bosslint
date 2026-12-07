(ns bosslint.git-test
  (:require [babashka.fs :as fs]
            [bosslint.git :as git]
            [bosslint.test-helper :refer [git! with-git-repo write!]]
            [clojure.test :refer [deftest is testing]]))

(defn- commit! [dir msg]
  (git! dir "commit" "-q" "--no-verify" "--allow-empty" "-m" msg))

(deftest load-repo-test
  (with-git-repo [dir]
    (write! dir "src/foo/bar.clj" "")
    (testing "finds the repository from a subdirectory"
      (is (= (str dir)
             (git/top-dir (git/load-repo (str (fs/path dir "src" "foo"))))))))
  (fs/with-temp-dir [dir {:prefix "bosslint-git"}]
    (testing "throws outside a repository"
      (let [e (is (thrown? clojure.lang.ExceptionInfo
                           (git/load-repo (str dir))))]
        (is (re-find #"not a git repository" (ex-message e)))
        (is (= 128 (:status (ex-data e))))))))

(deftest ls-files-test
  (with-git-repo [dir]
    (write! dir "a.clj" "")
    (write! dir "src/b.clj" "")
    (git! dir "add" "a.clj" "src/b.clj")
    (commit! dir "init")
    (write! dir "staged.clj" "")
    (git! dir "add" "staged.clj")
    (write! dir "untracked.clj" "")
    (is (= #{"a.clj" "src/b.clj" "staged.clj"}
           (set (git/ls-files (git/load-repo (str dir))))))))

(deftest diff-test
  (with-git-repo [dir]
    (doseq [f ["modified.clj" "staged.clj" "deleted.clj" "old.clj"]]
      (write! dir f f))
    (git! dir "add" ".")
    (commit! dir "first")
    (write! dir "added.clj" "")
    (git! dir "mv" "old.clj" "new.clj")
    (git! dir "add" "added.clj")
    (commit! dir "second")
    (write! dir "staged.clj" "changed")
    (git! dir "add" "staged.clj")
    (write! dir "modified.clj" "changed")
    (fs/delete (fs/file dir "deleted.clj"))
    (write! dir "untracked.clj" "")
    (let [repo (git/load-repo (str dir))]
      (testing "compares the index with the working tree"
        (is (= #{"modified.clj"} (set (git/diff repo nil nil)))))
      (testing "compares a ref with the working tree"
        (is (= #{"modified.clj" "staged.clj"}
               (set (git/diff repo "HEAD" nil)))))
      (testing "compares two refs, including renamed files"
        (is (= #{"added.clj" "new.clj"}
               (set (git/diff repo "HEAD~1" "HEAD")))))
      (testing "throws on an unknown ref"
        (let [e (is (thrown? clojure.lang.ExceptionInfo
                             (git/diff repo "no-such-ref" nil)))]
          (is (re-find #"unknown revision" (ex-message e)))
          (is (= 128 (:status (ex-data e)))))))))

(deftest diff-cached-test
  (with-git-repo [dir]
    (testing "returns staged files on an unborn branch"
      (write! dir "a.clj" "")
      (git! dir "add" "a.clj")
      (is (= ["a.clj"] (git/diff-cached (git/load-repo (str dir))))))
    (testing "returns only staged files"
      (commit! dir "init")
      (write! dir "a.clj" "changed")
      (write! dir "b.clj" "")
      (git! dir "add" "b.clj")
      (write! dir "untracked.clj" "")
      (is (= ["b.clj"] (git/diff-cached (git/load-repo (str dir))))))))

(deftest hooks-dir-test
  (with-git-repo [dir]
    (let [hooks-dir #(git/hooks-dir (git/load-repo (str %)))]
      (testing "defaults to .git/hooks"
        (is (= (str (fs/path dir ".git" "hooks")) (hooks-dir dir))))
      (testing "resolves a relative core.hooksPath against the working tree"
        (git! dir "config" "core.hooksPath" ".githooks")
        (is (= (str (fs/path dir ".githooks")) (hooks-dir dir))))
      (testing "uses an absolute core.hooksPath as is"
        (git! dir "config" "core.hooksPath" "/opt/hooks")
        (is (= "/opt/hooks" (hooks-dir dir))))
      (testing "expands ~ in core.hooksPath"
        (git! dir "config" "core.hooksPath" "~/hooks")
        (is (= (str (fs/path (System/getProperty "user.home") "hooks"))
               (hooks-dir dir))))
      (testing "uses the common directory in a linked worktree"
        (git! dir "config" "--unset" "core.hooksPath")
        (commit! dir "init")
        (fs/with-temp-dir [tmp {:prefix "bosslint-git-wt"}]
          (let [wt (fs/path (fs/canonicalize tmp) "wt")]
            (git! dir "worktree" "add" "-q" (str wt))
            (is (= (str (fs/path dir ".git" "hooks")) (hooks-dir wt)))))))))
