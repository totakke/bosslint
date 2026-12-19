(ns bosslint.linter.dart-analyze-test
  (:require [bosslint.linter :as linter]
            [bosslint.linter.dart-analyze]
            [bosslint.process :as process]
            [clojure.test :refer [deftest is testing]]))

(deftest lint-test
  (let [calls (atom [])
        exit (atom 0)]
    (with-redefs [process/command-exists? #{"dart"}
                  process/run (fn [& args] (swap! calls conj (vec args)) @exit)]
      (testing "runs dart analyze with options and files"
        (is (= :success
               (linter/lint :linter/dart-analyze
                            {:files [{:absolute-path "/a.dart"}
                                     {:absolute-path "/b.dart"}]}
                            {:command-options ["--fatal-infos"]})))
        (is (= [["dart" "analyze" "--fatal-infos" "/a.dart" "/b.dart"]] @calls)))
      (testing "returns :error on non-zero exit"
        (reset! exit 3)
        (is (= :error
               (linter/lint :linter/dart-analyze
                            {:files [{:absolute-path "/a.dart"}]}
                            {})))))))
