package com.mohgworks.biomebound.entity;

import com.mohgworks.biomebound.Biomebound;
import com.mohgworks.biomebound.BiomeboundConfig;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Natural spawning: a share of vanilla creepers that spawn in a themed biome turn into that biome's
 * creeper. Which biomes count is set by the biome tags data/biomebound/tags/worldgen/biome/&lt;kind&gt;_creeper_biomes.json,
 * so data packs can change them.
 */
public final class Spawning {
    public static final Map<Kind, TagKey<Biome>> BIOMES = new EnumMap<>(Kind.class);

    static {
        for (Kind kind : Kind.values()) {
            BIOMES.put(kind, TagKey.create(Registries.BIOME, Biomebound.id(kind.entityName() + "_biomes")));
        }
    }

    private Spawning() {}

    /**
     * Natural and chunk-generation spawns: when a vanilla creeper (or, in Ember biomes, a zombified piglin or
     * magma cube) is about to join the world, cancel it and add the biome creeper in its place.
     */
    public static void onFinalizeSpawn(MobSpawnEvent.FinalizeSpawn event) {
        MobSpawnType reason = event.getSpawnType();
        if (reason != MobSpawnType.NATURAL && reason != MobSpawnType.CHUNK_GENERATION) return;
        Entity entity = event.getEntity();
        Entity replacement = replace(event.getLevel(), entity, reason);
        if (replacement != entity) {
            event.setSpawnCancelled(true);
            event.getLevel().addFreshEntityWithPassengers(replacement);
        }
    }

    /** Returns the mob that should actually be added: the given one, or a biome creeper standing in for it. */
    public static Entity replace(ServerLevelAccessor level, Entity entity, MobSpawnType reason) {
        if (!(entity instanceof Mob mob) || entity.getVehicle() != null || !entity.getPassengers().isEmpty()) return entity;
        Kind kind;
        if (entity.getClass() == Creeper.class) {
            kind = pick(level, mob);
        } else if (entity.getClass() == ZombifiedPiglin.class || entity.getClass() == MagmaCube.class) {
            kind = pickNether(level, mob);
        } else {
            return entity;
        }
        if (kind == null) return entity;
        BiomeCreeper creeper = ModEntities.CREEPERS.get(kind).create(level.getLevel());
        if (creeper == null) return entity;
        creeper.moveTo(entity.getX(), entity.getY(), entity.getZ(), entity.getYRot(), entity.getXRot());
        creeper.finalizeSpawn(level, level.getCurrentDifficultyAt(creeper.blockPosition()), reason, null, null);
        return creeper;
    }

    /** The Nether has no creepers, so the Ember Creeper takes the place of a few zombified piglins and magma cubes. */
    private static @Nullable Kind pickNether(ServerLevelAccessor level, Mob mob) {
        if (!BiomeboundConfig.enabled(Kind.EMBER) || !level.getBiome(mob.blockPosition()).is(BIOMES.get(Kind.EMBER))) return null;
        return mob.getRandom().nextDouble() < BiomeboundConfig.netherChance() ? Kind.EMBER : null;
    }

    private static @Nullable Kind pick(ServerLevelAccessor level, Mob mob) {
        Holder<Biome> biome = level.getBiome(mob.blockPosition());
        for (Kind kind : Kind.values()) {
            if (kind == Kind.EMBER) continue;
            if (BiomeboundConfig.enabled(kind) && biome.is(BIOMES.get(kind))) {
                return mob.getRandom().nextDouble() < BiomeboundConfig.replaceChance() ? kind : null;
            }
        }
        return null;
    }
}
