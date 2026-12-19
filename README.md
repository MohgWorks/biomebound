# Biomebound: Creepers

Twelve original biome creepers for Minecraft, by MohgWorks. Fabric (needs Fabric API) and NeoForge.

This is the **1.21.1** branch. The 26.4 version is on `main`; 1.21.1 has no Dappled Forest, Sulfur Caves, Ice Caves or Pale Garden, so those creepers live in the closest 1.21.1 biomes (see the table).

| Creeper | Where | Trick |
|---|---|---|
| Dappled | Flower Forest, Birch Forests, Meadow | smaller blast that blinds you for 3 s and scatters leaves |
| Sulfur | Dripstone Caves | weaker blast that leaves a sulfur cloud (Nausea + Poison) |
| Glacial | Frozen/Jagged Peaks, Ice Spikes, Snowy Slopes | freezes you and turns nearby water to ice |
| Dune | Desert | burrows into sand and waits for you |
| Mesa | Badlands | fire-proof, drops gold nuggets |
| Mire | Swamps | slow, but its blast slows you down |
| Bloom | Lush Caves | small blast that grows moss and azaleas |
| Pale | Dark Forest | no hiss, and it only moves while you aren't looking |
| Tide | Beaches, warm oceans | breathes and swims underwater, huge knockback |
| Blossom | Cherry Grove | weak blast, huge knockback, petal shower |
| Vine | Jungles | climbs walls like a spider |
| Ember | Nether Wastes, Basalt Deltas | fire blast, fire-proof, brings creepers to the Nether |

Everything vanilla creepers do still works: cats scare them, lightning charges them, skeletons make them drop discs.

## Config
`config/biomebound.properties`: `replace_chance` (share of creepers in a themed biome that become its variant, default 0.75),
`ember_nether_chance` (share of zombified piglins and magma cubes in Ember biomes that become Ember Creepers, default 0.08),
`enable.<variant>`, and `cosmetic_only` (looks only, no special effects).

Biomes are data-driven: `data/biomebound/tags/worldgen/biome/<variant>_creeper_biomes.json`.

## Building
JDK 21. `./gradlew build` makes `fabric/build/libs` and `neoforge/build/libs`.
Art: `python3 tools/creeper_gen.py build/art && python3 tools/make_data.py build/art`; models: `python3 tools/model_codegen.py build/art/variants.json`.

## License
MIT. All art and code are original.
