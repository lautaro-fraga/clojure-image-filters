<p align="right">
  <b>English</b> | <a href="README.es.md">Español</a>
</p>

# Functional Image Processing

A desktop image processing application built using the functional programming paradigm. The application allows users to load images and apply both pixel-level and convolution-based mathematical transformations.

**Implemented filters:** Grayscale, Gaussian Blur, Color Inversion, Red Filter, Opacity.

**Technologies used:** Clojure, JavaFX

### Background

This project originated as a programming assignment for the Essaya course of Programming Paradigms (TB025) in the Computer Engineering program at FIUBA. The goal of the assignment was to develop an image processing application based on composable filters, with an emphasis on functional modeling, transformation composition, and a clear separation between pure image processing logic, file I/O, and the user interface. One of the assignment requirements was that filter functions be pure, while parallel image processing was optional.

In this repository, I modified the original image processing implementation to improve performance:

* I implemented the filters using impure functions that read from one buffer and write to another, avoiding unnecessary copies and significantly improving performance.
* The buffers are encapsulated within a function that applies the filters using a number of threads equal to the number of processors available to the application. After each filter is applied, the buffers are swapped so that the next filter reads from the updated image and writes to the outdated one.
* I use two buffers because the original pixel values must be preserved when applying the Gaussian Blur filter, which is implemented as a convolution filter.

Below is an example of applying a filter to an image:

### Original

![Original](screenshots/original.png)


### Filtered

![Filtered](screenshots/filtered.png)

---

### Running the Application

**Prerequisite: Leiningen**

Install Leiningen with:
```bash
sudo apt install leiningen
```

Leiningen website: <a href=https://leiningen.org/>https://leiningen.org</a>

To run the application, open a terminal inside the image_filter directory and execute:
```
lein run
```

### Acknowledgments

I would like to thank Professor Diego Essaya, Head of Practical Assignments Santiago Maraggi, Teaching Assistant Luca Salluzzi, who reviewed the assignment, and Luca Ezequiel Ranieli, my teammate for the original project.
