(ns bosslint.linter.kubeconform
  (:require [bosslint.linter :as linter :refer [deflinter]]
            [bosslint.process :as process]
            [clj-yaml.core :as yaml]
            [clojure.string :as string]))

;; kubectl api-resources
(def ^:private kube-kinds
  #{"Binding"
    "ComponentStatus"
    "ConfigMap"
    "Endpoints"
    "Event"
    "LimitRange"
    "Namespace"
    "Node"
    "PersistentVolumeClaim"
    "PersistentVolume"
    "Pod"
    "PodTemplate"
    "ReplicationController"
    "ResourceQuota"
    "Secret"
    "ServiceAccount"
    "Service"
    "MutatingWebhookConfiguration"
    "ValidatingWebhookConfiguration"
    "CustomResourceDefinition"
    "APIService"
    "ControllerRevision"
    "DaemonSet"
    "Deployment"
    "ReplicaSet"
    "StatefulSet"
    "TokenReview"
    "LocalSubjectAccessReview"
    "SelfSubjectAccessReview"
    "SelfSubjectRulesReview"
    "SubjectAccessReview"
    "HorizontalPodAutoscaler"
    "CronJob"
    "Job"
    "CertificateSigningRequest"
    "Lease"
    "ENIConfig"
    "EndpointSlice"
    "Ingress"
    "NetworkPolicy"
    "RuntimeClass"
    "PodDisruptionBudget"
    "PodSecurityPolicy"
    "ClusterRoleBinding"
    "ClusterRole"
    "RoleBinding"
    "Role"
    "PriorityClass"
    "CSIDriver"
    "CSINode"
    "StorageClass"
    "VolumeAttachment"})

(defn kube-yaml?
  [{:keys [absolute-path]}]
  (->> (string/split (slurp absolute-path) #"---\n")
       (map yaml/parse-string)
       (map :kind)
       (some kube-kinds)
       boolean))

(deflinter :linter/kubeconform
  (name [] "kubeconform")

  (files [file-group _]
    (->> (linter/select-files file-group [:yaml])
         (filter kube-yaml?)))

  (lint [{:keys [files]} conf]
    (when (linter/check-command "kubeconform")
      (let [args (concat ["kubeconform"]
                         (:command-options conf)
                         (map :absolute-path files))]
        (if (zero? (apply process/run args))
          :success
          :error)))))
