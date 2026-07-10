(defproject image_filter "0.1.0-SNAPSHOT"
  :description "FIXME: write description"
  :url "http://example.com/FIXME"
  :license {:name "EPL-2.0 OR GPL-2.0-or-later WITH Classpath-exception-2.0"
            :url "https://www.eclipse.org/legal/epl-2.0/"}
  :dependencies [[org.clojure/clojure "1.11.1"]
                 [org.openjfx/javafx-base "21.0.2"]
                 [org.openjfx/javafx-graphics "21.0.2"]
                 [org.openjfx/javafx-controls "21.0.2"]
                 [org.openjfx/javafx-swing "21.0.2"]]
  :java-source-paths ["src"]
  :main ^:skip-aot image-filter.core
  :target-path "target/%s"
  :profiles {:uberjar {:aot :all
                       :jvm-opts ["-Dclojure.compiler.direct-linking=true"]}})
