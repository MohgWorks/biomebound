package com.mohgworks.biomebound;

import com.mohgworks.biomebound.entity.Kind;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;
import java.util.Properties;

/** config/biomebound.properties, written with defaults on first start. */
public final class BiomeboundConfig {
    private static final Path FILE = Path.of("config", "biomebound.properties");
    private static final Map<Kind, Boolean> ENABLED = new EnumMap<>(Kind.class);
    private static double replaceChance = 0.75;
    private static double netherChance = 0.08;
    private static boolean cosmeticOnly = false;

    private BiomeboundConfig() {}

    public static boolean enabled(Kind kind) {
        return ENABLED.getOrDefault(kind, true);
    }

    /** Share of vanilla creeper spawns in a themed biome that become that biome's creeper. */
    public static double replaceChance() {
        return replaceChance;
    }

    /** Share of zombified piglin and magma cube spawns in Ember biomes that become Ember Creepers. */
    public static double netherChance() {
        return netherChance;
    }

    /** Keep the looks but turn off every special effect (for modpacks that want vanilla balance). */
    public static boolean cosmeticOnly() {
        return cosmeticOnly;
    }

    public static void load() {
        Properties p = new Properties();
        if (Files.exists(FILE)) {
            try (Reader r = Files.newBufferedReader(FILE)) {
                p.load(r);
            } catch (IOException | IllegalArgumentException e) {
                Biomebound.LOGGER.warn("Could not read {}, using defaults", FILE, e);
            }
        }
        replaceChance = clamp(parse(p.getProperty("replace_chance"), 0.75));
        netherChance = clamp(parse(p.getProperty("ember_nether_chance"), 0.08));
        cosmeticOnly = Boolean.parseBoolean(p.getProperty("cosmetic_only", "false"));
        for (Kind kind : Kind.values()) {
            ENABLED.put(kind, Boolean.parseBoolean(p.getProperty("enable." + kind.id(), "true")));
        }
        save();
    }

    private static void save() {
        Properties p = new Properties();
        p.setProperty("replace_chance", Double.toString(replaceChance));
        p.setProperty("ember_nether_chance", Double.toString(netherChance));
        p.setProperty("cosmetic_only", Boolean.toString(cosmeticOnly));
        for (Kind kind : Kind.values()) p.setProperty("enable." + kind.id(), Boolean.toString(enabled(kind)));
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer w = Files.newBufferedWriter(FILE)) {
                p.store(w, "Biomebound: Creepers. replace_chance = share (0-1) of creepers in a themed biome that become its variant. "
                        + "ember_nether_chance = share of zombified piglins and magma cubes in Ember biomes that become Ember Creepers. "
                        + "enable.<variant>=false stops that variant from spawning naturally. "
                        + "cosmetic_only=true keeps the looks but turns off all special effects.");
            }
        } catch (IOException e) {
            Biomebound.LOGGER.warn("Could not write {}", FILE, e);
        }
    }

    private static double parse(String s, double def) {
        try {
            return s == null ? def : Double.parseDouble(s.trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }
}
