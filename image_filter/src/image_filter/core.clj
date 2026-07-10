(ns image-filter.core
  (:import [javafx.application Application])
  (:gen-class))



(defn -main
  [& args]
  (Application/launch (Class/forName "image_filter.ui.App")
                      (into-array String args)))