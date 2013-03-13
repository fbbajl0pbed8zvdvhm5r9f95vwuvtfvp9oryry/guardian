package net.minecraft.entity.damage;

import net.minecraft.entity.mob.MobEntity;

public class DamageRecord {
    private final DamageSource damageSource;
    private final int entityAge;
    private final int field_6102;
    private final int field_6103;
    private final String fallDeathSuffix;
    private final float fallDistance;

    public DamageRecord(DamageSource var1, int var2, int var3, int var4, String var5, float var6) {
        this.damageSource = var1;
        this.entityAge = var2;
        this.field_6102 = var4;
        this.field_6103 = var3;
        this.fallDeathSuffix = var5;
        this.fallDistance = var6;
    }

    public DamageSource getDamageSource() {
        return this.damageSource;
    }

    public int method_5357() {
        return this.field_6102;
    }

    public boolean isAttackerLiving() {
        return this.damageSource.getAttacker() instanceof MobEntity;
    }

    public String getFallDeathSuffix() {
        return this.fallDeathSuffix;
    }

    public String getAttackerTranslationKey() {
        return this.getDamageSource().getAttacker() == null ? null : this.getDamageSource().getAttacker().getLocalizationKey();
    }

    public float getFallDistance() {
        return this.damageSource == DamageSource.OUT_OF_WORLD ? Float.MAX_VALUE : this.fallDistance;
    }
}

