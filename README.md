# Soul Science

A Fabric 1.20.1 mod (Create addon) that rebuilds dungeon spawners into tunable **Resonant Spawners** for any mob — passive, hostile or modded — through soul science.

- **Soul Siphon** (Trinkets charm slot): kill 20 of one species to complete its soul strand. The **Advanced Soul Siphon** tracks 5 species at once. Bosses can't be sequenced.
- **ARN Phials**: bottle a complete strand into a phial tinted by the creature.
- **Shattered Spawner**: Silk Touch on a diamond pickaxe or better breaks a dungeon spawner into one piece.
- **Anima Restructurator** (Create machine, 64 RPM from below): Shattered Spawner + 4 Echo Shards + Netherite Scrap + 1000 mB liquid experience (or 16 Experience Nuggets without Create Enchantment Industry) gives a Resonant Spawner. Includes a Ponder scene.
- **Resonant Spawner**: use a filled phial on it to set its creature; ignores light rules; redstone stops it; keeps its data when mined.
- **Resonance Configurator**: sliders for delays, spawn count, nearby cap, player range and radius, with copy/paste. Server-clamped by config.
- **Codex of the Hollow Choir**: lore and guide book (needs Patchouli).

Art: 64x by default, with built-in optional packs (Standard 32x, Classic 16x, Low-poly, High low-poly).

Requires Fabric API, Create (Fabric) 6, Trinkets. Optional: Patchouli, Create Enchantment Industry. Config: `config/soulscience.json`.

Build: `./gradlew build` (JDK 21, targets Java 17).

License: code under MIT (`LICENSE`); art assets (textures, models, icons) not licensed for reuse (`LICENSE-ASSETS`).

## About AI use

This mod is free and free to use. It was made with AI assistance, code and art alike.

I support everyone using AI to build their own projects, as long as those projects are non-commercial. Once a project becomes commercial and earns money, one of the first things it should do is pay an artist. For a mod, that means having an artist draw its textures and build its 3D models.
