# Armor Evolution

Vanilla diamond armor earns XP while it protects you and can then be permanently
reinforced at a new workstation, the Armory.

**Status:** version 1.0.0 source. It has not yet been built against real Forge or
run in Minecraft. See BUILD.md ("What has been verified").

## Requirements
- Minecraft 1.12.2 and Minecraft Forge 14.23.5.2860
- Java 8 to build it
- Scaling Health is optional. This mod uses only normal Minecraft damage events.

## Installing
1. Build the JAR (BUILD.md).
2. Copy `armorevolution-1.12.2-1.0.0.jar` into your `mods` folder.
3. For multiplayer, install it on the server and on every client.

## Crafting the Armory
    Iron      Diamond         Iron
    Iron      Crafting Table  Iron
    Obsidian  Obsidian        Obsidian
It needs an iron (or better) pickaxe to mine, and drops its contents when broken.

## How armor XP works
`XP = ceil(durability actually lost on that piece x 4)`. Each piece counts its own.

- Falling, drowning, magic, burning after leaving fire and other armor-bypassing
  damage gives nothing.
- Cactus, standing in fire, lava and magma blocks are ignored by default, to stop
  AFK farming.
- Unbreaking reduces durability loss, so it also slows XP.
- Armor with the `Unbreakable` tag never loses durability, so it never gains XP.
- XP stops at the threshold.

| Upgrade | XP | Durability lost | Hits at 3 damage | Hits at 20 damage |
|---|---:|---:|---:|---:|
| 0 to 1 | 512 | 128 | 128 | 26 |
| 1 to 2 | 1,024 | 256 | 256 | 52 |
| 2 to 3 | 2,048 | 512 | 512 | 103 |
| 3 to 4 | 4,096 | 1,024 | 1,024 | 205 |
| 4 to 5 | 8,192 | 2,048 | 2,048 | 410 |

(Without Unbreaking. These are calculations, not playtest results.)

**Warning:** diamond armor has 363 (helmet), 528 (chest), 495 (legs) and 429
(boots) durability. From tier 3 you must repair during a tier (Mending or an
anvil). A piece that breaks is gone, progress included. Do not repair by putting
two pieces in a crafting grid: vanilla creates a new item and all data is lost.
In an anvil, keep your evolved piece in the left slot.

## Upgrading
1. Put the armor in the top left slot. Once its XP is full the recipe appears.
2. Put at least 4 diamonds in the slot below it (exactly 4 are used).
3. Put the listed materials in the 3x3 grid. Stacks may be split over slots.
4. Press **Reinforce**. Take the armor from the right slot.

The piece gains +1 armor and +0.5 toughness, is fully repaired, keeps its
enchantments, name and other NBT, and its XP resets. Maximum tier is 5.

## Randomized materials
A recipe is rolled once, when a full-XP piece is first seen by an Armory, and is
saved on the armor. Removing it, restarting or moving the Armory does not reroll.
Each tier has a difficulty budget, so recipes differ but cost about the same.
Examples produced by the generator:

| Tier | Example (plus the 4 mandatory diamonds) |
|---|---|
| 1 | 15 emerald, 32 iron ingot, 24 gold ingot |
| 3 | 12 magma cream, 14 obsidian, 8 diamond, 8 emerald block, 88 iron ingot, 15 blaze rod |
| 5 | always includes a Nether Star |

Renamed or otherwise NBT-tagged items are never accepted as materials.

## Armor values
Vanilla caps armor at 30, so the mod lifts that cap (a full tier 5 set is 40).
Vanilla's damage formula still limits reduction to 80%, so points above 20 matter
only against heavy hits, such as Scaling Health mobs. The vanilla HUD bar stops
at 20 points, so use the tooltip to see the full bonus.

## Configuration
`config/armorevolution.cfg` is created on first start; restart after editing.

| Section | Keys |
|---|---|
| experience | xpMultiplier, minimumDamage, ignoredDamageTypes |
| progression | maxTier, xpRequired, armorPerTier, toughnessPerTier, armorWhitelist, raiseArmorCap |
| recipes | randomized, quantityMultiplier, minTypes, maxTypes, minBudget, maxBudget, materialPool |
| client | showTooltips |

A pool line is `id,meta,minTier,maxTier(0=none),minCount,maxCount,costPerItem`.
If you delete the config, defaults return. Recipes already saved on armor stay.
On a server, the server's numbers are sent to clients at login.
