(ns bosslint.config
  (:require [clojure.edn :as edn]
            [clojure.java.io :as io])
  (:import java.io.File))

(def config-filename "config.edn")

(def project-config-dirname ".bosslint")

(defn- user-config-dirs []
  [(io/file (System/getenv "XDG_CONFIG_HOME") "bosslint")
   (io/file (System/getProperty "user.home") ".config" "bosslint")
   (io/file (System/getProperty "user.home") ".bosslint")])

(defn find-config-file
  "Returns the first user configuration file found, or nil."
  []
  (->> (user-config-dirs)
       (map #(io/file % config-filename))
       (filter File/.isFile)
       first))

(defn find-project-config-file
  "Returns `.bosslint/config.edn` in project-dir if it exists, or nil."
  [project-dir]
  (let [f (io/file project-dir project-config-dirname config-filename)]
    (when (.isFile f)
      f)))

(defn read-config
  "Reads a configuration file. Returns an empty map if the file has no
  content."
  [file]
  (or (edn/read-string (slurp file)) {}))

(defn merge-configs
  "Merges configs from left to right. Each linter config is merged shallowly,
  so a later option replaces an earlier one as a whole. nil configs are
  ignored. Always returns a map."
  [& configs]
  (apply merge-with
         (fn [a b] (if (and (map? a) (map? b)) (merge a b) b))
         {}
         configs))

(defn load-config
  "Loads `:file` only if given. Otherwise, loads the user configuration file
  and merges the project configuration file, `.bosslint/config.edn` in
  `:project-dir`, over it. Returns an empty map if no configuration file
  exists."
  ([]
   (load-config {}))
  ([{:keys [file project-dir]}]
   (if file
     (read-config file)
     (->> [(find-config-file)
           (some-> project-dir find-project-config-file)]
          (remove nil?)
          (map #(.getCanonicalFile ^File %))
          distinct
          (map read-config)
          (apply merge-configs)))))
