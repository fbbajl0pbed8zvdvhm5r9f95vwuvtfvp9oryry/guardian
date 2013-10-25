package net.minecraft.entity.damage;

import net.minecraft.entity.LivingEntity;
import net.minecraft.text.Text;

public class DamageRecord {
    private final DamageSource damageSource;
    private final int entityAge;
    private final float damage;
    private final float entityHealth;
    private final String fallDeathSuffix;
    private final float fallDistance;

    public DamageRecord(DamageSource var1, int var2, float var3, float var4, String var5, float var6) {
        this.damageSource = var1;
        this.entityAge = var2;
        this.damage = var4;
        this.entityHealth = var3;
        this.fallDeathSuffix = var5;
        this.fallDistance = var6;
    }

    public DamageSource getDamageSource() {
        return this.damageSource;
    }

    public float getDamage() {
        return this.damage;
    }

    public boolean isAttackerLiving() {
        return this.damageSource.getAttacker() instanceof LivingEntity;
    }

    public String getFallDeathSuffix() {
        return this.fallDeathSuffix;
    }

    public Text getAttackerName() {
        return this.getDamageSource().getAttacker() == null ? null : this.getDamageSource().getAttacker().getName();
    }

    public float getFallDistance() {
        return this.damageSource == DamageSource.OUT_OF_WORLD ? Float.MAX_VALUE : this.fallDistance;
    }
}

