# Natural Regeneration

Un mod para servidores Hytale que regenera pasivamente la salud del jugador después de no recibir daño durante un período de tiempo configurable.

**Requiere Hytale 0.7.7 o superior.**

## Características

- **Regeneración natural** - La salud vuelve poco a poco tras unos segundos sin recibir daño
- **Menú de configuración** - Cambia todo desde el juego con `/nr menu`, sin editar archivos
- **Curación fija o en porcentaje** - Cura una cantidad fija de HP o un porcentaje de la salud máxima
- **Límite de salud** - Solo regenera entre una salud mínima y una máxima, en HP o en porcentaje
- **Bonus al dormir** - Cura más rápido en la cama y, si quieres, empieza al momento sin esperar el retraso tras el daño
- **Permisos** - `/nr` requiere el permiso `naturalregeneration`
- **Verificador de actualizaciones** - Comprueba GitHub y CurseForge al iniciar y cada 12 horas, y avisa a los operadores cuando se conectan

## Cómo funciona

1. Cuando un jugador recibe daño, se reinicia su temporizador de regeneración
2. Tras el retraso (por defecto: 10 segundos), la salud empieza a volver con la cantidad e intervalo configurados
3. La regeneración se detiene en el límite máximo (o con la salud llena) y vuelve a empezar tras el siguiente golpe
4. Por debajo del límite mínimo no se regenera y hay que comer o usar pociones
5. En la cama, la cantidad curada se multiplica y, si está activado, la curación empieza al momento

Solo regeneran los jugadores, y solo el daño real reinicia el temporizador: los golpes cancelados (por ejemplo, por invulnerabilidad) no cuentan.

## Menú de configuración

Se abre con `/nr menu`. Cada opción tiene un tooltip que explica qué hace.

- **Regeneration on** - Interruptor general. Cuando está apagado, el resto del menú se ve atenuado pero se puede seguir editando
- **Regeneration** - Retraso tras el daño, intervalo y cantidad curada (HP o % de la salud máxima)
- **Health cap** - Marca *Minimum* o *Maximum* para activar cada límite y elige el valor y la unidad
- **Sleep** - Multiplicador de curación en la cama y si se cura al momento en la cama
- **General** - Verificador de actualizaciones

Pulsa **Save** para aplicar. Los valores no válidos (cantidad 0, números negativos, mínimo por encima del máximo) se muestran en rojo y no se cambia nada. **Restore defaults** rellena el formulario con los valores por defecto sin guardar, y **Cancel** cierra el menú sin guardar.

## Comandos

| Comando | Descripción |
|---------|-------------|
| `/nr` | Muestra la ayuda y los subcomandos disponibles |
| `/nr menu` | Abre el menú de configuración |
| `/nr status` | Muestra la versión del mod y la configuración actual |
| `/nr toggle` | Activa o desactiva la regeneración |
| `/nr delay <segundos>` | Segundos sin recibir daño antes de empezar a regenerar |
| `/nr interval <segundos>` | Segundos entre cada curación |
| `/nr amount <valor>` | Salud curada cada vez (`2` en HP, `2%` porcentaje de la salud máxima) |
| `/nr healthcap --min=<valor> --max=<valor>` | Límites de salud para regenerar (`80`, `80%` o `none`). Ambos son opcionales |
| `/nr sleepmultiplier <x>` | Multiplicador de curación en la cama (`1` desactiva el bonus) |
| `/nr sleepskipdelay <true/false>` | Cura al momento en la cama, ignorando el retraso tras el daño |

**Alias:** `/naturalregeneration`, `/naturalregen`, `/nr`

**Permiso:** `naturalregeneration` (los operadores lo tienen por defecto). Asígnalo a otros grupos con tu sistema de permisos para que puedan configurar el mod.

### Ejemplos de límite de salud

- `/nr healthcap --max=80%` - Deja de regenerar al 80% de la salud máxima
- `/nr healthcap --min=30%` - No regenera por debajo del 30%, hay que comer
- `/nr healthcap --min=20 --max=90%` - Se pueden mezclar unidades
- `/nr healthcap --min=none --max=none` - Desactiva ambos límites

El argumento que no pongas mantiene su valor actual. Un mínimo por encima del máximo se rechaza cuando ambos usan la misma unidad.

## Configuración

La configuración se guarda en `Server/mods/Toskan4134_NaturalRegeneration/NaturalRegeneration.json`. El menú y los comandos la guardan al momento. Si editas el archivo a mano, hazlo con el servidor apagado.

| Opción | Predeterminado | Descripción |
|--------|----------------|-------------|
| `Enabled` | `true` | Si la regeneración está activa |
| `DelaySeconds` | `10.0` | Segundos tras el daño antes de empezar a regenerar |
| `IntervalSeconds` | `1.0` | Segundos entre cada curación |
| `Amount` | `"1"` | Salud curada cada vez (`"2"` en HP, `"2%"` porcentaje de la salud máxima) |
| `HealthCap.Min` | `""` | Solo regenera por encima de esta salud (`"30"`, `"30%"`, o `""` para regenerar siempre) |
| `HealthCap.Max` | `""` | Deja de regenerar en esta salud (`"80"`, `"80%"`, o `""` hasta la salud llena) |
| `SleepMultiplier` | `2.0` | Multiplicador de curación en la cama (`1.0` desactiva el bonus) |
| `SleepSkipsDelay` | `true` | Cura al momento en la cama, ignorando `DelaySeconds` |
| `CheckForUpdates` | `true` | Si se comprueban actualizaciones del plugin |

Los porcentajes son relativos a la salud máxima actual del jugador, así que escalan con los bonus de armadura. `0`, `none` y `off` desactivan un límite de salud. Un valor no válido en el archivo se avisa en la consola y se sustituye por su valor por defecto, así que el plugin sigue cargando.

### Ejemplo de configuración

```json
{
    "Enabled": true,
    "DelaySeconds": 10.0,
    "IntervalSeconds": 1.0,
    "Amount": "1",
    "HealthCap": {
        "Min": "30%",
        "Max": "80%"
    },
    "SleepMultiplier": 2.0,
    "SleepSkipsDelay": true,
    "CheckForUpdates": true
}
```

### Verificador de actualizaciones

El plugin comprueba nuevas versiones en GitHub y CurseForge:
- Al iniciar el servidor y cada 12 horas mientras está en marcha
- Avisa en la consola cuando hay una nueva versión disponible
- Avisa a los operadores (jugadores con el permiso `*`) cuando se conectan

## Instalación

1. Descarga el último `NaturalRegeneration-x.y.z.jar` desde [CurseForge](https://www.curseforge.com/hytale/mods/naturalregeneration) o [GitHub Releases](https://github.com/Toskan4134/NaturalRegeneration-Hytale/releases)
2. Coloca el JAR en la carpeta `mods` de tu servidor (en un jugador: `%APPDATA%\Hytale\UserData\Mods` y actívalo en los ajustes del mundo)
3. Inicia o reinicia el servidor
4. Configúralo con `/nr menu`

### Actualizar desde versiones anteriores

Tu configuración se migra sola la primera vez que arranca el servidor:
- `AmountHP` (1.1.x) pasa a ser `Amount`
- `HealthCap` como texto (1.1.x y 1.2.0) pasa a ser `HealthCap.Max`
- `MinHealth` (1.2.0) pasa a ser `HealthCap.Min`

El comando `/nr healthcap <valor>` ahora es `/nr healthcap --max=<valor>`.

## Compilación

Requiere Java 25 y Hytale instalado con el launcher oficial (el build compila contra su servidor).

```bash
./gradlew build
```

El JAR compilado se encontrará en `build/libs/`. Los tests se ejecutan como parte del build.

## Licencia

Licencia MIT

## Autor

Toskan4134

## Redes sociales
[Discord](https://discord.toskan.es) - [X / Twitter](https://x.com/toskan4134)
