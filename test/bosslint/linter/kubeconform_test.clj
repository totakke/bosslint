(ns bosslint.linter.kubeconform-test
  (:require [babashka.fs :as fs]
            [bosslint.linter :as linter]
            [bosslint.linter.kubeconform :as k]
            [bosslint.process :as process]
            [bosslint.test-helper :refer [write!]]
            [clojure.test :refer [deftest is testing]]))

(deftest kube-yaml?-test
  (fs/with-temp-dir [dir {:prefix "bosslint-test"}]
    (write! dir "deploy.yaml" "apiVersion: apps/v1\nkind: Deployment\n")
    (write! dir "multi.yaml" "foo: bar\n---\napiVersion: storage.k8s.io/v1\nkind: VolumeAttachment\n")
    (write! dir "other.yaml" "foo: bar\nkind: Unknown\n")
    (let [f #(hash-map :absolute-path (str (fs/path dir %)))]
      (is (true? (k/kube-yaml? (f "deploy.yaml"))))
      (is (true? (k/kube-yaml? (f "multi.yaml"))))
      (is (false? (k/kube-yaml? (f "other.yaml")))))))

(deftest lint-test
  (let [calls (atom [])]
    (with-redefs [process/command-exists? #{"kubeconform"}
                  process/run (fn [& args] (swap! calls conj (vec args)) 1)]
      (testing "runs kubeconform with options and files"
        (is (= :error
               (linter/lint :linter/kubeconform
                            {:files [{:absolute-path "/a.yaml"}
                                     {:absolute-path "/b.yaml"}]}
                            {:command-options ["-strict"]})))
        (is (= [["kubeconform" "-strict" "/a.yaml" "/b.yaml"]] @calls))))))
