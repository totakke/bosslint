(ns bosslint.linter.eslint
  (:require [bosslint.git :as git]
            [bosslint.linter :as linter :refer [deflinter]]
            [bosslint.process :as process]
            [clojure.java.io :as io]
            [io.aviso.ansi :as ansi]))

(def ^:private config-files
  (map #(str "eslint.config." %) ["js" "mjs" "cjs" "ts" "mts" "cts"]))

(defn- top-dir []
  (git/top-dir (git/load-repo process/*working-directory*)))

(defn config-exists?
  [dir]
  (boolean (some #(.isFile (io/file dir %)) config-files)))

(defn eslint-command
  [dir]
  (let [local (io/file dir "node_modules" ".bin" "eslint")]
    (cond
      (.canExecute local) (.getPath local)
      (process/command-exists? "eslint") "eslint"
      :else nil)))

(deflinter :linter/eslint
  (name [] "ESLint")

  (files [file-group _]
    (when (config-exists? (top-dir))
      (linter/select-files file-group [:javascript :typescript])))

  (lint [{:keys [files]} conf]
    (let [dir (top-dir)]
      (if-let [command (eslint-command dir)]
        (binding [process/*working-directory* dir]
          (let [args (concat [command]
                             (:command-options conf)
                             (map :absolute-path files))]
            (if (zero? (apply process/run args))
              :success
              :error)))
        (println (ansi/yellow "Command not found: eslint"))))))
