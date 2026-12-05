# HungerGames

A fork of ImSpoopy's [**HungerGames**](https://github.com/ImSpoopy/Hungergames), updated for **Paper / Leaf 26.3**.

[![Build](../../actions/workflows/build.yml/badge.svg)](../../actions/workflows/build.yml)

## Requirements

- Paper or Leaf (or another Paper fork) **26.3**
- Java **25**
- Not compatible with Spigot or older Minecraft versions

Optional hooks (soft-depend): Vault, PlaceholderAPI, mcMMO, MythicMobs, NBTAPI, Parties, PartyAndFriends, Multiverse-Core.

## Download

- **Releases:** grab `HungerGames-<version>.jar` from the [Releases](../../releases) page.
- **Latest commit:** open the newest run under [Actions](../../actions/workflows/build.yml) and download the `HungerGames-jar` artifact.

Drop the jar into your server's `plugins/` folder and restart.

## Building

```bash
mvn clean package
```

The jar is written to `target/HungerGames-<version>.jar` (JDK 25 required).

## Releasing

```bash
git tag v5.3.0
git push origin v5.3.0
```

The **Release** workflow builds the jar and attaches it to a GitHub release for that tag.

## Docs

See the [**WIKI**](https://github.com/ShaneBeeStudios/HungerGames/wiki) for commands, permissions and setup instructions, or the original
[**SpigotMC**](https://www.spigotmc.org/resources/hungergames.65942/) page for a longer description.

## License

GPL-3.0, see [LICENSE](LICENSE).
