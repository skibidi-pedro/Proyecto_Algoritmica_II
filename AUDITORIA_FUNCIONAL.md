# Auditoría funcional de EVACUA

Rama `docs/readme` de `skibidi-pedro/Proyecto_Algoritmica_II`. Base verificada en GitHub: `7709e4d08913eb1c6a19b26bd6f9b5767c1c9fd1`. Entorno: Windows, Oracle JDK 17.0.12, Swing con pantalla. Las fuentes también compilaron con `javac --release 11`. La ejecución se hizo con Java 17.

## Resultado

Se identificaron y evaluaron 44 funcionalidades agrupadas por operación observable. **36 correctas, 8 corregidas, 0 fallidas y 0 no verificadas** en los casos de la tabla. Una misma causa puede afectar a más de una operación. El número de funcionalidades no representa un porcentaje de cobertura de líneas, ramas o combinaciones posibles.

Se inventariaron 65 archivos Java de producción y 14 suites de la rama original. Las 14 suites pasaron en la base. Cuatro suites nuevas y dos existentes ampliadas cubren los defectos y recorridos que la base dejaba pasar. La última corrida de las 18 suites terminó sin fallos, incluidas ambas suites gráficas. No se agregaron dependencias.

## Lista de comprobación y evidencia

Los nombres de la última columna corresponden a las clases de prueba sin el prefijo `Pruebas`. La agrupación sigue los módulos edificio, estructuras, importación, persistencia, personas, rutas, simulación, reportes y vista. El flujo completo parte de `evacua.Main`, atraviesa la ventana, carga o copia el edificio, ejecuta el motor y comprueba la salida y los archivos de reportes.

| N.º | Funcionalidad | Estado | Prueba |
|---:|---|---|---|
| 1 | Arranque desde Main y edificio inicial de tres pisos | Correcta | FlujoSwing |
| 2 | Alta, cambio de tipo y borrado de casillas | Correcta | FlujoSwing, Interfaz |
| 3 | Añadir y seleccionar pisos y deshacer ediciones | Correcta | FlujoSwing, Pisos, Planos |
| 4 | Edición interna de conexiones y cupos | Correcta | FlujoSwing, Planos |
| 5 | Bloquear, desbloquear, dañar y marcar peligro | Correcta | FlujoSwing, RutasDinamicas, Persistencia |
| 6 | Departamentos por BFS, consulta familiar y contornos | Correcta | Departamentos, Familiares, FlujoSwing, Interfaz |
| 7 | Registrar y retirar personas de la cuadrícula | Correcta | FlujoSwing |
| 8 | Identidad de residentes al copiar el plano o agregar pisos | Corregida | Reinicio |
| 9 | Guardar y cargar TXT con condiciones y enlaces entre pisos | Correcta | Persistencia, FlujoSwing |
| 10 | Guardar y reabrir JSON y XML con identificadores especiales | Corregida | Identificadores, FlujoSwing |
| 11 | Rechazar entradas malformadas sin construir el edificio | Corregida | Planos, Persistencia, Identificadores |
| 12 | Configurar desastre, intensidad, semilla, capacidad y algoritmo | Correcta | Emergencia, MatrizEscenarios, FlujoSwing |
| 13 | Seleccionar origen manual o aleatorio y enfocar el piso | Correcta | Emergencia, FlujoSwing, Interfaz |
| 14 | Simulacro, evento manual y aislamiento del plano editable | Correcta | Emergencia, FlujoSwing |
| 15 | Terremoto por intensidad, duración, confusión y derrumbes | Correcta | Emergencia |
| 16 | Llegada, cupo de acceso y reemplazo de rescatistas | Correcta | Emergencia |
| 17 | Reparación de nodos bloqueados durante el terremoto | Correcta | Emergencia, RutasDinamicas |
| 18 | Propagación de fuego, puertas y extinción natural | Correcta | Incendio |
| 19 | Humo, difusión, ventilación y exposición acumulada | Correcta | Incendio |
| 20 | Alerta individual, por departamento y alarma general | Correcta | Incendio, FugaGas |
| 21 | Bomberos, prioridades, extinción y relevos | Correcta | Incendio |
| 22 | Dispersión de gas, excedentes, puertas, ventilación y balance | Correcta | FugaGas |
| 23 | Perfiles de los cuatro gases y deterioro de salud por banda | Correcta | FugaGas |
| 24 | HAZMAT, ingreso según gas e intensidad, reparación y reemplazos | Correcta | FugaGas |
| 25 | Dijkstra y A* con pesos, escaleras, bloqueos y salidas alternativas | Correcta | Planos, Pisos, RutasDinamicas |
| 26 | Recálculo dinámico y espera ante rutas inexistentes | Correcta | RutasDinamicas, Pisos, Carga |
| 27 | Capacidad simultánea en nodos y conexiones y congestión | Correcta | Congestion, RutasDinamicas, Carga |
| 28 | Estrés ambiental, umbral de velocidad y retiro del personal | Correcta | Estres, Carga, Emergencia |
| 29 | Acompañamiento familiar, prioridad profesional y separación por estrés | Correcta | Familiares |
| 30 | Rescate y transporte de menores y residentes incapacitados | Correcta | Carga, Pisos, Incendio, FugaGas |
| 31 | Heridas, incapacitación y muerte por exposición o derrumbe | Correcta | Emergencia, Incendio, FugaGas |
| 32 | Cierre exitoso, fallecidos, atasco e invocaciones posteriores | Corregida | MatrizEscenarios, Incendio, FugaGas |
| 33 | Límite clásico de ticks y refugio sin salida | Correcta | Emergencia, Carga, barrido de edificio.txt |
| 34 | Reinicio del motor entre escenarios, limpieza de población y contadores | Corregida | Reinicio, FlujoSwing |
| 35 | Reproducción con la misma semilla y el mismo algoritmo | Correcta | MatrizEscenarios, Reinicio |
| 36 | Animación, velocidad, pausa y etiqueta del algoritmo activo | Corregida | FlujoSwing, Interfaz |
| 37 | Modo inmediato, vuelta a edición y escenarios consecutivos | Correcta | FlujoSwing |
| 38 | Mapa de calor vivo e histórico y pintura del incendio y gas | Correcta | Interfaz; MatrizEscenarios cubre el cierre |
| 39 | Leyendas y consulta de casillas por piso | Corregida | FlujoSwing, Interfaz |
| 40 | Cola de salidas, residentes evacuados y final del servicio | Correcta | Pisos, Carga, MatrizEscenarios |
| 41 | Reporte general, estadísticas y bitácoras individuales | Correcta | Persistencia, FlujoSwing, MatrizEscenarios |
| 42 | Exportar un reporte o todos y disparar el cierre una sola vez | Corregida | FlujoSwing, Persistencia, MatrizEscenarios |
| 43 | Comparar escenarios y comparar algoritmos desde la ventana | Correcta | FlujoSwing, Planos |
| 44 | Estructuras propias de listas, pila, cola FIFO y cola de prioridad | Correcta | Estructuras |

## Fallos reproducidos y correcciones

| Gravedad | Reproducción en la base | Causa y corrección comprobada |
|---|---|---|
| Alta | Reiniciar el mismo motor después de evacuar dejaba al residente en la salida con sus pasos anteriores. | El reinicio conservaba el mapa y la población ya modificados. El motor conserva la configuración original, restaura el edificio y elimina los refuerzos y estadísticas de la ejecución anterior. Se probaron ocho ejecuciones consecutivas del mismo motor y se compararon los reportes por pareja. |
| Media | Tras eliminar P1, al agregar un piso una copia convertía a P2 en P1. Cambiaba la identidad usada en el historial y los reportes (RN-11). | La copia creaba personas con el generador de identificadores. Ahora copia el identificador y conserva el siguiente disponible. La copia de escenario también conserva la especialidad del personal de rescate. |
| Media | Incendio bajo, semilla 7, Dijkstra. Tras el cierre en el tick 25, otra llamada avanzó a 26 y disparó el cierre por segunda vez. | El motor consultaba únicamente la marca de éxito. Ahora reconoce también el resultado terminal con fallecidos o sin progreso. La matriz comprueba un solo callback, un tick final inmutable y la cola de evacuados. |
| Media | Pausar una ejecución A* y configurar Dijkstra para la siguiente mostraba Dijkstra como algoritmo actual. | El indicador leía la configuración editable. Ahora usa los parámetros del motor activo y refleja ejecución, pausa y cierre. El mapa de calor y las rutas consultan el mismo criterio de finalización. |
| Baja | En el margen inferior de un piso, la ayuda emergente mostraba la primera fila del piso siguiente. | La vista validaba la fila en coordenadas globales. La edición y la ayuda ahora comprueban primero los límites del piso visible. Se reprodujo en el segundo piso de un edificio de tres. |
| Media | Guardar y reabrir JSON cambiaba el retorno de carro de un identificador. Además, el lector aceptaba escapes desconocidos, controles literales y números como `+1`, `01` y `1.`. | El lector descartaba la barra del escape desconocido y admitía la sintaxis numérica de Java. Se corrigieron los escapes de cadenas, la escritura de controles y la validación de números. Se verificaron la identidad del nodo y su enlace tras guardar y volver a cargar (RN-10). |
| Media | El mismo identificador con tabulador y salto de línea cambiaba al reabrir XML. | El escritor dejaba espacio en blanco literal en atributos, que el lector XML normalizaba. Ahora escribe referencias numéricas para tabulador, retorno de carro y salto de línea. La prueba de ida y vuelta pasó con caracteres especiales y conexión asociada. |

## Experimentos

- **Matriz reproducible.** Plano pequeño con dos residentes y dos vías de circulación. Se combinaron simulacro, tres intensidades de terremoto, tres de incendio y cuatro gases en tres intensidades, con semillas 1, 7 y 42 y ambos algoritmos. Resultaron 114 configuraciones, cada una ejecutada dos veces. Las 228 ejecuciones coincidieron por pareja en reporte general y reportes individuales. Se validaron clasificación de residentes, cola de salidas, estados finales y callback único. El límite de 3000 ticks pertenece al ensayo.
- **Regresión de reglas específicas.** Las suites de dominio ejercitan los efectos por bandas de gas, el balance de masa, las puertas, el humo, las alarmas, los relevos, la carga, los refugios, la reparación durante el terremoto y las rutas imposibles. También se compararon los costes de A* y Dijkstra (RN-16) y se probaron la capacidad de nodos y el cruce simultáneo de enlaces.
- **Flujo de escritorio.** Se ejecutó la entrada real de la aplicación, se pulsaron controles de Swing, se atendieron diálogos y selectores de archivos y se enviaron eventos de ratón al plano. Se probó el editor interno de conexiones directamente sin incorporarlo al menú. Se comprobó el pintado rojo del foco en el piso seleccionado y se consultaron los indicadores de gas, leyendas y mapa de calor.
- **Plano distribuido.** Segunda ejecución del barrido con el código final, `recursos/planos/edificio.txt`, semilla 42, A*, ocho residentes, un rescatista inicial y CO para la fuga. Las filas muestran residentes evacuados y tick de cierre. El límite del barrido era 3500 ticks y ninguna ejecución lo alcanzó.

| Escenario | Baja | Media | Alta |
|---|---|---|---|
| Simulacro (intensidad sin efecto) | 8/8 en 31 | 8/8 en 31 | 8/8 en 31 |
| Terremoto | 8/8 en 31 | 5/8 en 1000 | 5/8 en 1000 |
| Incendio | 3/8 en 237 | 4/8 en 191 | 1/8 en 130 |
| Fuga de CO | 8/8 en 499 | 8/8 en 374 | 8/8 en 311 |

Los tres incendios cerraron con fuego extinguido y fallecidos. Las tres fugas cerraron con fuente reparada y supervivientes evacuados. Los terremotos medio y alto llegaron al límite clásico de la simulación.

## Archivos modificados

**Corrige el reinicio de escenarios, las identidades y el cierre único del motor**

- `src/evacua/edificio/Edificio.java`
- `src/evacua/personas/Persona.java`
- `src/evacua/simulacion/MotorSimulacion.java`
- `test/evacua/PruebasReinicio.java`
- `test/evacua/simulacion/PruebasMatrizEscenarios.java`
- `test/evacua/PruebasEmergencia.java`

**Conserva identificadores al exportar planos y valida la sintaxis JSON**

- `src/evacua/importacion/JsonMini.java`
- `src/evacua/persistencia/EscritorPlano.java`
- `test/evacua/PruebasIdentificadores.java`

**Sincroniza los indicadores de Swing y restringe la consulta al piso visible**

- `src/evacua/vista/VentanaPrincipal.java`
- `src/evacua/vista/PanelEdificio.java`
- `test/evacua/vista/PruebasInterfaz.java`
- `test/evacua/vista/PruebasFlujoSwing.java`

Se añadió este informe como `AUDITORIA_FUNCIONAL.md`. El barrido temporal, los archivos generados por los selectores, los reportes de prueba y los compilados quedaron fuera de los commits.

## Repetir la validación

Desde la raíz del repositorio, en PowerShell con un JDK en PATH y una sesión gráfica disponible:

```powershell
$fuentes = (Get-ChildItem src,test -Recurse -Filter *.java).FullName
javac -encoding UTF-8 -d out $fuentes
if ($LASTEXITCODE -ne 0) { throw 'Error de compilación' }
$raiz = (Resolve-Path test).Path
foreach ($prueba in Get-ChildItem test -Recurse -Filter 'Pruebas*.java') {
    $clase = $prueba.FullName.Substring($raiz.Length + 1).Replace('\', '.') -replace '\.java$', ''
    java -ea -cp out $clase
    if ($LASTEXITCODE -ne 0) { throw "Falló $clase" }
}
```

## Alcance y limitaciones

Los resultados corresponden a Windows y Java 17. La compatibilidad de compilación con Java 11 se comprobó por separado. Quedaron fuera de la ejecución otros sistemas operativos, la interacción física con ratón y teclado, las sesiones sin permisos de escritura y una revisión visual píxel a píxel de toda la ventana. Las pruebas gráficas comprobaron componentes, diálogos, archivos, clics y algunos colores concretos. Los escenarios aleatorios quedan acotados a los planos y semillas ejecutados.

Se conservaron las reglas que las pruebas de esta rama fijan expresamente. En particular, la detección ambiental por concentración empieza **por encima de 10 %** en las pruebas de exposición, sujeta al perfil del gas, y la ocupación de un equipo con un portador y un niño en la prueba de carga es **0,5 plazas**. Son dos diferencias respecto de las descripciones previas de umbral «≥10 %» y capacidad conjunta de una plaza. El informe deja ambas visibles para decidir la regla de negocio en una revisión posterior.
