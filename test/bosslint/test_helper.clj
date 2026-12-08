(ns bosslint.test-helper
  (:require [babashka.fs :as fs]
            [bosslint.process :as process]))

(defn git!
  "Runs a git command in dir, isolated from the user's identity and signing
  settings."
  [dir & args]
  (apply process/exec {:dir (str dir)}
         "git" "-c" "user.name=bosslint" "-c" "user.email=bosslint@example.com"
         "-c" "commit.gpgsign=false" args))

(defn write!
  "Writes content to path relative to dir, creating parent directories."
  [dir path content]
  (let [f (fs/file dir path)]
    (fs/create-dirs (fs/parent f))
    (spit f content)))

(defmacro with-git-repo
  "Binds dir to the canonical path of a temporary, initialized Git repository,
  which is deleted after body."
  [[dir] & body]
  `(fs/with-temp-dir [tmp# {:prefix "bosslint-test"}]
     (let [~dir (fs/canonicalize tmp#)]
       (git! ~dir "init" "-q" "--template=" "-b" "main")
       ~@body)))
