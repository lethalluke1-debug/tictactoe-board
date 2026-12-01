# Gaming Room (Fabric, Minecraft Java 26.2)

Adds a full gaming setup and a kit that builds a whole furnished gaming room.

![Furniture](preview_front.png)

The monitor says **SUBSCRIBE TO LETHALLUKEYT**:

![Monitor screen](preview_screen.png)

**[Download gaming-room-1.0.0.jar](https://github.com/lethalluke1-debug/tictactoe-board/raw/main/gaming-room/gaming-room-1.0.0.jar)**

## Blocks
| Block | Notes |
|---|---|
| Ultrawide Monitor | 2 blocks wide, glowing screen with desktop icons and a taskbar |
| Gaming PC | black tower with a glowing red mesh front |
| Gaming Laptop | open laptop with red keys and a glowing screen |
| Keyboard | flat black keyboard |
| Microphone | red and black desk mic on a stand |
| Ring Light | 2-block-tall stand with a bright ring light (light level 15) |
| Gaming Chair | black and red. **Right-click to sit**, sneak to stand up |

Everything faces you when you place it.

## Gaming Room Kit
Right-click the ground with the **Gaming Room Kit** to build a room in front of you
(9 wide, 8 deep, 6 tall). It has white walls, a dark green floor, a big window behind the desk,
side windows, a door facing you, ceiling lights, and the whole setup:
desk, monitor, keyboard, mic, laptop, PC, two ring lights and the chair.
It only builds where the space is empty, so it never breaks your stuff.

## Getting them
- Creative: the **Functional Blocks** tab.
- Commands: `/give @s gamingroom:gaming_room_kit` (also `monitor`, `keyboard`, `microphone`, `laptop`, `pc_tower`, `ring_light`, `gaming_chair`).
- Crafting:
  - Monitor: black concrete ×5, glass pane, iron ingot
  - Keyboard: 2 black carpet + stone button + redstone
  - Microphone: red wool + iron ingot + black carpet
  - Laptop: monitor + keyboard
  - Gaming PC: 8 black concrete around a block of redstone
  - Ring Light: glowstone + iron ingot + black dye
  - Gaming Chair: black wool ×3, red wool, 2 iron ingots
  - Gaming Room Kit: one of each device + chair + oak planks + white concrete

## Install
Put `gaming-room-1.0.0.jar` and **Fabric API** (26.2) in your `mods` folder.

## Build from source
Requires JDK 25: `./gradlew build`. Textures and models come from `python3 tools/make_assets.py`.
