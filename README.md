# Bloque Antiruido (Anti-Noise Block)

**Bloque Antiruido** es un mod de utilidad desarrollado para **Minecraft 1.21.1** bajo el modloader **NeoForge**. 

Permite a los jugadores silenciar sonidos específicos (ya sean molestos o repetitivos) dentro de un radio de bloques totalmente personalizable.

---

## 🌟 Características Principales

*   **Silenciador Personalizable**: Configura un radio global de acción (de `1` a `64` bloques) para desactivar la reproducción de audio.
*   **Historial de Sonidos Recientes**: Muestra en tiempo real una lista de los sonidos que acabas de escuchar a tu alrededor (compatible con sonidos de Minecraft vainilla y de cualquier otro mod instalado). Haz clic sobre cualquiera de ellos para añadirlo a la lista de silenciados.
*   **Buscador Global con Filtros**: Incluye una base de datos que lista todos los sonidos registrados en el juego. Permite buscar por texto libre y filtrar por **Mod** (Namespace) o **Categoría** (por prefijo como `block`, `entity`, `ambient`, etc.).
*   **Interfaz Clásica (Minecraft Style)**: Diseñado respetando la estética clásica de Minecraft, con paneles oscuros hundidos e interfaces con bordes 3D retro elevados.
*   **Soporte Multijugador (Servidor)**: Totalmente funcional y seguro en servidores multijugador. La configuración se sincroniza automáticamente del cliente al servidor y se guarda de forma persistente en los datos del bloque (NBT).

---

## 🛠️ Receta de Crafteo

El bloque se fabrica fácilmente utilizando recursos vainilla:

*   **Ingredientes**:
    *   `8` de **Lana Blanca** (`minecraft:white_wool`)
    *   `1` de **Bloque Musical / Noteblock** (`minecraft:note_block`)

*   **Patrón de la cuadrícula**:
    ```text
    [ Lana Blanca ] [ Lana Blanca ] [ Lana Blanca ]
    [ Lana Blanca ] [ Bloque Mus. ] [ Lana Blanca ]
    [ Lana Blanca ] [ Lana Blanca ] [ Lana Blanca ]
    ```

---

## 💻 Desarrollo y Compilación

### Requisitos:
*   Java 21 JDK (Recomendado)

### Compilación desde código fuente:
Para generar el archivo `.jar` del mod listo para jugar, abre tu terminal en el directorio raíz del proyecto y ejecuta:

```powershell
# En Windows (Powershell)
.\gradlew build

# En Linux/macOS
./gradlew build
```

El archivo compilado se generará dentro de la ruta:
`build/libs/antiruido-1.0.0.jar`

---

## 👥 Créditos

*   **Autor**: [p0u](https://github.com/zarpil)
*   **Repositorio oficial**: [zarpil/antiruido](https://github.com/zarpil/antiruido)
