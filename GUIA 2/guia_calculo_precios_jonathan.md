# Guía de cálculo de precios del concreto
Creada por Jonathan de Leon Luna

## Propósito
Esta guía explica, de forma clara y ordenada, cómo se calcula el precio del concreto dentro del sistema. El objetivo es que cualquier persona pueda entender de dónde salen los cuatro números más importantes:

- `Costo MP`
- `Costo Concreto`
- `Precio sin IVA`
- `Precio con IVA`

También sirve para saber qué dato hay que revisar cuando un precio sale mal.

## La idea completa en una sola frase
Primero se calcula cuánto cuesta la materia prima de una fórmula. Después se le suma el costo de operación y el flete. Ese resultado forma el costo del concreto. Luego se aplica el margen comercial para obtener el precio sin IVA, y al final se aplica el IVA para obtener el precio final.

## Qué significa cada concepto

### Costo MP
`Costo MP` significa `Costo de Materia Prima`.

Es la suma del costo de todos los materiales que usa una fórmula para producir `1 m3`.

Aquí entran materiales como:
- cemento
- arena o polvo
- grava
- agua
- B19
- D46
- cualquier otro material que forme parte de la fórmula

Si un material tiene cantidad en la fórmula y además tiene precio unitario en inventario, ese material participa en el `Costo MP`.

### Costo Concreto
`Costo Concreto` es el costo completo por `1 m3` antes de utilidad comercial e IVA.

Se obtiene sumando:
- `Costo MP`
- `Costo Operación por m3`
- `Costo Flete por m3`

Es decir: aquí el sistema ya no ve solo material. Aquí ya se está metiendo la carga operativa y logística.

### Precio sin IVA
Es el precio comercial antes de impuestos.

Sale de aplicar un margen al `Costo Concreto`.

### Precio con IVA
Es el precio final para venta cuando ya se agrega el impuesto.

## Los datos que alimentan el cálculo
Para que el sistema calcule bien, necesita cuatro grupos de datos.

### 1. Fórmula
La fórmula dice cuánta cantidad de cada material se usa para producir `1 m3`.

Ejemplos de captura:
- cemento en `kg`
- arena en `kg`
- grava en `kg`
- agua en `L`
- B19 en `ml`
- D46 en `ml`

La fórmula no trae dinero. Solo trae cantidades.

### 2. Precio unitario del inventario
El inventario dice cuánto cuesta una unidad de cada material.

Ejemplos:
- cemento: `$4.00 por kg`
- arena: `$0.26351 por kg`
- grava 3/4: `$0.33033 por kg`
- agua: `$0.01000 por L`
- B19: `$0.02540 por ml`
- D46: `$0.06175 por ml`

Aquí sí entra el dinero.

### 3. Configuración global
La configuración global aporta los costos generales por `m3`.

Ejemplos:
- costo de operación
- costo de flete
- margen comercial
- margen piso
- margen lista

Para el precio comercial, lo más importante es:
- `Costo Operación m3`
- `Costo Flete m3`
- `Margen Comercial`

### 4. IVA
El IVA se aplica al final, después de calcular el precio sin IVA.

## Paso 1. Cómo se calcula el Costo MP
Cada material se calcula así:

```text
Subtotal del material = Cantidad de la fórmula x Precio unitario
```

Después se suman todos los subtotales:

```text
Costo MP = suma de todos los subtotales
```

### Ejemplo real
Si una fórmula usa:
- `223.321 kg` de cemento a `$4.00000`
- `991.841 kg` de arena a `$0.26351`
- `661.227 kg` de grava 3/4 a `$0.33033`
- `207.785 L` de agua a `$0.01000`
- `669.962 ml` de B19 a `$0.02540`
- `1116.603 ml` de D46 a `$0.06175`

Entonces el cálculo queda:

```text
Cemento = 223.321 x 4.00000 = 893.28
Arena   = 991.841 x 0.26351 = 261.36
Grava   = 661.227 x 0.33033 = 218.42
Agua    = 207.785 x 0.01000 =   2.08
B19     = 669.962 x 0.02540 =  17.02
D46     = 1116.603 x 0.06175 = 68.95

Costo MP = 893.28 + 261.36 + 218.42 + 2.08 + 17.02 + 68.95
Costo MP = 1461.11
```

Consejo: si el `Costo MP` sale exageradamente alto o demasiado bajo, casi siempre el error está en una de estas tres cosas:
- la cantidad de la fórmula
- el precio unitario
- la unidad capturada

## Paso 2. Cómo se calcula el Costo Concreto
Una vez que ya existe el `Costo MP`, el sistema le suma la carga global por `m3`.

La fórmula es esta:

```text
Costo Concreto = Costo MP + Costo Operación m3 + Costo Flete m3
```

### Ejemplo
Si:
- `Costo MP = 1461.11`
- `Costo Operación m3 = 367.93`
- `Costo Flete m3 = 144.00`

Entonces:

```text
Costo Concreto = 1461.11 + 367.93 + 144.00
Costo Concreto = 1973.04
```

Importante: el `Costo Operación` y el `Costo Flete` no cambian el `Costo MP`. Solo cambian el `Costo Concreto`.

## Paso 3. Cómo se calcula el Precio sin IVA
El precio comercial sin IVA se obtiene aplicando el margen comercial al costo del concreto.

La fórmula es:

```text
Precio sin IVA = Costo Concreto x (1 + Margen Comercial)
```

Si el margen comercial es `20%`, entonces:

```text
Precio sin IVA = Costo Concreto x 1.20
```

### Ejemplo
Si:
- `Costo Concreto = 1973.04`
- `Margen Comercial = 20%`

Entonces:

```text
Precio sin IVA = 1973.04 x 1.20
Precio sin IVA = 2367.65
```

## Paso 4. Cómo se calcula el Precio con IVA
El IVA siempre entra al final.

La fórmula es:

```text
Precio con IVA = Precio sin IVA x (1 + IVA)
```

Si el IVA es `16%`, entonces:

```text
Precio con IVA = Precio sin IVA x 1.16
```

### Ejemplo
Si:
- `Precio sin IVA = 2367.65`
- `IVA = 16%`

Entonces:

```text
Precio con IVA = 2367.65 x 1.16
Precio con IVA = 2746.47
```

## Resumen del flujo completo
El orden correcto del cálculo es este:

1. Se toma la fórmula por `1 m3`.
2. Se multiplican cantidades por precios unitarios.
3. Se suman los subtotales y sale el `Costo MP`.
4. Se suma operación y flete y sale el `Costo Concreto`.
5. Se aplica el margen comercial y sale el `Precio sin IVA`.
6. Se aplica el IVA y sale el `Precio con IVA`.

## Qué dato mueve cada resultado

### Si cambias una fórmula
Cambia:
- `Costo MP`
- `Costo Concreto`
- `Precio sin IVA`
- `Precio con IVA`

### Si cambias un precio unitario
Cambia:
- `Costo MP`
- `Costo Concreto`
- `Precio sin IVA`
- `Precio con IVA`

### Si cambias costo de operación
No cambia:
- `Costo MP`

Sí cambia:
- `Costo Concreto`
- `Precio sin IVA`
- `Precio con IVA`

### Si cambias flete
No cambia:
- `Costo MP`

Sí cambia:
- `Costo Concreto`
- `Precio sin IVA`
- `Precio con IVA`

### Si cambias margen comercial
No cambia:
- `Costo MP`
- `Costo Concreto`

Sí cambia:
- `Precio sin IVA`
- `Precio con IVA`

### Si cambias IVA
No cambia:
- `Costo MP`
- `Costo Concreto`
- `Precio sin IVA`

Sí cambia:
- `Precio con IVA`

## Cómo detectar dónde está el error

### Caso 1. El MP está mal
Revisa:
- cantidades de la fórmula
- precios unitarios
- unidad de medida

Si el error está aquí, todo lo demás se arrastra.

### Caso 2. El MP está bien pero el concreto está mal
Revisa:
- costo operación
- flete

### Caso 3. El concreto está bien pero el precio sin IVA está mal
Revisa:
- margen comercial

### Caso 4. El precio sin IVA está bien pero el con IVA está mal
Revisa:
- IVA

## Errores más comunes

### Error de unidad
Este es uno de los errores más peligrosos.

Ejemplo:
- capturar precio por litro como si fuera precio por mililitro
- capturar precio por tonelada como si fuera por kilogramo

Eso puede inflar o reventar por completo el `Costo MP`.

### Error de fórmula plana
Si todas las fórmulas se capturan casi iguales, los precios se empiezan a parecer demasiado, aunque las resistencias sean distintas.

### Error de inventario incompleto
Si una fórmula usa un material pero ese material no existe en inventario con precio correcto, el cálculo se deforma.

### Error de pensar que el margen arregla todo
El margen no corrige un `MP` mal capturado. Solo multiplica sobre lo que ya existe.

## Configuración consistente de planta 1
Para una configuración global única y consistente, la base usada fue esta:

- `Costo Operación m3 = 367.93`
- `Costo Flete m3 = 144.00`
- `Margen Comercial = 20%`
- `IVA = 16%`

Entonces la parte fija por `m3` queda así:

```text
Carga global = 367.93 + 144.00
Carga global = 511.93
```

Y el flujo queda:

```text
Costo Concreto = Costo MP + 511.93
Precio sin IVA = Costo Concreto x 1.20
Precio con IVA = Precio sin IVA x 1.16
```

## Qué significa decir que una base está bien clavada
Una base está bien clavada cuando pasa esta prueba:

- la fórmula tiene cantidades coherentes
- el inventario tiene precios unitarios coherentes
- el `Costo MP` sale bien
- el `Costo Concreto` sale bien
- el `Precio sin IVA` sale bien
- el `Precio con IVA` sale bien

Si uno de esos pasos falla, el precio final deja de ser confiable.

## Anexo matemático profesional

### Notación
Sea una fórmula compuesta por `n` materiales.

Definimos:

- `q_i`: cantidad del material `i` usada por `1 m3`
- `p_i`: precio unitario del material `i`
- `CO`: costo de operación por `m3`
- `CF`: costo de flete por `m3`
- `m`: margen comercial en forma decimal
- `v`: IVA en forma decimal

### Costo de materia prima

```text
MP = Σ(q_i x p_i)
```

Es decir:

```text
MP = (q_1 x p_1) + (q_2 x p_2) + ... + (q_n x p_n)
```

### Costo de concreto

```text
CC = MP + CO + CF
```

### Precio comercial sin IVA

```text
PSI = CC x (1 + m)
```

### Precio comercial con IVA

```text
PCI = PSI x (1 + v)
```

### Forma expandida completa

```text
PCI = [ ( Σ(q_i x p_i) ) + CO + CF ] x (1 + m) x (1 + v)
```

### Lectura de la fórmula completa
La venta final de `1 m3` depende de tres capas:

1. `Materia prima`
2. `Carga global`
3. `Márgenes e impuestos`

Esto permite separar el análisis con limpieza:
- si falla el `MP`, el problema está en fórmula o inventario
- si falla el `CC`, el problema está en operación o flete
- si falla el `PSI`, el problema está en margen
- si falla el `PCI`, el problema está en IVA

## Cierre
Cuando el sistema está bien alimentado, el cálculo del precio deja de ser una caja negra. Se vuelve una cadena ordenada y auditable.

Primero se valida la fórmula. Después se valida el inventario. Luego la carga global. Después el margen. Y por último el IVA.

Si se respeta ese orden, el precio deja de parecer magia y se convierte en un número explicable.
