# Guion en primera persona: calculo actual de formulas GASTO y VENTA

Fecha de revision: 2026-03-03

## 1. Apertura: asi lo explicaria yo

Jefe, ya revise el codigo actual del sistema y hoy el calculo de precios de las formulas esta separado en dos vistas distintas: GASTO y VENTA. Las dos parten de la misma formula y de los mismos precios unitarios de inventario, pero no persiguen el mismo objetivo.

La lista de GASTO me sirve para saber cuanto me cuesta producir la formula en materia prima. La lista de VENTA toma esa misma base tecnica y le agrega operacion, flete, margenes e IVA para llegar al precio comercial.

Lo importante es que, con la actualizacion nueva del 2 de marzo de 2026, la parte comercial ya no depende solo de valores fijos en codigo. Ahora depende de una configuracion aprobada por planta en la tabla `precios_formula_config`, con un flujo de captura y aprobacion.

## 2. Como se calcula hoy la lista de formulas GASTO

### 2.1 Que hace primero el sistema

Primero el sistema busca la formula dentro de las formulas de la planta actual. Si la formula no existe en esa planta, el calculo falla.

Despues carga el inventario de agregados de esa planta desde `inventario_agregados`, ordenado por `ultima_actualizacion` de mas reciente a mas antiguo. Eso significa que, cuando encuentra un material por tipo, normalmente toma el precio unitario mas reciente de esa planta.

### 2.2 De donde sale el precio de cada insumo

Para cada componente de la formula, el sistema busca un registro de inventario por tipo de material y toma:

- el tipo de material
- la unidad de medida del inventario
- el precio unitario del inventario
- la cantidad capturada en la formula

Los componentes que hoy entran al calculo son:

- ARENA
- GRAVA
- CEMENTO
- AGUA
- ADITIVO1
- ADITIVO2
- ADITIVO3
- DIESEL
- D46
- B19
- GRAVA_3_4
- GRAVA_3_8

Si el sistema no encuentra un material o no encuentra precio unitario, ese componente aporta cero al calculo. En aditivos, si no encuentra exactamente ADITIVO1, ADITIVO2 o ADITIVO3, intenta agarrar el primer material que empiece con `ADITIVO`.

### 2.3 Como normaliza cantidades antes de multiplicar

Antes de multiplicar cantidad por precio, el sistema intenta convertir la cantidad de la formula a la unidad del inventario.

Para liquidos como agua, aditivos y diesel:

- si el inventario esta en ml, multiplica la cantidad de la formula por 1000
- si el inventario esta en litros, deja la cantidad igual
- si el inventario esta en m3, divide entre 1000
- si el inventario esta en galones, divide entre 3.78541

Para solidos como arena, grava y cemento:

- si el inventario esta en gramos, multiplica por 1000
- si el inventario esta en kg, deja la cantidad igual
- si el inventario esta en toneladas, divide entre 1000
- si el inventario esta en libras, multiplica por 2.20462262

Para D46 y B19, el sistema trae una regla aparte: si el inventario esta en litros, divide la cantidad de la formula entre 1000; si esta en ml, la deja igual.

### 2.4 Formula exacta de GASTO

El sistema suma todos los subtotales de los insumos y con eso obtiene el costo de materia prima por m3.

La formula real hoy es:

- `costoMateriaPrimaM3 = suma de subtotales de todos los componentes`
- `costoM3 = costoMateriaPrimaM3`
- `total = costoM3 * volumenM3`

### 2.5 Lo que NO incluye hoy GASTO

La lista de GASTO hoy NO incluye:

- costo de operacion
- flete
- margen piso
- margen comercial
- margen lista
- IVA

Eso es muy importante: en este momento GASTO es costo de materia prima, no costo comercial completo.

### 2.6 Detalle tecnico que debo decir si me lo preguntan

En la respuesta tecnica del sistema aparecen dos campos, `costoMedioM3` y `costoM3`, pero hoy ambos salen iguales. Tambien el campo total se manda como `totalVenta`, aunque para esta lista en realidad representa el total de gasto para el volumen calculado. Es un nombre tecnico heredado, no cambia la logica.

## 3. Como se calcula hoy la lista de formulas VENTA

### 3.1 Base del calculo

La lista de VENTA arranca exactamente igual que GASTO: toma la misma formula, busca los mismos materiales y calcula el mismo costo de materia prima.

La diferencia es que despues le suma la parte operativa y comercial.

### 3.2 Configuracion nueva que ahora controla el precio

Con la actualizacion nueva, el sistema primero busca una configuracion activa de precios en `precios_formula_config`.

El orden de prioridad hoy es este:

- primero busca una configuracion APROBADA de la planta actual
- si no existe, busca una configuracion APROBADA global
- si no existe, toma cualquier APROBADA disponible
- si no existe la tabla o no existe ninguna aprobada, usa defaults internos

Los defaults internos actuales son:

- `costoOperacionM3 = 142.25`
- `costoFleteM3 = 144.00`
- `margenPiso = 12%`
- `margenComercial = 18%`
- `margenLista = 22%`

### 3.3 Como se calcula el flete hoy

Aqui esta uno de los cambios mas importantes contra el esquema anterior.

Hoy el flete no se calcula con una formula de diesel por rendimiento y zona como venia en la documentacion vieja. Hoy el sistema hace esto:

- toma un `costoFleteM3` base desde la configuracion aprobada
- calcula si la distancia rebasa los kilometros incluidos
- si hay kilometros excedentes, calcula un cargo adicional por km y por viaje
- ese excedente lo prorratea entre los m3 del pedido

Los parametros que usa para esto hoy son:

- `kmIncluidos`: por default 30
- `costoKmExcedente`: por default 60
- `capacidadCamionM3`: por default 2
- `viajes`: si no se lo mando manualmente, lo calcula como techo de `volumen / capacidad`

La formula exacta hoy es:

- `viajes = viajes capturados o CEILING(volumenM3 / capacidadCamionM3)`
- `kmExcedente = MAX(distanciaKm - kmIncluidos, 0)`
- `costoFleteExcedenteTotal = kmExcedente * costoKmExcedente * viajes`
- `costoFleteExcedenteM3 = costoFleteExcedenteTotal / volumenM3`
- `costoFleteTotalM3 = costoFleteBaseM3 + costoFleteExcedenteM3`

### 3.4 Como se arma el costo total del concreto en venta

Una vez que ya tengo materia prima, operacion y flete, el costo tecnico de venta queda asi:

- `costoConcreto = costoMateriaPrima + costoOperacionM3 + costoFleteTotalM3`

Sobre ese costo, el sistema calcula tres referencias:

- precio piso sin IVA
- precio comercial sin IVA
- precio lista sin IVA

Las formulas exactas son:

- `precioPisoSinIvaM3 = costoConcreto * (1 + margenPiso)`
- `precioComercialSinIvaM3 = costoConcreto * (1 + margenComercial)`
- `precioListaSinIvaM3 = costoConcreto * (1 + margenLista)`

Luego, el sistema toma como base final el precio comercial, no el de lista:

- `precioBaseSinIvaM3 = precioComercialSinIvaM3`
- `precioConIvaM3 = precioBaseSinIvaM3 * (1 + IVA)`
- `totalVenta = precioConIvaM3 * volumenM3`

El IVA por default hoy es 16%.

### 3.5 Ejemplo rapido con numeros para que se entienda

Si yo explico un ejemplo didactico con valores simples:

- supongo `costoMateriaPrima = 1000.00` por m3
- tomo `volumen = 4 m3`
- tomo `distancia = 45 km`
- dejo defaults del sistema: `kmIncluidos = 30`, `costoKmExcedente = 60`, `capacidad = 2`, `costoOperacion = 142.25`, `costoFleteBase = 144`, `margenComercial = 18%`, `IVA = 16%`

Entonces:

- viajes automaticos = `CEILING(4 / 2) = 2`
- km excedente = `45 - 30 = 15`
- flete excedente total = `15 * 60 * 2 = 1800`
- flete excedente por m3 = `1800 / 4 = 450`
- flete total por m3 = `144 + 450 = 594`
- costo concreto por m3 = `1000 + 142.25 + 594 = 1736.25`
- precio comercial sin IVA = `1736.25 * 1.18 = 2048.775`
- precio final con IVA = `2048.775 * 1.16 = 2376.579`
- total del pedido = `2376.579 * 4 = 9506.316`

Dicho en redondeo comercial, yo lo explicaria como:

- precio final aproximado por m3: `2376.58`
- total aproximado del pedido: `9506.32`

## 4. Como se relaciona esto con lo nuevo actualizado

### 4.1 Que cambio de fondo

Lo nuevo actualizado del 2 de marzo de 2026 metio una capa de control formal para precios comerciales.

Antes, el concepto estaba mas orientado a parametros sueltos y a una logica mas vieja de diesel, rendimiento, utilidad y factor por zona. De hecho, la documentacion vieja que ya existe en `docs` todavia describe ese esquema anterior.

Hoy, la logica que SI esta viva en el codigo ya cambio a este modelo:

- Contaduria o administracion captura una nueva version de costos y margenes
- esa version se guarda como `PENDIENTE`
- solo Admin la puede aprobar o rechazar
- cuando Admin aprueba una nueva version, la version aprobada anterior de esa misma planta pasa a `REEMPLAZADA`
- Venta ya no toma una hoja vieja fija: toma la configuracion aprobada vigente de su planta

### 4.2 Que significa esto en negocio

En terminos de negocio, esto significa que ahora yo puedo cambiar:

- costo de operacion por m3
- costo de flete base por m3
- margen piso
- margen comercial
- margen lista

sin tocar el codigo y sin volver a desplegar la aplicacion, siempre y cuando el cambio pase por captura y aprobacion.

Eso vuelve mas controlable el precio final y deja trazabilidad de quien capturo, quien aprobo y desde cuando aplica.

### 4.3 Como se conectan GASTO y VENTA en la practica

La relacion entre ambas listas hoy es directa:

- GASTO me da el piso tecnico de materia prima
- VENTA toma ese mismo piso tecnico
- VENTA le agrega operacion y flete
- VENTA despues aplica margenes
- VENTA finalmente agrega IVA

Dicho simple: GASTO me dice cuanto me cuesta la mezcla en insumos; VENTA me dice en cuanto la puedo vender con la politica vigente aprobada.

## 5. Lo que hoy sigue legado, visible o pendiente

### 5.1 Zona comercial

Aunque la API todavia recibe `zona` y `factorZona`, hoy el calculo activo deja `factorZona = 1`. En otras palabras, la zona se guarda y se muestra, pero en este momento no esta moviendo el precio final dentro de la formula activa.

Si me preguntan directo, la respuesta correcta es: hoy la zona esta presente como parametro heredado, pero no esta impactando el resultado numerico del calculo de venta.

### 5.2 Precio diesel

Aunque la API todavia recibe `precioDiesel`, ya no se usa como antes para una formula real de diesel por rendimiento.

Hoy ese parametro solo queda como una compatibilidad heredada: si no mandan `costoKmExcedente` ni `costoKm`, el sistema reutiliza `precioDiesel` como si fuera el costo por km excedente.

O sea: tecnicamente sigue entrando, pero ya no significa "precio del litro de diesel" dentro del calculo final actual.

### 5.3 Funciones antiguas que siguen en el codigo

Todavia existen funciones auxiliares para resolver utilidad por zona y factor de zona, pero el flujo activo de calculo ya no las esta invocando para esta pantalla. Eso significa que hay piezas heredadas que quedaron visibles, aunque el calculo real ya cambio.

## 6. Preguntas que me pueden hacer y como las responderia

### Pregunta 1: entonces GASTO ya incluye costo de operacion?

No. Hoy GASTO solo suma materia prima. Si quieren ver operacion, flete, margenes e IVA, eso ya pertenece a VENTA.

### Pregunta 2: por que en GASTO aparecen `costoMedioM3` y `costoM3` si valen lo mismo?

Porque el endpoint conserva una estructura tecnica heredada. En la logica actual, ambos terminan iguales porque no se agrega nada mas aparte de materia prima.

### Pregunta 3: quien puede cambiar lo que se usa para vender?

Contaduria, administracion o admin pueden capturar una nueva version pendiente. Pero solo Admin la puede aprobar. Hasta que no se aprueba, Venta no la usa.

### Pregunta 4: que pasa si no hay configuracion aprobada?

El sistema se protege con defaults internos: operacion 142.25, flete base 144.00, margen piso 12%, margen comercial 18% y margen lista 22%.

### Pregunta 5: la zona hoy encarece el precio?

No en la logica activa actual. Aunque el parametro existe, hoy el factor de zona se queda en 1 y no cambia el numero final.

### Pregunta 6: entonces para que se siguen viendo zona y diesel?

Porque quedaron como parametros heredados para compatibilidad y para no romper integraciones previas. Pero el calculo nuevo ya esta basado en configuracion aprobada y en km excedente.

### Pregunta 7: cual es hoy el precio final que realmente usa Venta?

El sistema calcula tres referencias sin IVA: piso, comercial y lista. Pero el precio final que devuelve como venta es el precio comercial con IVA.

### Pregunta 8: de donde sale el precio unitario de cada material?

Sale de `inventario_agregados` de la planta actual. Como la consulta viene ordenada por `ultima_actualizacion` descendente, en la practica toma el precio mas reciente que encuentre para ese tipo de material.

### Pregunta 9: que gano la empresa con la actualizacion?

Gano control, trazabilidad y velocidad. Ahora el area administrativa puede ajustar costos base y margenes por planta con aprobacion formal, sin depender de que alguien cambie codigo.

## 7. Cierre corto para decirlo en una sola frase

Si yo lo resumo en una sola frase: hoy GASTO me calcula el costo puro de la formula por materia prima, y VENTA toma ese mismo costo base para convertirlo en precio comercial usando una configuracion aprobada por planta, mas flete, mas margenes y mas IVA.

## 8. Respaldo tecnico por si me piden evidencia

Esto lo revise directamente en el codigo actual:

- `AuthController.java`: calculo de GASTO y VENTA
- `PrecioFormulaConfigDAO.java`: defaults, prioridad de configuracion activa y flujo de aprobacion
- `AgregadoDAO.java`: origen del precio unitario de materiales
- `db/migracion_precios_formula_config_20260302.sql`: estructura de la tabla nueva

Si me preguntan si la documentacion vieja sigue vigente, la respuesta correcta es no: la referencia vigente es el codigo actual y la migracion nueva de `precios_formula_config`.
