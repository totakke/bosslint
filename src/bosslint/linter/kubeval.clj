(ns bosslint.linter.kubeval
  (:require [bosslint.linter :as linter :refer [deflinter]]
            [bosslint.linter.kubeconform :as kubeconform]
            [bosslint.process :as process]
            [io.aviso.ansi :as ansi]))

;; Deprecated: kubeval is no longer maintained. Use kubeconform instead.
(deflinter :linter/kubeval
  (name [] "kubeval")

  (files [file-group _]
    (->> (linter/select-files file-group [:yaml])
         (filter kubeconform/kube-yaml?)))

  (lint [{:keys [files]} conf]
    (println (ansi/yellow "kubeval is deprecated, use kubeconform instead"))
    (when (linter/check-command "kubeval")
      (let [args (concat ["kubeval"]
                         (:command-options conf)
                         (map :absolute-path files))]
        (if (zero? (apply process/run args))
          :success
          :error)))))
