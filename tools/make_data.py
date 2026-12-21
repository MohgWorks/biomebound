"""(1.21.1 branch: older biome list, loot format and item models.) Writes textures, item models, lang, loot tables and biome tags.
Usage: python3 tools/creeper_gen.py build/art && python3 tools/make_data.py build/art"""
import json, os, shutil, sys
ART = sys.argv[1]
R = os.path.join(os.path.dirname(__file__), '..', 'common', 'src', 'main', 'resources')
A = os.path.join(R, 'assets', 'biomebound'); D = os.path.join(R, 'data', 'biomebound')

def w(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w') as f: json.dump(obj, f, indent=2); f.write('\n')

KINDS = {
 'dappled': ('Dappled Creeper', ['minecraft:flower_forest', 'minecraft:birch_forest', 'minecraft:old_growth_birch_forest', 'minecraft:meadow'], ('minecraft:birch_leaves', 0, 1)),
 'sulfur': ('Sulfur Creeper', ['minecraft:dripstone_caves'], ('minecraft:glowstone_dust', 0, 1)),
 'glacial': ('Glacial Creeper', ['minecraft:frozen_peaks', 'minecraft:ice_spikes', 'minecraft:snowy_slopes', 'minecraft:jagged_peaks'], ('minecraft:snowball', 0, 2)),
 'dune': ('Dune Creeper', ['minecraft:desert'], ('minecraft:sand', 0, 2)),
 'mesa': ('Mesa Creeper', ['#minecraft:is_badlands'], ('minecraft:gold_nugget', 1, 3)),
 'mire': ('Mire Creeper', ['minecraft:swamp', 'minecraft:mangrove_swamp'], ('minecraft:slime_ball', 0, 1)),
 'bloom': ('Bloom Creeper', ['minecraft:lush_caves'], ('minecraft:glow_berries', 0, 2)),
 'pale': ('Pale Creeper', ['minecraft:dark_forest'], ('minecraft:bone_meal', 0, 2)),
 'tide': ('Tide Creeper', ['minecraft:beach', 'minecraft:stony_shore', 'minecraft:warm_ocean', 'minecraft:lukewarm_ocean', 'minecraft:deep_lukewarm_ocean'], ('minecraft:prismarine_shard', 0, 1)),
 'blossom': ('Blossom Creeper', ['minecraft:cherry_grove'], ('minecraft:pink_petals', 0, 2)),
 'vine': ('Vine Creeper', ['#minecraft:is_jungle'], ('minecraft:vine', 0, 2)),
 'ember': ('Ember Creeper', ['minecraft:basalt_deltas', 'minecraft:nether_wastes'], ('minecraft:magma_cream', 0, 1)),
}

lang = {'itemGroup.biomebound': 'Biomebound: Creepers'}
for k, (name, biomes, extra) in KINDS.items():
    e = f'{k}_creeper'
    d = os.path.join(A, 'textures', 'entity', 'creeper'); os.makedirs(d, exist_ok=True)
    shutil.copy(f'{ART}/textures/{e}.png', d)
    if os.path.exists(f'{ART}/textures/{e}_glow.png'): shutil.copy(f'{ART}/textures/{e}_glow.png', d)
    d = os.path.join(A, 'textures', 'item'); os.makedirs(d, exist_ok=True)
    shutil.copy(f'{ART}/eggs/{e}_spawn_egg.png', d)
    w(f'{A}/models/item/{e}_spawn_egg.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'biomebound:item/{e}_spawn_egg'}})
    lang[f'entity.biomebound.{e}'] = name
    lang[f'item.biomebound.{e}_spawn_egg'] = f'{name} Spawn Egg'
    w(f'{D}/tags/worldgen/biome/{e}_biomes.json', {'replace': False, 'values': biomes})
    pools = [
        {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'minecraft:gunpowder', 'functions': [
            {'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 0, 'max': 2}},
            {'function': 'minecraft:enchanted_count_increase', 'enchantment': 'minecraft:looting', 'count': {'type': 'minecraft:uniform', 'min': 0.0, 'max': 1.0}}]}]},
        {'rolls': 1, 'conditions': [{'condition': 'minecraft:entity_properties', 'entity': 'attacker', 'predicate': {'type': '#minecraft:skeletons'}}],
         'entries': [{'type': 'minecraft:tag', 'expand': True, 'name': 'minecraft:creeper_drop_music_discs'}]},
    ]
    if extra:
        item, lo, hi = extra
        pools.append({'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': item, 'functions': [
            {'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': lo, 'max': hi}},
            {'function': 'minecraft:enchanted_count_increase', 'enchantment': 'minecraft:looting', 'count': {'type': 'minecraft:uniform', 'min': 0.0, 'max': 1.0}}]}]})
    w(f'{D}/loot_table/entities/{e}.json', {'type': 'minecraft:entity', 'pools': pools, 'random_sequence': f'biomebound:entities/{e}'})
w(f'{A}/lang/en_us.json', lang)
# creeper-like tags so other mods and vanilla checks treat them as creepers where it matters
print('ok')
