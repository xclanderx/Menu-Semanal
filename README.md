# Menu-Semanal

Aplicación Android para planificar 14 platos semanales sin repetir y generar la lista de compra para supermercados españoles.

<img src="docs/vista.png" width="280" alt="Menú semanal en Android">

## Mesa semanal 1.4

[Descargar la última versión para Android](https://github.com/xclanderx/Menu-Semanal/releases/latest)

Instala la 1.4 sobre la versión anterior sin desinstalar. A partir de la 1.1 la aplicación consulta la última versión estable al abrirse, si han pasado seis horas desde la última consulta correcta. Para comprobarla antes, toca el perfil y luego **Buscar actualizaciones**. Descarga el APK cuando quieras y ábrelo para confirmar la instalación.

## Instalación y uso

Copia el APK generado al móvil Android 8 o posterior y ábrelo desde Archivos. Si Android lo pide, permite instalar desde esa fuente solo durante la instalación. Usa Android System WebView actualizado. No necesitas una cuenta de Mesa.

Pulsa el perfil de la esquina superior para elegir dieta, sano, equilibrado o sin restricciones y de 1 a 12 personas. Por defecto se planifica para dos. Las flechas cambian la semana. Pulsa las fechas centrales para volver a la semana actual. Abre un plato para ver ingredientes, cambiarlo o consultar los pasos en la web original.

El menú y la lista se calculan localmente con 291 fichas de Recetas de Escándalo, PequeRecetas, Directo al Paladar y Bon Viveur. Es un catálogo integrado, sin actualizaciones automáticas. Los perfiles son selecciones culinarias orientativas. Dieta no calcula calorías. Revisa ingredientes, alergias y cantidades originales. Las fracciones se escalan según las raciones publicadas y se mantienen las unidades que no se pueden sumar entre sí. Las medidas no especificadas aparecen como «al gusto». Se omite el agua de la compra.

## Comprar

**Cesta automática (beta)** es opcional. En la app oficial de la tienda, inicia sesión, selecciona tu zona y abre el buscador. En Mesa selecciona la cadena, pulsa **Buscar y añadir** y revisa el aviso. Si aceptas, activa **Mesa · Cesta automática** en Accesibilidad. Vuelve a Mesa y pulsa de nuevo para iniciar. Si Android impide habilitar el servicio, puedes seguir usando la compra guiada.

Durante la sesión el servicio lee los controles visibles de la tienda seleccionada, introduce las búsquedas y pulsa Añadir una vez en la primera ficha compatible por ingrediente. Requiere que la tienda exponga esos controles a Android. No tiene compatibilidad verificada en dispositivos físicos. El botón Parar corta la sesión. El informe local registra las pulsaciones, sin comprobar la cesta. Verifica los productos, posibles alérgenos, cantidades y precios antes de confirmar el pedido en la tienda. La automatización no realiza pagos. Puedes desactivar el servicio en Accesibilidad.

Marca lo que ya tienes y entra en **Comprar en supermercado**. Selecciona la cadena y pulsa **Comprar con mi lista**. La tienda online se abre en una vista separada con los pendientes arriba. Selecciona tu zona y usa **Buscar**. En Mercadona se abre la página de resultados. En las demás tiendas se intenta escribir el ingrediente en un buscador visible. Si no se detecta, el nombre se copia para pegarlo. Añade el producto y pulsa **Siguiente**. Este botón solo avanza, sin marcar productos ni confirmar pedidos. **Lista** permite elegir otro artículo. Algunas tiendas bloquean navegadores integrados o exigen iniciar sesión de nuevo. En ese caso usa la app oficial con el teclado de compra.

En **Comprar por producto**, pulsa **Buscar** para abrir los resultados de Mercadona. Para las demás tiendas, **Copiar y abrir** copia el nombre del artículo y abre la aplicación o web. Pégalo en el buscador y elige el formato. Vuelve a Mesa para marcarlo. Solo se comparte el nombre del producto elegido al hacer la búsqueda.

Como alternativa, activa el teclado opcional Mesa · Compra en los ajustes de Android, vuelve a Mesa y pulsa Elegir teclado. Abre la tienda. En su buscador, toca el ingrediente para escribir su nombre y buscarlo si el campo admite esa acción. En un campo de lista de varias líneas puedes insertar todos los pendientes. Revisa las coincidencias, tamaños de envase, cantidades y precios. El pedido y el pago los confirmas tú en la tienda. La disponibilidad depende de la cadena y del código postal. Lidl Plus puede servir solo para compra presencial.

El permiso de internet se utiliza para consultar las versiones públicas en GitHub. El teclado no realiza peticiones de red, no guarda pulsaciones ni consulta el contenido de los campos. Usa Cambiar teclado antes de identificarte o pagar. Puedes desactivarlo en los ajustes del sistema en cualquier momento. Las webs se abren fuera de Mesa.

## Compilación local

En Windows se requiere JDK 17 y Android SDK Platform 35 con Build Tools 35.0.0. Desde la carpeta descomprimida, en PowerShell, ejecuta

    .\build.ps1 -Sdk "C:\ruta\android-sdk" -Jdk "C:\ruta\jdk"

La primera ejecución crea local.jks y local.pass. Guárdalos en privado para firmar futuras actualizaciones. Este repositorio excluye las claves de firma. Una compilación con una clave nueva exige desinstalar la anterior, con pérdida de los datos guardados. Conserva las claves fuera del repositorio.

## Publicar una versión

Incrementa versionCode y versionName en AndroidManifest.xml, guarda los cambios en main y sincroniza con GitHub. Al ejecutar build.ps1 en la copia oficial limpia con la firma original y acceso Git de escritura, se envía automáticamente cada versión nueva. Para pruebas usa el parámetro -SoloLocal. Una copia sin la clave oficial solo compila localmente.

El script usa una rama temporal publicar/vX.Y con el APK. GitHub Actions comprueba la firma y la versión, publica el APK en Releases y compara la descarga con el original. Tras verificarla conserva las tres publicaciones estables de Mesa más recientes y elimina las anteriores junto con sus etiquetas. No modifica borradores ni versiones preliminares. La rama temporal se elimina al terminar correctamente. Si falla, revisa Actions antes de reintentar.

La lógica y la interfaz se probaron en Chromium. La compatibilidad con los buscadores, los receptores de texto, el teclado y el proceso de compra de cada tienda queda pendiente de prueba en un teléfono real.

