# Treasure Thrones (Fabric, Minecraft Java 26.2)

Rags to riches: three scenes that build themselves, a run-down **Poor Shack**, a rich **Emerald Vault** and the **Golden Penthouse** party with dancers, plus thrones and chairs you can sit on and piles of treasure.

![Blocks](preview_front.png)

**[Download treasure-thrones-1.0.0.jar](https://github.com/lethalluke1-debug/tictactoe-board/raw/main/treasure-thrones/treasure-thrones-1.0.0.jar)**

## Two scenes: poor and rich
Right-click the ground with a scene item and it builds in front of you, with the door facing you.
It only builds where the space is empty.

![Scenes (rough cutaway)](preview_scenes.png)

| | Poor Shack | Emerald Vault |
|---|---|---|
| Size | 9 x 8, 6 tall | 11 x 10, 7 tall |
| Walls | patchy cobblestone and old planks, full of holes, cobwebs | deepslate tiles, emerald pillars, gold trim |
| Floor | dirt, gravel and coarse dirt | polished deepslate with a green carpet |
| Roof | sagging slabs with holes | dark oak ceiling with green froglights |
| Seat | Rickety Chair (short leg, broken back) | Emerald Throne on a two-step dais |
| Stuff | a few copper coins, an empty tin can, an empty cauldron, a hay bale bed | piles of emeralds and gold, gold bars, crowns, treasure urns |
| Light | two candles | froglights and lanterns |
| Door | just a gap in the wall | a dark oak door |

## Golden Penthouse (richest)
13 x 13, 8 tall. A gold and marble penthouse with a party going on:

![Golden Penthouse (rough sketch)](preview_penthouse.png)

- **Red carpet** from the door with gold **VIP ropes** on both sides
- **Golden Throne** on a gold platform, with stacks of cash, a crown, gold bars and treasure around it
- **Champagne towers**, **overflowing treasure chests**, **golden trophies**, cash and piles of gold, emeralds and diamonds along the walls
- **Gold crystal chandeliers** and floor-to-ceiling windows
- At the back: a light-up **disco floor**, a **DJ booth** with **speaker stacks**, and **5 dancing people**
  in gold, diamond and netherite outfits

### The dancers and the DJ
- The dancers are Minecraft **mannequins**. While the DJ booth is playing, every dancer within 12 blocks
  dances: some spin, some sway and some turn on the beat, and they all bob down and wave their arms in time.
- The DJ booth plays a beat made from note block sounds (kick, snare, hi-hat, bass line and bells).
- **Right-click the DJ booth** to turn the music and dancing on or off.
- Dancers can't be hurt in survival. To remove them: `/kill @e[tag=treasurethrones_dancer]`
- You can make your own dancer: summon a mannequin and give it the tag, e.g.
  `/summon minecraft:mannequin ~ ~ ~ {Tags:["treasurethrones_dancer"],hide_description:1b}`

![New blocks](preview_penthouse_blocks.png)

## Blocks
- **Emerald Throne** – 2 blocks tall. **Right-click to sit**, sneak to stand up.
- **Rickety Chair** – the poor version. You can sit on it too.
- **A Few Copper Coins** and an **Empty Tin Can**
- **Frost Throne** – extra block (not in a scene)
- Penthouse blocks: **Golden Throne** (sittable), **Stack of Cash**, **Champagne Tower**, **Gold Chandelier** (light 15),
  **Disco Floor** (animated, glowing), **DJ Booth**, **Speaker**, **VIP Rope**, **Overflowing Treasure Chest**, **Golden Trophy**
- **Pile of Gold / Emeralds / Diamonds**
- **Stack of Gold Bars**
- **Treasure Urn** – teal and gold, full of coins
- **Royal Crown** – on a purple cushion, with a glowing gem

Everything faces you when you place it.

## Getting them
- Creative: the **Functional Blocks** tab.
- Commands: `/give @s treasurethrones:poor_shack_kit`, `/give @s treasurethrones:emerald_vault_kit`, `/give @s treasurethrones:golden_penthouse_kit`
- Crafting:
  - Emerald Throne: emerald on top, green wool between polished deepslate, polished deepslate row
  - Frost Throne: diamond on top, blue wool between packed ice, packed ice row
  - Piles: 3 gold ingots / 3 emeralds / 3 diamonds
  - Gold Bars: 6 gold ingots
  - Treasure Urn: decorated pot + gold ingot + cyan dye
  - Royal Crown: gold, emerald, gold / 3 gold / purple wool
  - Rickety Chair: stick / 3 wooden slabs / stick, stick
  - Copper Coins: 2 copper ingots. Tin Can: 3 iron nuggets
  - Poor Shack: rickety chair + copper coins + tin can + cobblestone + hay bale + cobweb
  - Golden Throne: redstone / gold block, red wool, gold block / 3 gold blocks
  - Stack of Cash: 3 paper + green dye + emerald. Champagne Tower: 3 glass bottles + honey bottle
  - Gold Chandelier: chain / gold, candle, gold / diamond. Disco Floor (x4): glass + glowstone dust + magenta + light blue dye
  - DJ Booth: note block, jukebox, note block / black concrete, redstone, black concrete. Speaker: black concrete + note blocks
  - VIP Rope (x2): gold, red wool, gold / gold, gold. Overflowing Chest: chest + pile of gold + emerald + diamond
  - Golden Trophy: gold, gold / gold / 3 blackstone
  - Golden Penthouse: golden throne + DJ booth + disco floor + champagne + cash + chandelier + overflowing chest + trophy + gold block
  - Emerald Vault: emerald throne + emerald pile + gold pile + gold bars + crown + urn + deepslate tiles

## Install
Put `treasure-thrones-1.0.0.jar` and **Fabric API** (26.2) in your `mods` folder.
