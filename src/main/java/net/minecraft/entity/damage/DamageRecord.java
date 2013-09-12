package net.minecraft.entity.damage;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.text.Text;

public class DamageRecord {
    private final DamageSource source;
    private final int time;
    private final float damage;
    private final float health;
    private final String fallLocation;
    private final float fallDistance;

    public DamageRecord(DamageSource var1, int var2, float var3, float var4, String var5, float var6) {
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

    public float getDamage() {
        return this.damage;
    }

    public boolean isCombat() {
        return this.source.getAttacker() instanceof LivingEntity;
    }

    public String getFallLocation() {
        return this.fallLocation;
    }

    public Text getAttackerName() {
        return this.getSource().getAttacker() == null ? null : this.getSource().getAttacker().getDisplayName();
    }

    public float getFallDistance() {
        return this.source == DamageSource.OUT_OF_WORLD ? Float.MAX_VALUE : this.fallDistance;
    }
}

