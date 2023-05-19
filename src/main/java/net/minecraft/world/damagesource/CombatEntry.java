package net.minecraft.world.damagesource;

import javax.annotation.Nullable;

public record CombatEntry(DamageSource source, float damage, @Nullable FallLocation fallLocation, float fallDistance) {
    public CombatEntry(DamageSource damageSource, float f, @Nullable FallLocation fallLocation, float g) {
        this.source = damageSource;
        this.damage = f;
        this.fallLocation = fallLocation;
        this.fallDistance = g;
    }

    public DamageSource source() {
        return this.source;
    }

    public float damage() {
        return this.damage;
    }

    @Nullable
    public FallLocation fallLocation() {
        return this.fallLocation;
    }

    public float fallDistance() {
        return this.fallDistance;
    }
}

