# Qué se probó

La API devolvió los productos en el orden esperado y pudo entregar resultados parciales cuando un producto similar no existía, fallaba o tardaba demasiado. Se ejecutaron 51 pruebas con Maven.

En la primera versión, las peticiones simultáneas podían pedir el mismo dato por separado. La versión final comparte la consulta si está en curso para ese mismo producto. En cuanto termina, la próxima petición vuelve a consultar el catálogo.

En dos pasadas del escenario normal con 200 usuarios virtuales en Windows, la versión anterior devolvió 1.060 respuestas completas de 3.907. La versión final devolvió 6.400 de 6.400. En la repetición con el Compose del ejercicio dentro de una máquina virtual local, se registraron 213 respuestas `200` de 297 en ese escenario. Las 84 restantes devolvieron `504`. Las cifras de esa ejecución corresponden a una máquina virtual con CPU emulada.
