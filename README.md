<div align="center">

<img src="src/main/resources/logo.png" width="180" alt="Amble logo">

# Amble

**One boot enchantment that turns movement into something you earn.**

![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-62B47A)
![NeoForge](https://img.shields.io/badge/NeoForge-21.1%2B-E68C37)
![License](https://img.shields.io/badge/License-MIT-blue)
[![Modrinth](https://img.shields.io/badge/Modrinth-Amble-1BD96A?logo=modrinth&logoColor=white)](https://modrinth.com/mod/amble)

</div>

Find it in Trial Chamber vaults, combine it on the anvil, and move through the world lighter with every level.

## How to get it

| Source | Reward | Default chance |
|---|---|---|
| Trial Vault | Amble I book | 10% |
| Ominous Vault | Amble II book | 15% |
| Anvil | Amble III from two Amble II | - |

The book is added on top of the vanilla vault reward.

## Levels

| Level | What it does |
|---|---|
| **I** | One double jump in mid-air, for a little boot durability and hunger |
| **II** | No slowdown on soul sand, honey and slime, no magma damage, safe landing on hay and slime, air jumps reset fall distance |
| **III** | Two air jumps, stronger jumps, +3 blocks of safe fall, step up full blocks, silent steps, powder snow walking, no crop trampling |

Incompatible with Frost Walker.

## Installation

Install [NeoForge](https://neoforged.net/) for Minecraft 1.21.1 and put the jar from [Modrinth](https://modrinth.com/mod/amble) into `mods`. The mod is required on both client and server.

## Configuration

Vault chances, jump costs, jump strength and each passive can be changed per world:

- **Singleplayer:** Mods > Amble > Config, with the world open
- **Server:** `serverconfig/amble-server.toml` in the world folder

## Building

Requires JDK 21.

```sh
./gradlew build
```

The jar appears in `build/libs`.

## License

[MIT](LICENSE)
