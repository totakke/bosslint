(ns bosslint.linter.dartanalyzer
  (:require [bosslint.linter :as linter :refer [deflinter]]
            [bosslint.process :as process]
            [io.aviso.ansi :as ansi]))

;; Deprecated: the dartanalyzer command was removed in Dart 3. Use dart-analyze
;; instead.
(deflinter :linter/dartanalyzer
  (name [] "dartanalyzer")

  (files [file-group _]
    (linter/select-files file-group [:dart]))

  (lint [{:keys [files]} conf]
    (println (ansi/yellow "dartanalyzer is deprecated, use dart-analyze instead"))
    (when (linter/check-command "dartanalyzer")
      (let [args (concat ["dartanalyzer"]
                         (:command-options conf)
                         (map :absolute-path files))]
        (if (zero? (apply process/run args))
          :success
          :error)))))
