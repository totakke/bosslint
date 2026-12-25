(ns bosslint.linter.eslint-test
  (:require [babashka.fs :as fs]
            [bosslint.linter :as linter]
            [bosslint.linter.eslint :as eslint]
            [bosslint.process :as process]
            [bosslint.test-helper :refer [with-git-repo write!]]
            [clojure.test :refer [deftest is testing]]))

(def ^:private file-group
  {:javascript [{:absolute-path "/a.js"}]
   :typescript [{:absolute-path "/b.ts"}]
   :json [{:absolute-path "/c.json"}]})

(deftest config-exists?-test
  (fs/with-temp-dir [dir {:prefix "bosslint-test"}]
    (is (false? (eslint/config-exists? (str dir))))
    (write! dir "eslint.config.mjs" "export default [];\n")
    (is (true? (eslint/config-exists? (str dir))))))

(deftest files-test
  (with-git-repo [dir]
    (binding [process/*working-directory* (str dir)]
      (testing "skips when no ESLint configuration file exists"
        (is (empty? (linter/files :linter/eslint file-group {}))))
      (testing "selects JavaScript and TypeScript files"
        (write! dir "eslint.config.js" "export default [];\n")
        (is (= ["/a.js" "/b.ts"]
               (map :absolute-path
                    (linter/files :linter/eslint file-group {}))))))))

(deftest eslint-command-test
  (fs/with-temp-dir [dir {:prefix "bosslint-test"}]
    (testing "falls back to eslint on PATH"
      (with-redefs [process/command-exists? #{"eslint"}]
        (is (= "eslint" (eslint/eslint-command (str dir))))))
    (testing "returns nil when eslint is not found"
      (with-redefs [process/command-exists? #{}]
        (is (nil? (eslint/eslint-command (str dir))))))
    (testing "prefers node_modules/.bin/eslint"
      (let [local (fs/path dir "node_modules" ".bin" "eslint")]
        (write! dir "node_modules/.bin/eslint" "#!/bin/sh\n")
        (fs/set-posix-file-permissions local "rwxr-xr-x")
        (with-redefs [process/command-exists? #{"eslint"}]
          (is (= (str local) (eslint/eslint-command (str dir)))))))))

(deftest lint-test
  (with-git-repo [dir]
    (let [calls (atom [])
          exit (atom 0)]
      (binding [process/*working-directory* (str dir)]
        (with-redefs [process/command-exists? #{"eslint"}
                      process/run (fn [& args]
                                    (swap! calls conj
                                           [process/*working-directory*
                                            (vec args)])
                                    @exit)]
          (testing "runs eslint in the top directory with options and files"
            (is (= :success
                   (linter/lint :linter/eslint
                                {:files [{:absolute-path "/a.js"}
                                         {:absolute-path "/b.ts"}]}
                                {:command-options ["--max-warnings" "0"]})))
            (is (= [[(str dir) ["eslint" "--max-warnings" "0" "/a.js" "/b.ts"]]]
                   @calls)))
          (testing "returns :error on lint errors"
            (reset! exit 1)
            (is (= :error
                   (linter/lint :linter/eslint
                                {:files [{:absolute-path "/a.js"}]}
                                {}))))
          (testing "returns :error on configuration or internal errors"
            (reset! exit 2)
            (is (= :error
                   (linter/lint :linter/eslint
                                {:files [{:absolute-path "/a.js"}]}
                                {})))))
        (with-redefs [process/command-exists? #{}]
          (testing "skips when eslint is not found"
            (is (nil? (linter/lint :linter/eslint
                                   {:files [{:absolute-path "/a.js"}]}
                                   {})))))))))
