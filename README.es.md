<p align="right">
  <a href="README.md">English</a> | <b>Español</b>
</p>

# Procesamiento de imágenes con programación funcional

Procesador de imágenes de escritorio construido bajo el paradigma de programación funcional. La aplicación permite cargar imágenes y aplicar transformaciones matemáticas tanto a nivel de píxel como por convolución.

**Filtros implementados:** Escala de grises, Desenfoque Gaussiano, Inversión de Color, Filtro Rojo, Opacidad.

**Tecnologías utilizadas:** Clojure, JavaFX.

### Contexto
Este proyecto surge de un trabajo práctico del curso Essaya de la materia Paradigmas de Programación (TB025) de la carrera Ingeniería Informática de la FIUBA. La consigna general del trabajo práctico era desarrollar una aplicación de procesamiento de imágenes basada en filtros compuestos, centrándose en el modelado funcional, la composición de transformaciones y la separación clara entre lógica pura de procesamiento, entrada/salida de archivos, e interfaz de usuario. Una de las condiciones de la consigna era que las funciones de los filtros fueran puras y opcionalmente se podía usar paralelismo para el procesamiento de la imagen. 

En este repositorio modifiqué la lógica del procesamiento de imagen del trabajo práctico para mejorar la velocidad de procesamiento de la imagen:
* Implementé los filtros con funciones impuras, las cuales leen un buffer y escriben en otro buffer para evitar copias innecesarias y así mejorar el rendimiento del programa. 
* Los buffers están dentro del entorno de una función que aplica los filtros en una cantidad de hilos equivalente a la cantidad de procesadores disponibles para el programa y luego de cada aplicación de un filtro invierte los buffers para que el siguiente filtro lea de la imagen actualizada y escriba en la imagen desactualizada. 
* Uso dos buffers porque necesito el estado original de los pixeles para aplicar el Desenfoque Gaussiano, el cual es un filtro por convolución.

A continuación muestro el resultado de aplicar un filtro a una imagen:

### Original

![Original](screenshots/original.png)


### Filtrada

![Filtrada](screenshots/filtered.png)

---

### Instrucciones de ejecución

**Requisito previo:** Leiningen

Comando para instalar Leiningen: 
```bash
sudo apt install leiningen
```

Página de Leiningen: <a href=https://leiningen.org/>https://leiningen.org</a>

Para ejecutar la aplicacion, dentro de la carpeta image_filter ejecutar en la terminal:
```
lein run
```

---

### Agradecimientos

Agradezco al profesor Diego Essaya, al JTP Santiago Maraggi, al ayudante de cátedra Luca Salluzzi, que fue el corrector del trabajo práctico y a Luca Ezequiel Ranieli, que fue mi compañero en el trabajo práctico.
