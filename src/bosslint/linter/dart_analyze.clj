(ns bosslint.linter.dart-analyze
  (:require [bosslint.linter :as linter :refer [deflinter]]
            [bosslint.process :as process]))

(deflinter :linter/dart-analyze
  (name [] "dart analyze")

  (files [file-group _]
    (linter/select-files file-group [:dart]))

  (lint [{:keys [files]} conf]
    (when (linter/check-command "dart")
      (let [args (concat ["dart" "analyze"]
                         (:command-options conf)
                         (map :absolute-path files))]
        (if (zero? (apply process/run args))
          :success
          :error)))))
