(ns bosslint.linter-test
  (:require [bosslint.linter :as linter]
            [clojure.test :refer [are deftest]]))

(deftest path->types-test
  (are [s k] (= (linter/path->types s) k)
    "path/to/foo.clj"           #{:clj}
    "path/to/foo.cljc"          #{:cljc}
    "path/to/foo.cljs"          #{:cljs}
    "path/to/foo.css"           #{:css}
    "path/to/foo.dart"          #{:dart}

    "Dockerfile"                #{:docker}
    "path/to/Dockerfile"        #{:docker}
    "path/to/Dockerfile.dev"    #{:docker}
    "foo.Dockerfile"            #{:other}
    "path/to/foo.Dockerfile"    #{:other}

    ".env"                      #{:dot-env}
    "path/to/.env"              #{:dot-env}
    "foo.env"                   #{:other}
    "path/to/foo.env"           #{:other}

    "path/to/foo.ipynb"         #{:jupyter}
    "path/to/foo.java"          #{:java}
    "path/to/foo.js"            #{:javascript}
    "path/to/foo.jsx"           #{:javascript}
    "path/to/foo.mjs"           #{:javascript}
    "path/to/foo.cjs"           #{:javascript}
    "path/to/foo.json"          #{:json}
    "path/to/README.md"         #{:markdown}
    "path/to/foo.py"            #{:python}
    "path/to/foo.pyi"           #{:python-stub}
    "path/to/foo.sass"          #{:sass}
    "path/to/foo.scss"          #{:sass}
    "path/to/foo.sh"            #{:shell}
    "path/to/foo.sql"           #{:sql}
    "path/to/foo.swift"         #{:swift}
    "path/to/foo.ts"            #{:typescript}
    "path/to/foo.tsx"           #{:typescript}
    "path/to/foo.mts"           #{:typescript}
    "path/to/foo.cts"           #{:typescript}
    "path/to/foo.d.ts"          #{:typescript}
    "path/to/foo.yml"           #{:yaml}
    "path/to/foo.yaml"          #{:yaml}
    ".github/workflows/foo.yml" #{:yaml :workflow}

    "playbooks/deploy.yml"           #{:yaml :ansible}
    "playbook/deploy.yml"            #{:yaml :ansible}
    "roles/web/tasks/main.yml"       #{:yaml :ansible}
    "roles/web/handlers/main.yml"    #{:yaml :ansible}
    "roles/web/meta/main.yml"        #{:yaml :ansible}
    "roles/web/vars/main.yml"        #{:yaml :ansible}
    "roles/web/defaults/main.yml"    #{:yaml :ansible}
    "group_vars/all.yml"             #{:yaml :ansible}
    "host_vars/web01.yml"            #{:yaml :ansible}
    "inventories/prod/hosts.yml"     #{:yaml :ansible}
    "site.yml"                       #{:yaml :ansible}
    "playbook.yaml"                  #{:yaml :ansible}
    "inventory.yml"                  #{:yaml :ansible}
    "roles/web/files/index.yml"      #{:yaml}
    "roles/web/templates/conf.yml"   #{:yaml}

    "path/to/foo"               #{:other}))
