# Natural Regeneration

Un mod para servidores Hytale que regenera pasivamente la salud del jugador después de no recibir daño durante un período de tiempo configurable.

## Características

- Regeneración automática de la salud tras un período de retraso.
- Totalmente configurable desde un menú en el juego (`/nr menu`) o con comandos.
- Configuración persistente guardada en JSON.
- Optimizado para el rendimiento del servidor.
- **Límite de Salud** - Limita la regeneración a un valor máximo de HP (absoluto o porcentaje)
- **Salud Mínima** - Solo regenera por encima de un valor de HP (absoluto o porcentaje), así con poca vida sigues teniendo que comer
- **Bonus al Dormir** - Regenera más rápido mientras duermes en una cama
- **Permisos** - `/nr` requiere el permiso `naturalregeneration`
- **Verificador de Actualizaciones** - Comprueba automáticamente GitHub y CurseForge en busca de nuevas versiones al iniciar y cada 12 horas, notifica a los operadores cuando se conectan

## Cómo funciona

1. Cuando un jugador recibe daño, se reinicia su temporizador de regeneración.
2. Tras el retraso configurado (por defecto: 10 segundos), comienza la regeneración de salud.
3. La salud se regenera a la velocidad configurada hasta que el jugador alcanza la salud máxima o vuelve a recibir daño.

## Comandos

| Comando | Descripción |
|---------|-------------|
| `/nr` | Muestra la ayuda y los subcomandos disponibles |
| `/nr menu` | Abre el menú de configuración |
| `/nr status` | Muestra la versión del mod y la configuración actual |
| `/nr toggle` | Activa o desactiva la regeneración |
| `/nr delay <segundos>` | Establece el retraso antes de que comience la regeneración |
| `/nr amount <valor>` | Establece la salud regenerada por tick (`2` en HP, `2%` porcentaje de la salud máxima) |
| `/nr interval <segundos>` | Establece el tiempo entre ticks de regeneración |
| `/nr healthcap --min=<valor> --max=<valor>` | Establece los límites de salud para regenerar (`80`, `80%` o `none`). Ambos son opcionales |
| `/nr sleepmultiplier <x>` | Multiplicador de regeneración al dormir (`1` desactiva el bonus) |
| `/nr sleepskipdelay <true/false>` | Regenera en la cama sin esperar el retraso tras recibir daño |

**Alias:** `/naturalregeneration`, `/naturalregen`, `/nr`

**Permiso:** `naturalregeneration` (los operadores lo tienen por defecto). Asígnalo a otros grupos con tu sistema de permisos para que puedan configurar el mod.

## Configuración

La configuración se guarda automáticamente en `Server/mods/Toskan4134_NaturalRegeneration/NaturalRegeneration.json`.

| Opción | Predeterminado | Descripción |
|--------|---------|-------------|
| `Enabled` | `true` | Si la regeneración está activa |
| `DelaySeconds` | `10.0` | Segundos tras el daño antes de que comience la regeneración |
| `Amount` | `"1"` | Salud restaurada por cada tick de regeneración (`"2"` en HP, `"2%"` porcentaje de la salud máxima) |
| `IntervalSeconds` | `1.0` | Segundos entre ticks de regeneración |
| `HealthCap` | `""` | HP máximo a regenerar (`"80"` absoluto, `"80%"` porcentaje, `""` sin límite) |
| `MinHealth` | `""` | Salud necesaria para regenerar (`"30"` absoluto, `"30%"` porcentaje, `""` siempre regenera) |
| `SleepMultiplier` | `2.0` | Multiplicador de regeneración al dormir (`1.0` desactiva el bonus) |
| `SleepSkipsDelay` | `true` | Regenera en la cama al momento, ignorando `DelaySeconds` |
| `CheckForUpdates` | `true` | Si se comprueba actualizaciones del plugin |

### Ejemplo de configuración

```json
{
    "Enabled": true,
    "DelaySeconds": 10.0,
    "Amount": "1",
    "IntervalSeconds": 1.0,
    "HealthCap": "80%",
    "MinHealth": "30%",
    "SleepMultiplier": 2.0,
    "SleepSkipsDelay": true,
    "CheckForUpdates": true
}
```

### Ejemplos de Límite de Salud

- `"80"` - No curará por encima de 80 HP (valor absoluto)
- `"80%"` - No curará por encima del 80% del HP máximo (porcentaje)
- `""` - Sin límite, cura hasta la salud máxima (predeterminado)

Los porcentajes (en `Amount`, `HealthCap` y `MinHealth`) son relativos a la salud máxima actual del jugador, así que escalan con los bonus de armadura.

### Ejemplos del Comando de Rango de Salud

- `/nr healthcap --max=80%` - Cambia solo el límite
- `/nr healthcap --min=30%` - Cambia solo el mínimo
- `/nr healthcap --min=30% --max=80%` - Cambia ambos a la vez
- `/nr healthcap --min=none --max=none` - Desactiva ambos

### Ejemplos de Salud Mínima

- `"30%"` - Por debajo del 30% del HP máximo no regeneras, tienes que comer
- `"20"` - Por debajo de 20 HP no regeneras
- `""` - Siempre regenera (predeterminado)

### Verificador de Actualizaciones

El plugin comprueba automáticamente actualizaciones desde GitHub y CurseForge:
- Comprueba al iniciar el servidor
- Comprueba cada 12 horas mientras el servidor está en ejecución
- Registra en la consola cuando hay una nueva versión disponible
- Notifica a los operadores (jugadores con permiso `*`) cuando se conectan

## Instalación

1. Compila el archivo JAR del complemento.
2. Coloca el JAR en la carpeta `mods` de tu servidor.
3. Inicia o reinicia el servidor.
4. Configura mediante comandos del juego o edita el archivo de configuración.

## Compilación

```bash
./gradlew build
```

El JAR compilado se encontrará en `build/libs/`.

## Licencia

Licencia MIT

## Autor

Toskan4134