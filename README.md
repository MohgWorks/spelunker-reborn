# Spelunker Reborn (26.4 port)

Adds the Potion of Spelunker: drink it and nearby ores glow through walls. For Minecraft 26.4 on **Fabric** and **NeoForge**.

This is a port by **MohgWorks** of Leximon's [Spelunker](https://modrinth.com/mod/spelunker), which stopped updating at 1.20. The idea, textures and original code are Leximon's, released under MIT (see `LICENSE`). This port is not affiliated with or endorsed by Leximon.

## Features

- **Potion of Spelunker** (45 s, or 1:30 extended): ores near you show a colored outline through blocks. Each ore type has its own color.
- **Amethyst dust**: amethyst clusters sometimes drop it (10%, not with Silk Touch).
- **Brewing**: Night Vision + Amethyst Dust = Spelunker. Redstone extends it; gunpowder and dragon's breath make splash and lingering versions.
- Spelunker potions can show up in abandoned mineshaft chests.
- Config in `config/spelunker.json`: which blocks glow and in what color, range, durations, dust chance, line width, and which chests get potions.

## Requirements

- Minecraft 26.4 or 26.4.1, Java 25
- Fabric: Fabric Loader 0.20.1+ and Fabric API
- NeoForge: 26.4.1.0-beta or newer
- Install on both the server and the client.

## Building

```
./gradlew build
```

## License

MIT, the same as the original mod.
