(ns bosslint.git
  (:require [clojure.java.io :as io]
            [clojure.string :as string])
  (:import java.io.File
           (org.eclipse.jgit.api DiffCommand Git)
           (org.eclipse.jgit.diff DiffEntry DiffEntry$ChangeType)
           org.eclipse.jgit.dircache.DirCache
           org.eclipse.jgit.lib.Repository
           org.eclipse.jgit.storage.file.FileRepositoryBuilder
           (org.eclipse.jgit.treewalk AbstractTreeIterator CanonicalTreeParser
                                      EmptyTreeIterator)))

(defn load-repo
  "Opens the Git repository containing path, searching parent directories."
  ^Git [path]
  (let [builder (doto (FileRepositoryBuilder.)
                  (.readEnvironment)
                  (.findGitDir (.getAbsoluteFile (io/file path))))]
    (when-not (.getGitDir builder)
      (throw (ex-info (str "not a git repository (or any of the parent "
                           "directories): " path)
                      {:status 128})))
    (Git. (.build builder))))

(defn- tree-iterator
  ^AbstractTreeIterator [^Repository repository ref]
  (if-let [id (.resolve repository (str ref "^{tree}"))]
    (doto (CanonicalTreeParser.)
      (.reset (.newObjectReader repository) id))
    (throw
     (ex-info
      (str "'" ref "': unknown revision or path not in the working tree")
      {:status 128}))))

(defn- head-tree-iterator
  "Returns an iterator of HEAD's tree, or an empty tree on an unborn branch."
  ^AbstractTreeIterator [^Repository repository]
  (if (.resolve repository "HEAD^{tree}")
    (tree-iterator repository "HEAD")
    (EmptyTreeIterator.)))

(defn- index-paths
  [^Repository repository]
  (let [^DirCache dc (.readDirCache repository)]
    (set (map #(.getPathString (.getEntry dc (int %)))
              (range (.getEntryCount dc))))))

(defn- call-diff-command!
  [^DiffCommand cmd]
  (->> (.call (.setShowNameOnly cmd true))
       (filter #(#{DiffEntry$ChangeType/ADD
                   DiffEntry$ChangeType/MODIFY
                   DiffEntry$ChangeType/RENAME}
                 (.getChangeType ^DiffEntry %)))
       (map #(.getNewPath ^DiffEntry %))
       distinct))

(defn diff
  "Returns paths of added, modified or renamed files, like `git diff
  --name-only`. Compares the index with the working tree if ref1 is nil, and
  ref1 with the working tree if ref2 is nil."
  [^Git repo ref1 ref2]
  (let [repository (.getRepository repo)
        cmd (.diff repo)]
    (when ref1
      (.setOldTree cmd (tree-iterator repository ref1)))
    (when ref2
      (.setNewTree cmd (tree-iterator repository ref2)))
    (vec
     (cond->> (call-diff-command! cmd)
       ;; Like git, ignore untracked files when comparing with the working tree
       (nil? ref2) (filter (index-paths repository))))))

(defn diff-cached
  "Returns paths of added, modified or renamed files in the index, like `git
  diff --cached --name-only`."
  [^Git repo]
  (let [cmd (doto (.diff repo)
              (.setCached true)
              (.setOldTree (head-tree-iterator (.getRepository repo))))]
    (vec (call-diff-command! cmd))))

(defn ls-files
  "Returns paths of files in the index, like `git ls-files`."
  [^Git repo]
  (let [^DirCache dc (.readDirCache (.getRepository repo))]
    (mapv #(.getPathString (.getEntry dc (int %)))
          (range (.getEntryCount dc)))))

(defn top-dir
  [^Git repo]
  (.. repo getRepository getWorkTree getAbsolutePath))

(defn hooks-dir
  "Returns the absolute path of the hooks directory, like `git rev-parse
  --git-path hooks`. Respects `core.hooksPath`."
  [^Git repo]
  (let [repository (.getRepository repo)
        hooks-path (.getString (.getConfig repository) "core" nil "hooksPath")
        dir (if hooks-path
              (let [f (if (string/starts-with? hooks-path "~/")
                        (io/file (.userHome (.getFS repository))
                                 (subs hooks-path 2))
                        (io/file hooks-path))]
                (if (.isAbsolute f)
                  f
                  (io/file (if (.isBare repository)
                             (.getDirectory repository)
                             (.getWorkTree repository))
                           hooks-path)))
              (io/file (.getCommonDirectory repository) "hooks"))]
    (.getAbsolutePath ^File dir)))
