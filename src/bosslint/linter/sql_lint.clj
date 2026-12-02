(ns bosslint.linter.sql-lint
  (:require [bosslint.linter :as linter :refer [deflinter]]
            [bosslint.process :as process]))

(deflinter :linter/sql-lint
  (name [] "sql-lint")

  (files [file-group _]
    (linter/select-files file-group [:sql]))

  (lint [{:keys [files]} conf]
    (when (linter/check-command "sql-lint")
      (let [exits (mapv (fn [file]
                          (let [args (concat ["sql-lint"]
                                             (:command-options conf)
                                             [(:absolute-path file)])]
                            (apply process/run args)))
                        files)]
        (if (every? zero? exits)
          :success
          :error)))))
