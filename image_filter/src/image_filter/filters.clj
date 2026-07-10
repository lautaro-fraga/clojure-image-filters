(ns image-filter.filters)

(defn get-pixel-safe [^ints image width height x y]
  (if (and (>= x 0) (< x width)
           (>= y 0) (< y height))
    (aget image (+ x (* y width)))
    0))

(defn pack-argb
  [a r g b]
  (unchecked-int
   (bit-or
    (bit-shift-left a 24)
    (bit-shift-left r 16)
    (bit-shift-left g 8)
    b)))

(defn invert!
  [^ints src ^ints dest width height y-start y-end]

  (let [start (* y-start width)
        end   (* y-end width)]

    (loop [i start]
      (when (< i end)

        (let [pixel (aget src i)

              a (bit-and (unsigned-bit-shift-right pixel 24) 0xff)
              r (bit-and (unsigned-bit-shift-right pixel 16) 0xff)
              g (bit-and (unsigned-bit-shift-right pixel 8) 0xff)
              b (bit-and pixel 0xff)]

          (aset-int dest i
                    (pack-argb
                     a
                     (- 255 r)
                     (- 255 g)
                     (- 255 b)))

          (recur (inc i)))))))

(defn grayscale!
  [^ints src ^ints dest width height y-start y-end]

  (let [start (* y-start width)
        end   (* y-end width)]

    (loop [i start]
      (when (< i end)

        (let [pixel (aget src i)

              a (bit-and (unsigned-bit-shift-right pixel 24) 0xff)
              r (bit-and (unsigned-bit-shift-right pixel 16) 0xff)
              g (bit-and (unsigned-bit-shift-right pixel 8) 0xff)
              b (bit-and pixel 0xff)

              gray (int
                    (+ (* 0.299 r)
                       (* 0.587 g)
                       (* 0.114 b)))]

          (aset-int dest i
                    (pack-argb a gray gray gray))

          (recur (inc i)))))))

(def ^:const gaussian-w-edge 0.27404)
(def ^:const gaussian-w-center 0.45188)

(defn gaussian-horizontal!
  [^ints src ^ints dest width height y-start y-end]
  (let [start (* y-start width)
        end   (* y-end width)]
    (loop [i start]
      (when (< i end)
        (let [cx (rem i width)
              cy (quot i width)
              p0 (get-pixel-safe src width height (dec cx) cy)
              p1 (get-pixel-safe src width height cx       cy)
              p2 (get-pixel-safe src width height (inc cx) cy)

              r (int (+ (* gaussian-w-edge   (bit-and (unsigned-bit-shift-right p0 16) 0xff))
                        (* gaussian-w-center (bit-and (unsigned-bit-shift-right p1 16) 0xff))
                        (* gaussian-w-edge   (bit-and (unsigned-bit-shift-right p2 16) 0xff))))
              g (int (+ (* gaussian-w-edge   (bit-and (unsigned-bit-shift-right p0 8) 0xff))
                        (* gaussian-w-center (bit-and (unsigned-bit-shift-right p1 8) 0xff))
                        (* gaussian-w-edge   (bit-and (unsigned-bit-shift-right p2 8) 0xff))))
              b (int (+ (* gaussian-w-edge   (bit-and p0 0xff))
                        (* gaussian-w-center (bit-and p1 0xff))
                        (* gaussian-w-edge   (bit-and p2 0xff))))
              a (bit-and (unsigned-bit-shift-right p1 24) 0xff)]

          (aset-int dest i
                    (unchecked-int
                     (bit-or (bit-shift-left a 24)
                             (bit-shift-left r 16)
                             (bit-shift-left g 8)
                             b)))
          (recur (inc i)))))))

(defn gaussian-vertical!
  [^ints src ^ints dest width height y-start y-end]
  (let [start (* y-start width)
        end   (* y-end width)]
    (loop [i start]
      (when (< i end)
        (let [cx (rem i width)
              cy (quot i width)
              p0 (get-pixel-safe src width height cx (dec cy))
              p1 (get-pixel-safe src width height cx cy)
              p2 (get-pixel-safe src width height cx (inc cy))

              r (int (+ (* gaussian-w-edge   (bit-and (unsigned-bit-shift-right p0 16) 0xff))
                        (* gaussian-w-center (bit-and (unsigned-bit-shift-right p1 16) 0xff))
                        (* gaussian-w-edge   (bit-and (unsigned-bit-shift-right p2 16) 0xff))))
              g (int (+ (* gaussian-w-edge   (bit-and (unsigned-bit-shift-right p0 8) 0xff))
                        (* gaussian-w-center (bit-and (unsigned-bit-shift-right p1 8) 0xff))
                        (* gaussian-w-edge   (bit-and (unsigned-bit-shift-right p2 8) 0xff))))
              b (int (+ (* gaussian-w-edge   (bit-and p0 0xff))
                        (* gaussian-w-center (bit-and p1 0xff))
                        (* gaussian-w-edge   (bit-and p2 0xff))))
              a (bit-and (unsigned-bit-shift-right p1 24) 0xff)]

          (aset-int dest i
                    (unchecked-int
                     (bit-or (bit-shift-left a 24)
                             (bit-shift-left r 16)
                             (bit-shift-left g 8)
                             b)))
          (recur (inc i)))))))

(defn red-filter!
  [^ints src ^ints dest width height y-start y-end]

  (let [start (* y-start width)
        end   (* y-end width)]

    (loop [i start]
      (when (< i end)

        (let [pixel (aget src i)

              a (bit-and (unsigned-bit-shift-right pixel 24) 0xff)
              r (bit-and (unsigned-bit-shift-right pixel 16) 0xff)]

          (aset-int dest i
                    (pack-argb a r 0 0))

          (recur (inc i)))))))

(defn transparency-filter!
  [^ints src ^ints dest width height y-start y-end]

  (let [start (* y-start width)
        end   (* y-end width)]

    (loop [i start]
      (when (< i end)

        (let [pixel (aget src i)

              a (bit-and (unsigned-bit-shift-right pixel 24) 0xff)
              r (bit-and (unsigned-bit-shift-right pixel 16) 0xff)
              g (bit-and (unsigned-bit-shift-right pixel 8) 0xff)
              b (bit-and pixel 0xff)]

          (aset-int dest i
                    (pack-argb
                     (max 0 (- a 50))
                     r
                     g
                     b))

          (recur (inc i)))))))