# Menu-Semanal

Aplicación Android para planificar 14 platos semanales sin repetir y generar la lista de compra para supermercados españoles.

<img src="docs/vista.png" width="280" alt="Menú semanal en Android">

## Mesa semanal 1.0

## Instalación y uso

Copia el APK generado al móvil Android 8 o posterior y ábrelo desde Archivos. Si Android lo pide, permite instalar desde esa fuente solo durante la instalación. Usa Android System WebView actualizado. No necesitas una cuenta de Mesa.

Pulsa el perfil de la esquina superior para elegir dieta, sano, equilibrado o sin restricciones y de 1 a 12 personas. Por defecto se planifica para dos. Las flechas cambian la semana. Pulsa las fechas centrales para volver a la semana actual. Abre un plato para ver ingredientes, cambiarlo o consultar los pasos en la web original.

El menú y la lista se calculan localmente con 291 fichas de Recetas de Escándalo, PequeRecetas, Directo al Paladar y Bon Viveur. Es un catálogo integrado, sin actualizaciones automáticas. Los perfiles son selecciones culinarias orientativas. Dieta no calcula calorías. Revisa ingredientes, alergias y cantidades originales. Las fracciones se escalan según las raciones publicadas y se mantienen las unidades que no se pueden sumar entre sí. Las medidas no especificadas aparecen como «al gusto». Se omite el agua de la compra.

## Comprar

Marca los productos que ya tienes. Abre Comprar en supermercado, elige la cadena y pulsa Enviar lista. El sistema intenta pasar texto directamente a la aplicación. Si no tiene receptor de texto, copia los pendientes y abre la aplicación o la web. Aceptar texto no implica que la cadena rellene el carrito.

Como alternativa, activa el teclado opcional Mesa · Compra en los ajustes de Android, vuelve a Mesa y pulsa Elegir teclado. Abre la tienda. En su buscador, toca el ingrediente para escribir su nombre y buscarlo si el campo admite esa acción. En un campo de lista de varias líneas puedes insertar todos los pendientes. Revisa las coincidencias, tamaños de envase, cantidades y precios. El pedido y el pago los confirmas tú en la tienda. La disponibilidad depende de la cadena y del código postal. Lidl Plus puede servir solo para compra presencial.

El teclado no tiene permiso de internet. No guarda pulsaciones ni consulta el contenido de los campos. Usa Cambiar teclado antes de identificarte o pagar. Puedes desactivarlo en los ajustes del sistema en cualquier momento. Las webs se abren fuera de Mesa.

## Compilación local

En Windows se requiere JDK 17 y Android SDK Platform 35 con Build Tools 35.0.0. Desde la carpeta descomprimida, en PowerShell, ejecuta

    .\build.ps1 -Sdk "C:\ruta\android-sdk" -Jdk "C:\ruta\jdk"

La primera ejecución crea local.jks y local.pass. Guárdalos en privado para firmar futuras actualizaciones. Este repositorio excluye las claves de firma. Una compilación con una clave nueva exige desinstalar la anterior, con pérdida de los datos guardados. Conserva las claves fuera del repositorio.

La lógica y la interfaz se probaron en Chromium. La compatibilidad con los buscadores, los receptores de texto, el teclado y el proceso de compra de cada tienda queda pendiente de prueba en un teléfono real.

