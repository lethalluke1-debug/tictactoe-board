# Price Pads (Minecraft Java 26.2, Fabric)

**Download:** [price-pads-1.0.0.jar](https://github.com/lethalluke1-debug/tictactoe-board/raw/main/price-pads/price-pads-1.0.0.jar)

A lime green pad with an item drawn flat on top and a price from **$1 to $500** in the middle, in the Minecraft font with a black outline.

## Command (needs op / cheats)

```
/pricepad <players> <price> [item]
```

- `/pricepad @a 500` gives everyone a **$500** pad with an elytra on it
- `/pricepad @a 250 minecraft:diamond_sword` gives everyone a **$250** pad with a diamond sword
- `/pricepad @p 1 minecraft:totem_of_undying` gives the nearest player a **$1** pad

Place the pad and the item and price appear on top, facing you.

- Right-click a pad with an empty hand to see its price.
- In Creative, right-click a pad with any item to change the item on it.
- Breaking a pad in Survival gives back the same pad (same price and item).

Needs Fabric Loader and Fabric API.
