(ns image-filter.app
  (:import [java.awt.image BufferedImage]
           [java.awt.image DataBufferInt]
           [java.io File OutputStream]
           [javax.imageio ImageIO]
           [java.util.concurrent ForkJoinPool RecursiveAction])
  (:require [image-filter.filters :as filters]))

(defn open-image [^File image-path]
  (ImageIO/read image-path))

(defn save-image [^BufferedImage img ^String format ^OutputStream output-stream]
  (let [final-img (if (or (= format "jpg") (= format "jpeg"))
                    (let [rgb-img (BufferedImage. (.getWidth img) (.getHeight img) BufferedImage/TYPE_INT_RGB)
                          graphics (.createGraphics rgb-img)]
                      (.drawImage graphics img 0 0 nil)
                      (.dispose graphics)
                      rgb-img)
                    img)]
    (ImageIO/write final-img format output-stream)))

(def base-filters-map
  {"Invert"             filters/invert!
   "Grayscale"          filters/grayscale!
   "Gaussian-H"         filters/gaussian-horizontal!
   "Gaussian-V"         filters/gaussian-vertical!
   "Red"                filters/red-filter!
   "Transparency"       filters/transparency-filter!})

(defn- create-filter-task [^ints src ^ints dest width height y-start y-end filter-fn threshold]
  (proxy [RecursiveAction] []
    (compute []
      (let [lines (- y-end y-start)]
        (if (<= lines threshold)
          (filter-fn src dest width height y-start y-end)
          (let [mid (+ y-start (quot lines 2))
                t1 (create-filter-task src dest width height y-start mid filter-fn threshold)
                t2 (create-filter-task src dest width height mid y-end filter-fn threshold)]
            (.fork t1)
            (.compute t2)
            (.join t1)))))))

(defn- ensure-int-argb [^BufferedImage img]
  (if (= (.getType img) BufferedImage/TYPE_INT_ARGB)
    img
    (let [width (.getWidth img)
          height (.getHeight img)
          new-img (BufferedImage. width height BufferedImage/TYPE_INT_ARGB)
          graphics (.createGraphics new-img)]
      (.drawImage graphics img 0 0 nil)
      (.dispose graphics)
      new-img)))

(defn process-image [^BufferedImage raw-image user-filters-list]
  (let [image (ensure-int-argb raw-image)
        width (.getWidth image)
        height (.getHeight image)

        ^ints buffer-a (.getData ^DataBufferInt (.getDataBuffer (.getRaster image)))
        ^ints buffer-b (int-array (alength buffer-a))

        pool (ForkJoinPool/commonPool)
        cpus (.availableProcessors (Runtime/getRuntime))
        threshold (max 1 (quot height cpus))

        expanded-filters
        (mapcat (fn [f]
                  (if (= f "Gaussian-blur")
                    ["Gaussian-H" "Gaussian-V"]
                    [f]))
                user-filters-list)

        [final-src _]
        (reduce
         (fn [[^ints src ^ints dest] filter-name]
           (if-let [filter-fn (get base-filters-map filter-name)]
             (let [task (create-filter-task src dest width height 0 height filter-fn threshold)]
               (.invoke pool task)
               [dest src])
             [src dest]))
         [buffer-a buffer-b]
         expanded-filters)

        dest-image (BufferedImage. width height BufferedImage/TYPE_INT_ARGB)
        ^ints dest-raster-buffer
        (.getData ^DataBufferInt (.getDataBuffer (.getRaster dest-image)))]

    (System/arraycopy final-src 0 dest-raster-buffer 0 (alength final-src))
    dest-image))

(defn exit []
  (System/exit 0))