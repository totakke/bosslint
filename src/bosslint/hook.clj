(ns bosslint.hook
  (:require [bosslint.git :as git]
            [bosslint.process :as process]
            [clojure.java.io :as io]
            [clojure.string :as string])
  (:import [java.io File]))

(def ^:private default-script
  "#!/bin/sh

exec bosslint check :staged
")

(def ^:private allow-warnings-script
  "#!/bin/sh

bosslint check :staged
status=$?

[ $status -eq 2 ] && exit 0
exit $status
")

(def ^:private default-snippet
  "bosslint check :staged || exit $?
")

(def ^:private allow-warnings-snippet
  "bosslint check :staged
status=$?
[ $status -eq 0 ] || [ $status -eq 2 ] || exit $status
")

(defn hook-script
  [{:keys [allow-warnings]}]
  (if allow-warnings allow-warnings-script default-script))

(defn hook-snippet
  "Returns shell lines that can be added anywhere in an existing hook."
  [{:keys [allow-warnings]}]
  (if allow-warnings allow-warnings-snippet default-snippet))

(defn- indent [s]
  (->> (string/split-lines s)
       (map #(str "  " %))
       (string/join \newline)))

(defn- hook-file
  ^File []
  (let [dir (io/file (git/hooks-dir))
        dir (if (.isAbsolute dir)
              dir
              (io/file process/*working-directory* dir))]
    (io/file dir "pre-commit")))

(defn install
  "Installs a Git pre-commit hook running `bosslint check :staged`. Throws an
  exception if a hook already exists unless `:force` is true. Returns the
  installed hook file."
  [{:keys [force] :as options}]
  (let [f (.getCanonicalFile (hook-file))]
    (when (and (.exists f) (not force))
      (throw (ex-info (str "Hook already exists: " f "\n"
                           "\n"
                           "To run Bosslint from the existing hook, add the following lines to it:\n"
                           "\n"
                           (indent (hook-snippet options)) "\n"
                           "\n"
                           "Or use --force to overwrite it.")
                      {:status 1})))
    (io/make-parents f)
    (spit f (hook-script options))
    (.setExecutable f true false)
    f))
