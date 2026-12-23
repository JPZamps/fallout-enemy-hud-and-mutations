# Fallout Enemy HUD and Mutations

A Fallout flavoured combat layer for Minecraft. Enemies get a target readout, a stealth
indicator, mid fight mutations and higher ranked variants that can outclass you.

Everything is built from vanilla parts. No new items, no new models, no new textures, no
dependencies.

[Download on CurseForge](https://www.curseforge.com/minecraft/mc-mods/fallout-enemy-hud-and-mutations)

## What it adds

- **Target readout.** Look at a mob within 25 blocks and its name and health appear at the
  top of the screen, in a fixed width bar that shows what was lost rather than shrinking. It
  stops at walls and steps aside for boss bars.
- **Stealth indicator.** While crouching, HIDDEN, CAUTION or DANGER with brackets that close
  in as the nearest threat approaches. It can sit above or below the crosshair, at the top of
  the screen or above the hotbar.
- **Legendary mobs.** Eight prefixes that change stats and emit a signature particle. Below
  half health they get one chance to mutate: full heal, a power spike and a new name.
- **Elite ranks.** A separate axis, from Tough up to General, wearing real armour.
- **Legendary gear.** Weapon and armour effects that keep working after you loot them.
- **Loot.** Over enchanted drops past the vanilla ceiling, added through the mob's own loot
  table so other mods' loot hooks still apply.

## Branches

| Branch | Minecraft | Loader | Java | Latest release |
|--------|-----------|--------|------|----------------|
| `mc-1.20.1` | 1.20.1 | Forge 47.4.13 | 17 | 1.1.0 |
| `mc-1.21.1` | 1.21.1 | NeoForge 21.1.250 | 21 | 1.1.0 |
| `mc-1.21.1-forge` | 1.21.1 | Forge 52.1.22 | 21 | not released yet |
| `mc-26.1` | 26.1.2 | NeoForge 26.1.2.130 | 25 | not released yet |
| `mc-26.1-forge` | 26.1.2 | Forge 64.1.8 | 25 | not released yet |
| `mc-26.2` | 26.2 | NeoForge 26.2.0.83 | 25 | 1.1.0 |
| `mc-26.2-forge` | 26.2 | Forge 65.1.10 | 25 | not released yet |
| `mc-26.3` | 26.3 | NeoForge 26.3.0.119 | 25 | not released yet |

`main` mirrors the released `mc-1.20.1` branch.

## Building

Requires the JDK listed above for the branch you are on. `org.gradle.java.home` in
`gradle.properties` points at a local install, so change it to match yours.

```
./gradlew build
```

The jar lands in `build/libs/`. To run a development client or server:

```
./gradlew runClient
./gradlew runServer
```

## Configuration

Two files are generated on first launch:

- `config/falloutenemyhud-common.toml` for the rules. On a server this is the copy that
  counts.
- `config/falloutenemyhud-client.toml` for the HUD, so every player controls their own
  display.

Every system has its own switch, and colours accept either hex values or Minecraft dye names.

- `detectionPosition` in the client file moves the stealth indicator: `ABOVE_CROSSHAIR`,
  `BELOW_CROSSHAIR`, `TOP_OF_SCREEN` or `ABOVE_HOTBAR`.
- `legendariesPersist` in the common file decides whether legendaries stay in the world when
  players move away. Elites always despawn like ordinary mobs.

## Testing commands

Permission level 2 required.

```
/mutate legendary <targets> [prefix]
/mutate elite <targets> [rank]
/mutate <targets>
/mutate clear <targets>
```

## Uninstalling

Stat changes are written into mobs as permanent attribute modifiers. Run `/mutate clear @e`
in loaded chunks before removing the mod, or any legendary or elite already in your world
stays renamed and buffed with nothing left to clean it up.

## License

MIT. See [LICENSE](LICENSE).
