# Twilight Dusk NeoForge 1.21.1

This repository is the initial NeoForge 1.21.1 port workspace for Twilight Dusk, a Twilight Forest expansion by GoldBlock.

## Current target

- Minecraft 1.21.1
- NeoForge 21.1.209
- Java 21
- The Twilight Forest 4.8.x
- Mod ID `twilight_dusk`

## Current status

This branch contains the NeoForge ModDevGradle project bootstrap, mod metadata, the minimal NeoForge entrypoint, and the initial configuration scaffold. Content registration, entities, items, gameplay events, world generation, Lootr integration, client rendering, and Mixin migration are not implemented yet.

The first build check could not be completed in the initial development environment because no Java runtime was available. Run the following commands with JDK 21 installed:

```text
./gradlew tasks
./gradlew build
./gradlew runClient
./gradlew runServer
```

The migration status is tracked in [docs/PORTING-STATUS.md](docs/PORTING-STATUS.md).

## Licensing

The Twilight Dusk source files and project metadata retain the original project's MIT license. The NeoForge MDK template files retain the template license in [TEMPLATE_LICENSE.txt](TEMPLATE_LICENSE.txt). Minecraft, NeoForge, Twilight Forest, and other dependencies remain the property of their respective authors.
