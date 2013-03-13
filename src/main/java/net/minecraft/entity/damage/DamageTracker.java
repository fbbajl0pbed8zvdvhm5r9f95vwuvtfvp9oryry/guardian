package net.minecraft.entity.damage;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.math.MathHelper;

public class DamageTracker {
    private final List recentDamage = new ArrayList();
    private final MobEntity mobEntity;
    private int ageOnLastDamage = 0;
    private boolean recentlyAttacked = false;
    private boolean hasDamage = false;
    private String fallDeathSuffix;

    public DamageTracker(MobEntity var1) {
        this.mobEntity = var1;
    }

    public void setFallDeathSuffix() {
        this.clearFallDeathSuffix();
        if (this.mobEntity.method_2660()) {
            int var1 = this.mobEntity
                .world
                .getBlock(MathHelper.floor(this.mobEntity.x), MathHelper.floor(this.mobEntity.boundingBox.minY), MathHelper.floor(this.mobEntity.z));
            if (var1 == Block.LADDER_BLOCK.id) {
                this.fallDeathSuffix = "ladder";
            } else if (var1 == Block.VINE.id) {
                this.fallDeathSuffix = "vines";
            }
        } else if (this.mobEntity.isTouchingWater()) {
            this.fallDeathSuffix = "water";
        }
    }

    public void method_5364(DamageSource var1, int var2, int var3) {
        this.update();
        this.setFallDeathSuffix();
        DamageRecord var4 = new DamageRecord(var1, this.mobEntity.ticksAlive, var2, var3, this.fallDeathSuffix, this.mobEntity.fallDistance);
        this.recentDamage.add(var4);
        this.ageOnLastDamage = this.mobEntity.ticksAlive;
        this.hasDamage = true;
        this.recentlyAttacked = this.recentlyAttacked | var4.isAttackerLiving();
    }

    public String method_5365() {
        if (this.recentDamage.size() == 0) {
            return this.mobEntity.getLocalizationKey() + " died";
        }

        DamageRecord var1 = this.getBiggestFall();
        DamageRecord var2 = (DamageRecord)this.recentDamage.get(this.recentDamage.size() - 1);
        String var3 = "";
        String var4 = var2.getAttackerTranslationKey();
        Entity var5 = var2.getDamageSource().getAttacker();
        if (var1 != null && var2.getDamageSource() == DamageSource.FALL) {
            String var6 = var1.getAttackerTranslationKey();
            if (var1.getDamageSource() == DamageSource.FALL || var1.getDamageSource() == DamageSource.OUT_OF_WORLD) {
                var3 = CommonI18n.translate("death.fell.accident." + this.getFallDeathSuffix(var1), this.mobEntity.getLocalizationKey());
            } else if (var6 != null && (var4 == null || !var6.equals(var4))) {
                Entity var10 = var1.getDamageSource().getAttacker();
                ItemStack var8 = var10 instanceof MobEntity ? ((MobEntity)var10).method_2640() : null;
                if (var8 != null && var8.hasCustomName()) {
                    var3 = CommonI18n.translate("death.fell.assist.item", this.mobEntity.getLocalizationKey(), var4, var8.getCustomName());
                } else {
                    var3 = CommonI18n.translate("death.fell.assist", this.mobEntity.getLocalizationKey(), var6);
                }
            } else if (var4 != null) {
                ItemStack var7 = var5 instanceof MobEntity ? ((MobEntity)var5).method_2640() : null;
                if (var7 != null && var7.hasCustomName()) {
                    var3 = CommonI18n.translate("death.fell.finish.item", this.mobEntity.getLocalizationKey(), var4, var7.getCustomName());
                } else {
                    var3 = CommonI18n.translate("death.fell.finish", this.mobEntity.getLocalizationKey(), var4);
                }
            } else {
                var3 = CommonI18n.translate("death.fell.killer", this.mobEntity.getLocalizationKey());
            }
        } else {
            var3 = var2.getDamageSource().method_5371(this.mobEntity);
        }

        return var3;
    }

    public MobEntity method_5366() {
        MobEntity var1 = null;
        PlayerEntity var2 = null;
        int var3 = 0;
        int var4 = 0;

        for (DamageRecord var6 : this.recentDamage) {
            if (var6.getDamageSource().getAttacker() instanceof PlayerEntity && (var2 == null || var6.method_5357() > var4)) {
                var4 = var6.method_5357();
                var2 = (PlayerEntity)var6.getDamageSource().getAttacker();
            }

            if (var6.getDamageSource().getAttacker() instanceof MobEntity && (var1 == null || var6.method_5357() > var3)) {
                var3 = var6.method_5357();
                var1 = (MobEntity)var6.getDamageSource().getAttacker();
            }
        }

        return var2 != null && var4 >= var3 / 3 ? var2 : var1;
    }

    private DamageRecord getBiggestFall() {
        DamageRecord var1 = null;
        DamageRecord var2 = null;
        byte var3 = 0;
        float var4 = 0.0F;

        for (int var5 = 0; var5 < this.recentDamage.size(); var5++) {
            DamageRecord var6 = (DamageRecord)this.recentDamage.get(var5);
            DamageRecord var7 = var5 > 0 ? (DamageRecord)this.recentDamage.get(var5 - 1) : null;
            if ((var6.getDamageSource() == DamageSource.FALL || var6.getDamageSource() == DamageSource.OUT_OF_WORLD)
                && var6.getFallDistance() > 0.0F
                && (var1 == null || var6.getFallDistance() > var4)) {
                if (var5 > 0) {
                    var1 = var7;
                } else {
                    var1 = var6;
                }

                var4 = var6.getFallDistance();
            }

            if (var6.getFallDeathSuffix() != null && (var2 == null || var6.method_5357() > var3)) {
                var2 = var6;
            }
        }

        if (var4 > 5.0F && var1 != null) {
            return var1;
        } else {
            return var3 > 5 && var2 != null ? var2 : null;
        }
    }

    private String getFallDeathSuffix(DamageRecord var1) {
        return var1.getFallDeathSuffix() == null ? "generic" : var1.getFallDeathSuffix();
    }

    private void clearFallDeathSuffix() {
        this.fallDeathSuffix = null;
    }

    private void update() {
        int var1 = this.recentlyAttacked ? 300 : 100;
        if (this.hasDamage && this.mobEntity.ticksAlive - this.ageOnLastDamage > var1) {
            this.recentDamage.clear();
            this.hasDamage = false;
            this.recentlyAttacked = false;
        }
    }
}

