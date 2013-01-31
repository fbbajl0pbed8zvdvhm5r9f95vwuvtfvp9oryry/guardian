package net.minecraft.entity.damage;

import net.minecraft.entity.mob.MobEntity;

public class DamageRecord {
    private final DamageSource source;
    private final int time;
    private final int damage;
    private final int health;
    private final String fallLocation;
    private final float fallDistance;

    public DamageRecord(DamageSource var1, int var2, int var3, int var4, String var5, float var6) {
        this.source = var1;
        this.time = var2;
        this.damage = var4;
        this.health = var3;
        this.fallLocation = var5;
        this.fallDistance = var6;
    }

    public DamageSource getSource() {
        return this.source;
    }

    public int getDamage() {
        return this.damage;
    }

    public boolean isCombat() {
        return this.source.getAttacker() instanceof MobEntity;
    }

    public String getFallLocation() {
        return this.fallLocation;
    }

    public String getAttackerName() {
        return this.getSource().getAttacker() == null ? null : this.getSource().getAttacker().getDisplayName();
    }

    public float getFallDistance() {
        return this.source == DamageSource.OUT_OF_WORLD ? Float.MAX_VALUE : this.fallDistance;
    }
}

