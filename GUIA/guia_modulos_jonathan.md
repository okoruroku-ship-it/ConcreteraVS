# Guía operativa del sistema Concretera
Creada por Jonathan de Leon Luna

## Bienvenida
Esta guía está pensada para acompañar el trabajo diario de la planta. La idea no es solo decir dónde hacer clic, sino explicar qué hace cada módulo, qué datos hay que capturar y cómo evitar errores que luego afectan inventarios, cotizaciones, ventas y precios por resistencia.

La guía está escrita con palabras sencillas para que cualquier persona pueda entenderla rápido. Aun así, al final incluye un anexo matemático formal para revisión técnica, auditoría y validación de negocio.

## Cómo está organizado el sistema
Imagina el sistema como un edificio con varias áreas de trabajo. Cada sesión abre una parte distinta del edificio:
- **Venta** atiende clientes, cotiza, cobra y convierte cotizaciones en ventas.
- **Contaduría** controla costos, inventario de agregados, configuración de precios y documentos financieros.
- **Administración** coordina producción, mantenimiento, combustible e inventarios operativos.
- **Comprador** mueve compras, recepciones y control de abastecimiento.
- **Laboratorio** revisa calidad, muestras y resistencia.
- **Gerente** observa la operación completa y toma decisiones de seguimiento.
- **Admin** tiene visión global y puede entrar a casi todo.

## Regla general para capturar bien
Antes de guardar cualquier dato, haz esta revisión corta:
- **Dato correcto:** el número sí representa lo que pasó en la vida real.
- **Unidad correcta:** kg, ml, L, m3 o la unidad que corresponda.
- **Ubicación correcta:** planta, sesión y módulo correctos.
- **Impacto correcto:** si cambias algo global, entiendes qué módulos se moverán después.

Un error pequeño en unidad o precio unitario puede volver loco todo el sistema. Por ejemplo, un aditivo comprado por litro no debe guardarse como si costara lo mismo por mililitro. Ese tipo de error infla los costos de materia prima y descompone todos los precios.

## Ruta sana de trabajo
Cuando el sistema se usa bien, el orden lógico es este:
1. Primero se capturan materiales e inventarios.
2. Después se revisa la fórmula o resistencia.
3. Luego se configura costo de operación, flete y márgenes.
4. Más tarde se consulta el precio por resistencia.
5. Finalmente se cotiza, se vende y se factura.

Si se hace al revés, normalmente aparecen precios absurdos, cotizaciones mal calculadas o PDFs que no coinciden con la intención del usuario.

## Sesión Venta
La sesión de Venta es la parte del sistema que toca al cliente. Aquí nacen las cotizaciones, se revisan precios comerciales, se registran pagos y se preparan documentos de venta.

### Clientes
Este módulo funciona como la libreta oficial de clientes. Aquí se guardan nombre, teléfono, correo, dirección y demás datos básicos.

Conviene usarlo cuando:
- llega un cliente nuevo
- un cliente cambia de teléfono o razón social
- hay que verificar si ya existe antes de duplicarlo

Buenas prácticas:
- busca antes de crear
- escribe nombres completos
- revisa bien teléfono y correo
- evita crear el mismo cliente con variantes pequeñas del nombre

Si este módulo está limpio, los demás módulos trabajan con mucha menos confusión.

### Cotizaciones
Cotizaciones es la puerta de entrada comercial. Sirve para ofrecer precio al cliente sin registrar todavía una venta definitiva.

Aquí normalmente se hace esto:
- se elige al cliente
- se selecciona la resistencia o producto
- se capturan los m3 solicitados
- se revisa el precio calculado
- se genera la cotización y su PDF

Este módulo es muy importante porque es donde se ve si la configuración de precios realmente está sana. Si una cotización sale demasiado alta o demasiado baja, casi nunca el problema empieza aquí; casi siempre viene desde inventario, fórmula o configuración de precios.

### Lista de precios por resistencia
Este módulo es como una ventana de consulta. No está pensado para capturar materiales, sino para revisar cuánto cuesta vender cada resistencia con la configuración actual.

Sirve para responder preguntas como:
- cuánto vale hoy una resistencia
- cuánto cuesta sin IVA y con IVA
- si el margen comercial está funcionando como se espera

Es uno de los mejores lugares para validar si una modificación global tuvo sentido.

### Lista de costos por resistencia
Aquí se revisa el costo antes de vender. Es decir, ayuda a separar el costo real de producción del precio final al cliente.

Te ayuda a ver:
- materia prima por m3
- costo de operación por m3
- costo de flete por m3
- costo total antes de margen

Cuando una resistencia se dispara de precio, este módulo ayuda a ubicar si el problema nació en MP, operación o flete.

### Pagos
Este módulo sirve para registrar abonos, revisar saldos y dejar claro cuánto falta por cobrar.

Su uso correcto es simple:
- localizar la nota o venta correcta
- capturar monto y referencia
- guardar el movimiento
- confirmar el saldo restante

Un pago mal capturado no afecta la fórmula de precios, pero sí puede afectar reportes, estados de cuenta y cierre de cobranza.

### Ventas
Ventas es el paso donde la operación comercial deja de ser propuesta y se vuelve compromiso real.

Aquí se debe cuidar:
- cliente correcto
- cantidad correcta en m3
- precio correcto según el formulario
- fechas y condiciones claras

Una venta bien capturada debe coincidir con la lógica de la cotización y con el PDF final. Si el PDF muestra cantidades o importes que no coinciden con lo esperado, hay que revisar la lógica de impresión, no volver a inventar el precio.

### Facturación
Este módulo toma la operación ya aprobada y la prepara para documento fiscal.

Antes de usarlo, conviene validar:
- cliente correcto
- uso CFDI
- forma de pago
- método de pago
- subtotal y total correctos

Facturación no es el lugar para “corregir a mano” una venta mal calculada. Si algo llegó mal hasta aquí, lo correcto es arreglar el origen.

## Sesión Contaduría
La sesión de Contaduría es el corazón financiero del sistema. Aquí se hace el trabajo más delicado para que los precios de venta nazcan sanos.

### Notas de venta
Este módulo permite consultar notas ya generadas y revisar documentos financieros relacionados con la operación.

Es útil para:
- revisar historial
- validar documentos emitidos
- comparar cobros, ventas y notas existentes

### Facturación
Desde Contaduría, la facturación tiene un enfoque más de control y validación. Sirve para revisar qué documentos sí están listos para pasar a la siguiente fase.

Su valor principal es mantener ordenado el flujo documental.

### Concreteras
Este módulo ayuda a ubicarse en la planta correcta. Parece simple, pero es muy importante porque gran parte del sistema depende de la planta activa.

Si una persona captura en la planta equivocada:
- puede modificar inventario ajeno
- puede alterar precios de otra operación
- puede aprobar configuraciones que no correspondían

### Inventarios
Este módulo maneja el inventario general del sistema. No debe confundirse con Inventario agregados.

La diferencia práctica es esta:
- **Inventarios** controla existencias generales y movimientos operativos.
- **Inventario agregados** controla los materiales que alimentan costos de fórmulas y precios.

### Inventario agregados
Este es uno de los módulos más sensibles del sistema porque aquí viven los precios unitarios que después se multiplican dentro de las fórmulas.

Cada registro guarda la identidad económica de un material:
- material tipo
- nombre específico
- cantidad
- unidad de medida
- precio unitario

Si este módulo está bien capturado, los cálculos comienzan bien. Si está mal capturado, ninguna combinación de margen arregla de verdad el problema.

#### Qué hace exactamente
Este módulo define cuánto cuesta cada insumo cuando una resistencia consume materiales. Dicho de forma sencilla: aquí se pone la etiqueta de precio de cada material.

Cuando una fórmula usa arena, cemento, aditivos o grava, el sistema entra aquí para saber cuánto vale cada uno. Por eso un error en este módulo puede moverse a:
- lista de costos por resistencia
- lista de precios por resistencia
- cotizaciones
- ventas
- PDFs

#### Cómo llenarlo bien
Piensa en cada material como una cajita con cinco preguntas:
1. **Qué material es**
2. **Cómo lo vas a llamar**
3. **Cuánto tienes**
4. **En qué unidad lo mides**
5. **Cuánto cuesta una unidad**

La regla más importante es que la unidad y el precio deben hablar el mismo idioma.

Ejemplos sanos:
- si compras B19 por litro y quieres guardarlo por mililitro, debes convertir el precio
- si un material se mueve por kg, no lo guardes como si el precio fuera por tonelada
- si la grava entra por kg, su unitario también debe pensarse por kg

#### Llenado recomendado paso a paso
#### Paso 1. Busca antes de crear
Antes de dar de alta un material, verifica si ya existe uno igual en esa planta. Si aparecen varias filas del mismo material con precios diferentes, el sistema puede terminar usando la más reciente y alterar costos sin que el usuario lo note a simple vista.

#### Paso 2. Revisa la unidad con calma
La mayoría de los errores graves nacen aquí. Si una persona tiene prisa y captura una unidad equivocada, el importe calculado se puede ir diez, cien o mil veces arriba.

#### Paso 3. Captura el precio unitario real
No pongas un precio “aproximado” para salir del paso. Lo correcto es capturar el valor que verdaderamente corresponde a esa unidad.

#### Paso 4. Haz una prueba mental
Antes de guardar, pregúntate si el importe luce lógico. Si un aditivo pequeño termina costando más que todo el cemento de la mezcla, casi seguro hay un problema.

#### Paso 5. Guarda solo cuando todo tenga sentido
Si todavía hay duda, es mejor esperar cinco minutos y revisar que guardar algo mal que luego va a mover todas las resistencias.

#### Señales claras de error
- hay materiales duplicados
- el mismo material aparece con unidades distintas sin explicación
- un aditivo pequeño arroja importes gigantes
- una resistencia sencilla termina costando más que una de mayor nivel

#### Qué revisar cuando un precio sale raro
Cuando una resistencia se dispara de precio, este es el orden correcto de revisión:
1. revisar inventario agregados
2. revisar fórmula
3. revisar costo de operación
4. revisar flete
5. revisar margen

Ese orden importa. El margen es el último ajuste, no el parche universal.

#### Mini checklist para este módulo
- el material es el correcto
- la planta es la correcta
- la unidad es la correcta
- el precio unitario corresponde a esa unidad
- no existe otra fila duplicada que vaya a interferir

### Config. precios por resistencia
Este es el módulo más importante para transformar costos en precios de venta. Aquí no se capturan materiales; aquí se define cómo se comporta la política comercial de la planta.

#### Qué controla este módulo
Desde aquí se capturan:
- costo de operación por m3
- costo de flete por m3
- margen piso
- margen comercial
- margen lista
- vigencia desde
- vigencia hasta
- observaciones

También permite guardar versiones y pasarlas por flujo de aprobación.

#### Qué significa cada campo
**Costo de operación por m3** representa lo que cuesta operar la planta por cada metro cúbico producido. Aquí normalmente se reflejan gastos mensuales prorrateados: nómina, energía, mantenimiento, renta, seguridad, depreciación y otros conceptos administrativos u operativos.

**Costo de flete por m3** representa el costo base de mover el concreto. Puede incluir diésel, mantenimiento de unidades, casetas, seguros y gastos relacionados con el traslado.

**Margen piso** es el margen mínimo sano. Sirve como límite para no regalar el producto.

**Margen comercial** es el margen normal de trabajo. Es el que suele usarse como referencia principal para venta.

**Margen lista** es un precio de referencia más alto, útil como techo comercial o lista de consulta.

**Vigencias** ayudan a saber desde cuándo y hasta cuándo aplica una configuración.

**Observaciones** explican qué se cambió y por qué. Una observación clara ahorra muchos problemas cuando alguien vuelve a revisar esa configuración semanas después.

#### Cómo llenarlo con seguridad
#### Paso 1. Confirma la planta
Nunca captures una versión sin revisar primero en qué planta estás. Una configuración global mal puesta en la planta incorrecta puede alterar todo un catálogo.

#### Paso 2. Revisa primero el costo base
Antes de pensar en el margen, confirma que los materiales y la fórmula estén lógicos. Si el costo base ya viene mal, el margen solo va a multiplicar el error.

#### Paso 3. Captura costo de operación
El formulario interno de operación sirve para concentrar gastos mensuales y repartirlos por volumen. Aquí conviene trabajar con datos reales y respaldados.

#### Paso 4. Captura costo de flete
El formulario de flete ayuda a separar el costo de traslado del costo puro de producción. Esto vuelve más claro por qué una planta puede vender más caro o más barato según su logística.

#### Paso 5. Ajusta márgenes
Los márgenes deben moverse con intención. Un cambio pequeño puede alterar muchas resistencias al mismo tiempo.

#### Paso 6. Valida resistencias clave
Antes de aprobar una versión, revisa por lo menos:
- una resistencia base
- una resistencia media
- una resistencia alta

Con eso puedes detectar si la configuración quedó sana de forma general y no solo para un caso aislado.

#### Qué no hacer en este módulo
- no usar el margen para esconder un error de inventario
- no aprobar sin revisar resistencias reales
- no dejar vigencias confusas
- no guardar observaciones vacías

#### Qué escribir en observaciones
Una observación útil explica la historia del cambio. Ejemplo bueno:
- Ajuste de margen comercial a 18.00 y corrección de unitario de aditivo B19 en planta Cancún.

Ejemplo pobre:
- prueba

#### Cuándo un problema nace aquí y cuándo no
Si todas las resistencias suben o bajan de forma pareja, probablemente el cambio nació aquí. Si solo una resistencia se rompe y las demás siguen lógicas, casi siempre el problema está en materiales o fórmula.

### Lista de precios por resistencia
En Contaduría este módulo sirve como tablero de validación. Permite revisar si el resultado final de la política de precios coincide con lo esperado.

Es ideal para:
- validar una nueva configuración
- comparar resistencias
- confirmar que el IVA y el precio final tengan coherencia

### Personal
Este módulo ordena información del personal relacionado con la operación administrativa o contable. Su valor está en mantener estructura y trazabilidad.

### Mantenimientos
Aquí se concentra el seguimiento financiero y operativo de mantenimiento. Ayuda a no perder de vista gastos recurrentes y necesidades de servicio.

### Carga de diésel
Sirve para registrar combustible y seguir su impacto. Es importante porque el diésel puede terminar afectando operación, transporte y costos indirectos.

### Consumo
Permite registrar consumo de materiales, combustible u otros recursos. Bien usado, ayuda a detectar dónde se está yendo el costo.

### Control agregados
Es un módulo de vigilancia sobre agregados y materiales. Sirve para revisar de forma más directa qué está entrando, qué existe y qué puede requerir ajuste.

### Admin/Conta+
Este módulo funciona como zona de apoyo administrativo-contable. Su utilidad depende del proceso interno, pero generalmente ayuda a consolidar información de control.

### Expedientes
Sirve para almacenar y consultar documentación. Ayuda a conservar orden, soporte y trazabilidad del trabajo.

## Sesión Administración
Administración es la zona donde se conectan operación y control interno. Aquí el objetivo es que la planta funcione bien todos los días.

### Producción
Producción permite revisar la salida operativa del concreto, programación y seguimiento del trabajo diario. Es útil para tener claro qué se está haciendo realmente en la planta.

### Mantenimientos
Este módulo ayuda a seguir servicios, solicitudes y estado de equipos. Cuando se usa bien, evita que las fallas sorprendan a la operación.

### Carga de diésel
Desde Administración, el enfoque es más práctico: registrar cargas y asegurar que el consumo tenga control.

### Inventarios
Sirve para vigilar existencias generales y apoyar a la operación para que no falte material ni se duplique captura.

### Inventario agregados
Desde esta sesión, Inventario agregados se usa para ver el mismo dato delicado desde una mirada operativa. Si se toca aquí, debe tocarse con la misma disciplina que en Contaduría.

### Config. precios por resistencia
En Administración, este módulo ayuda a revisar el impacto operativo de la configuración. No es solo un tema comercial; también deja ver si la estructura de costos de la planta es sana.

### Lista de precios por resistencia
Sirve para ver el resultado comercial con enfoque de operación. Es decir, permite juzgar si el precio que sale sí tiene lógica frente a la realidad de la planta.

## Sesión Comprador
Comprador cuida el abastecimiento. Su misión es que nunca falte material y que las compras entren con orden.

### Órdenes
Aquí se generan órdenes de compra. Es donde se formaliza qué se va a pedir, a quién, en qué cantidad y bajo qué fecha o condición.

### Recepción
Este módulo se usa cuando la compra ya llegó. Sirve para confirmar recepción, cantidades y estado.

### Flujo requisición-OC
Es un módulo de seguimiento. Ayuda a ver la historia completa desde la necesidad hasta la orden emitida. Muy útil para no perder pasos intermedios.

### Inventario
Permite revisar existencias desde el punto de vista de abastecimiento. Es la base para decidir cuándo comprar.

### Consumo
Muestra cuánto se está usando y con qué ritmo. Eso ayuda a prever faltantes y a detectar materiales de alta salida.

### Inventario MP
Este módulo se concentra en materia prima. Para compras es clave porque conecta consumo, existencia y necesidad de reposición.

### Logística despacho
Ayuda a coordinar la salida o recepción relacionada con la compra. Es la parte que conecta material, tiempo y movimiento físico.

## Sesión Laboratorio
Laboratorio protege la calidad. Su trabajo no es vender ni comprar, sino asegurar que la mezcla y el desempeño se mantengan dentro de lo esperado.

### Aprobación slump
Este módulo se usa para validar trabajabilidad antes de seguir adelante. Es un control de calidad temprano que ayuda a evitar problemas posteriores.

### Trazabilidad muestras
Sirve para seguir la historia de una muestra: de dónde salió, cuándo se tomó y qué ocurrió con ella después. Sin trazabilidad, la calidad pierde memoria.

### Resistencias
Aquí se revisan formulaciones y comportamiento técnico. Es una parte clave para entender si lo que se vende también cumple.

### Inventario MP
Desde Laboratorio, este módulo apoya la revisión de materiales que afectan resultados de mezcla y ensayo.

## Sesión Gerente
La sesión de Gerente permite tener una vista más amplia del sistema. Sirve para tomar decisiones, revisar tendencias y detectar focos rojos.

### Cronograma dinámico
Ayuda a ordenar actividades y producción en el tiempo. Es muy útil para anticiparse y no trabajar solo reaccionando.

### Entradas suministro
Permite vigilar qué insumos están entrando a la operación y en qué momento.

### Dosificación
Este módulo conecta la operación real con la lógica técnica de mezcla. Es clave para entender cómo se está preparando el producto.

### Mi concretera
Sirve como mirada general de la planta. Ayuda a revisar estado, contexto operativo y puntos importantes del día a día.

### Inventario
Desde Gerencia, inventario es una ventana de control y no solo de captura. Permite detectar si hay riesgo de escasez, exceso o mala administración de materiales.

## ADMIN global
Admin es la sesión de alcance total. No se limita a un solo proceso; coordina personas, plantas, permisos y módulos estratégicos.

### Clientes
Permite administrar el catálogo general de clientes y mantenerlo limpio para todas las áreas.

### Notas de venta
Sirve para revisar notas existentes con enfoque global de supervisión.

### Facturar
Ayuda a controlar el proceso central de facturación cuando se requiere una vista más alta del sistema.

### Usuarios
Es el módulo donde se crean usuarios, se editan y se les asignan roles. Si este módulo está mal administrado, los demás módulos se vuelven inseguros o confusos.

### Concreteras
Sirve para administrar las plantas o concreteras registradas. Es importante porque muchas configuraciones dependen de la planta elegida.

### Reportes
Aquí se consulta información consolidada para análisis y seguimiento.

### Inventarios
Da visibilidad global sobre inventarios generales del sistema.

### Producción
Permite supervisar la producción desde una mirada central.

### Mantenimiento
Ayuda a seguir el estado de equipos y servicios con alcance global.

### Carga de diésel
Centraliza el control del combustible.

### BI e IA
Es una zona orientada a consulta y apoyo analítico. Su valor está en transformar información en decisiones útiles.

### Control agregados
Monitorea el comportamiento de agregados de forma global y ayuda a detectar inconsistencias.

### RBAC
Este módulo administra permisos y accesos. Es fundamental para que cada persona vea solo lo que realmente debe usar.

### Sesión Venta
Desde Admin se puede entrar a Venta para supervisar o resolver temas comerciales con visibilidad más alta.

### Sesión Contaduría
Permite revisar configuraciones y controles financieros sin salir del contexto administrativo global.

### Sesión Comprador
Facilita seguimiento de compras y abastecimiento desde un nivel de supervisión.

### Sesión Laboratorio
Ayuda a revisar calidad y control técnico desde una vista ejecutiva.

### Sesión Gerente
Permite consultar la operación general y su seguimiento.

## Consejos cortos que sí evitan problemas
### Si un número se ve absurdo, frena
No sigas capturando solo porque ya llevas tiempo. Un dato absurdo casi siempre significa un error real.

### Si cambias algo global, revisa varias resistencias
Un unitario, un margen o un costo de operación global puede mover muchas fórmulas. Por eso nunca debes validar con una sola resistencia.

### Si el PDF no coincide, no inventes el total
Cuando un PDF sale mal, hay que revisar la lógica de impresión y el dato origen. Cambiar manualmente el número solo es esconder el problema.

### Si una resistencia falla y las demás no, piensa primero en fórmula o inventario
Eso normalmente indica un problema local, no una falla de toda la política de precios.

## Checklist antes de aprobar cambios
- la planta activa es la correcta
- inventario agregados no tiene duplicados peligrosos
- unidad y precio unitario están bien relacionados
- el costo de operación está sustentado
- el costo de flete está sustentado
- el margen comercial fue validado con varias resistencias
- la observación explica el cambio
- la vigencia quedó clara

## Apéndice matemático formal
Este apartado está escrito con más rigor para personal técnico, revisión matemática y auditoría de negocio.

### 1. Variables de trabajo
Usaremos la notación:
- `MP` = costo de materia prima por m3
- `CO` = costo de operación por m3
- `CFB` = costo de flete base por m3
- `CFE_total` = costo total por excedente de distancia
- `CFE_m3` = costo excedente prorrateado por m3
- `CF` = costo total de flete por m3
- `CC` = costo total del concreto por m3
- `m_piso` = margen piso
- `m_com` = margen comercial
- `m_lista` = margen lista
- `IVA` = tasa de impuesto
- `V` = volumen solicitado en m3

### 2. Materia prima por fórmula
Sea una resistencia compuesta por materiales `i = 1, 2, ..., n`.

```text
MP = Σ (cantidad_normalizada_i × precio_unitario_i)
```

Esto significa que cada material se convierte a la unidad con la que está valuado y luego se multiplica por su precio unitario.

### 3. Normalización de unidades
Para sólidos:

```text
si la fórmula trabaja en kg y el inventario está en kg:
cantidad_normalizada = cantidad

si el inventario está en ton:
cantidad_normalizada = cantidad / 1000

si el inventario está en g:
cantidad_normalizada = cantidad × 1000
```

Para líquidos:

```text
si la fórmula trabaja en ml y el inventario está en ml:
cantidad_normalizada = cantidad_ml

si el inventario está en L:
cantidad_normalizada = cantidad_ml / 1000
```

La regla general es simple: antes de multiplicar, ambas partes deben estar expresadas en la misma unidad.

### 4. Flete
Si existe un excedente de distancia, el costo adicional se calcula así:

```text
km_excedente = max(0, distancia_km - km_incluidos)
viajes = ceil(V / capacidad_camion_m3)
CFE_total = km_excedente × costo_km_excedente × viajes
CFE_m3 = CFE_total / V
CF = CFB + CFE_m3
```

### 5. Costo total por m3

```text
CC = MP + CO + CF
```

### 6. Precios sin IVA

```text
Precio_piso_sin_IVA = CC × (1 + m_piso)
Precio_comercial_sin_IVA = CC × (1 + m_com)
Precio_lista_sin_IVA = CC × (1 + m_lista)
```

### 7. Utilidad por nivel de precio

```text
Utilidad_piso = Precio_piso_sin_IVA - CC
Utilidad_comercial = Precio_comercial_sin_IVA - CC
Utilidad_lista = Precio_lista_sin_IVA - CC
```

### 8. Precio con IVA por m3

```text
Precio_con_IVA_m3 = Precio_sin_IVA_m3 × (1 + IVA)
```

Cuando se trabaja con precio comercial:

```text
Precio_comercial_con_IVA = Precio_comercial_sin_IVA × (1 + IVA)
```

### 9. Total de operación comercial

```text
Total_venta = Precio_con_IVA_m3 × V
```

### 10. Cálculo inverso del margen objetivo
Si se conoce el precio objetivo sin IVA por m3 y se conoce el costo total:

```text
margen_objetivo = (precio_objetivo_sin_IVA / CC) - 1
```

### 11. Cálculo inverso del costo permitido
Si el precio objetivo con IVA ya está fijado:

```text
precio_objetivo_sin_IVA = precio_objetivo_con_IVA / (1 + IVA)
CC_permitido = precio_objetivo_sin_IVA / (1 + m_com)
MP_permitido = CC_permitido - CO - CF
```

Este despeje es muy útil para saber si la meta comercial es compatible con la estructura real de costos.

### 12. Interpretación técnica
Si `MP_permitido` resulta:
- muy bajo, la fórmula real está demasiado costosa
- negativo, la meta comercial es imposible con esa estructura
- muy distinto al `MP` real, el problema debe revisarse en materiales, cantidades o unitarios

### 13. Criterio profesional de validación
Para afirmar que una configuración es sana no basta con que una sola resistencia cuadre. Deben mantenerse coherentes al mismo tiempo:
- inventario bien capturado
- fórmulas consistentes
- costos de operación reales
- flete razonable
- márgenes acordes al negocio
- resultados finales verificables en varias resistencias

## Cierre
Un sistema de precios sano no nace de adivinar ni de ajustar a ciegas. Nace de capturar bien, revisar con calma y entender qué mueve a cada número.

La lógica correcta siempre es esta:
1. inventario bien capturado
2. fórmula coherente
3. configuración global bien sustentada
4. validación final de precios y documentos

Cuando ese orden se respeta, el sistema se vuelve confiable.
