package com.mohgworks.biomebound.entity;

import java.util.Locale;

/** The twelve biome creepers. Numbers are the blast power before the charged x2. */
public enum Kind {
    DAPPLED(2.5F, 0.25, false),
    SULFUR(2.0F, 0.25, false),
    GLACIAL(3.0F, 0.25, false),
    DUNE(3.0F, 0.25, false),
    MESA(3.0F, 0.25, true),
    MIRE(3.0F, 0.2, false),
    BLOOM(2.0F, 0.25, false),
    PALE(3.0F, 0.27, false),
    TIDE(3.0F, 0.25, false),
    BLOSSOM(2.0F, 0.25, false),
    VINE(3.0F, 0.25, false),
    EMBER(3.0F, 0.25, true);

    public final float power;
    public final double speed;
    public final boolean fireImmune;

    Kind(float power, double speed, boolean fireImmune) {
        this.power = power;
        this.speed = speed;
        this.fireImmune = fireImmune;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** Registry name of the entity, e.g. glacial_creeper. */
    public String entityName() {
        return id() + "_creeper";
    }
}
