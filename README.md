# Axolocator

A client-side Fabric mod for Minecraft 26.4.1 (Java 25) that locates axolotls in currently loaded client-visible areas.

## Current foundation
- Axolotl-only entity scan (unrelated mobs are excluded).
- Variant-aware colour detection and per-axolotl outline colours.
- Through-wall entity bounding-box highlights.
- Search panel with live results, coordinates and distance.
- Configurable open key through Minecraft Controls.

## Important limitation
The mod only sees entities currently loaded and visible to the client. It cannot reveal axolotls in unexplored or unloaded chunks, nor access server-hidden entity data.

## Build
Open `versions/26.4.1` with Java 25 and run `gradle build`. GitHub Actions builds and uploads the JAR automatically.
