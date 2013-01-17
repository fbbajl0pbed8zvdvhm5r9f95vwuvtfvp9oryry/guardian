package net.minecraft.entity.damage;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.locale.I18n;
import net.minecraft.util.math.MathHelper;

public class DamageTracker {
    private final List records = new ArrayList();
    private final MobEntity entity;
    private int lastDamageTime = 0;
    private boolean inCombatWithMob = false;
    private boolean takingDamage = false;
    private String nextFallLocation;

    public DamageTracker(MobEntity var1) {
        this.entity = var1;
    }

    public void prepareForNextDamage() {
        this.clearFallLocation();
        if (this.entity.isClimbing()) {
            int var1 = this.entity.world.getBlock(MathHelper.floor(this.entity.x), MathHelper.floor(this.entity.shape.minY), MathHelper.floor(this.entity.z));
            if (var1 == Block.LADDER.id) {
                this.nextFallLocation = "ladder";
            } else if (var1 == Block.VINE.id) {
                this.nextFallLocation = "vines";
            }
        } else if (this.entity.isInWater()) {
            this.nextFallLocation = "water";
        }
    }

    public void recordDamage(DamageSource var1, int var2, int var3) {
        this.resetStatus();
        this.prepareForNextDamage();
        DamageRecord var4 = new DamageRecord(var1, this.entity.ticks, var2, var3, this.nextFallLocation, this.entity.fallDistance);
        this.records.add(var4);
        this.lastDamageTime = this.entity.ticks;
        this.takingDamage = true;
        this.inCombatWithMob = this.inCombatWithMob | var4.isCombat();
    }

    public String getDeathMessage() {
        if (this.records.size() == 0) {
            return this.entity.getName() + " died";
        }

        DamageRecord var1 = this.getDamageBeforeLargestFall();
        DamageRecord var2 = (DamageRecord)this.records.get(this.records.size() - 1);
        String[] var3 = new String[2];
        int var4 = 0;
        String var5 = var2.getAttackerName();
        Entity var6 = var2.getSource().getAttacker();
        ItemStack var7 = var6 instanceof MobEntity ? ((MobEntity)var6).getDisplayItemInHand() : null;
        if (var1 != null && var4 < var3.length) {
            String var8 = var1.getAttackerName();
            String var9 = this.getFallCause(var1);
            if (var1.getSource() != DamageSource.FALL && var1.getSource() != DamageSource.OUT_OF_WORLD) {
                if (var8 == null || var5 != null && var8.equals(var5)) {
                    var3[var4++] = I18n.translate("death.fell.by.killer", var9);
                } else {
                    var3[var4++] = I18n.translate("death.fell.by.assist", var9, var8);
                }
            } else {
                var3[var4++] = I18n.translate("death.fell.by.accident", this.getFallLocation(var1));
            }

            if (!var2.isCombat() && var4 < var3.length) {
                String var10 = "death.fell.to." + var2.getSource().getName();
                if (I18n.hasTranslation(var10)) {
                    var3[var4++] = I18n.translate(var10);
                }
            }

            if (var4 < var3.length && var5 != null) {
                if (var7 != null && var7.hasCustomHoverName()) {
                    var3[var4++] = I18n.translate("death.fell.finished.assist.item", var5, var7.getHoverName());
                } else {
                    var3[var4++] = I18n.translate("death.fell.finished.assist", var5);
                }
            } else if (var4 < var3.length && var7 != null && var7.hasCustomHoverName()) {
                var3[var4++] = I18n.translate("death.fell.finished.item", var7.getHoverName());
            }
        }

        if (var1 == null && var4 < var3.length) {
            var3[var4++] = var2.getSource().getDeathMessage(this.entity);
        }

        if (var4 == 1) {
            return I18n.translate("death.cause.kill", this.entity.getName(), var3[0]);
        } else {
            return var4 == 2 ? I18n.translate("death.cause.assist", this.entity.getName(), var3[0], var3[1]) : "??";
        }
    }

    public MobEntity getInitialAttacker() {
        MobEntity var1 = null;
        PlayerEntity var2 = null;
        int var3 = 0;
        int var4 = 0;

        for (DamageRecord var6 : this.records) {
            if (var6.getSource().getAttacker() instanceof PlayerEntity && (var2 == null || var6.getDamage() > var4)) {
                var4 = var6.getDamage();
                var2 = (PlayerEntity)var6.getSource().getAttacker();
            }

            if (var6.getSource().getAttacker() instanceof MobEntity && (var1 == null || var6.getDamage() > var3)) {
                var3 = var6.getDamage();
                var1 = (MobEntity)var6.getSource().getAttacker();
            }
        }

        return var2 != null && var4 >= var3 / 3 ? var2 : var1;
    }

    private DamageRecord getDamageBeforeLargestFall() {
        DamageRecord var1 = null;
        DamageRecord var2 = null;
        byte var3 = 0;
        float var4 = 0.0F;

        for (int var5 = 0; var5 < this.records.size(); var5++) {
            DamageRecord var6 = (DamageRecord)this.records.get(var5);
            DamageRecord var7 = var5 > 0 ? (DamageRecord)this.records.get(var5 - 1) : null;
            if ((var6.getSource() == DamageSource.FALL || var6.getSource() == DamageSource.OUT_OF_WORLD)
                && var6.getFallDistance() > 0.0F
                && (var1 == null || var6.getFallDistance() > var4)) {
                if (var5 > 0) {
                    var1 = var7;
                } else {
                    var1 = var6;
                }

                var4 = var6.getFallDistance();
            }

            if (var6.getFallLocation() != null && (var2 == null || var6.getDamage() > var3)) {
                var2 = var6;
            }
        }

        if (var4 > 5.0F && var1 != null) {
            return var1;
        } else {
            return var3 > 5 && var2 != null ? var2 : null;
        }
    }

    private String getFallCause(DamageRecord var1) {
        String var2 = var1.getSource() == null ? null : "death.fell.cause." + var1.getSource().getName();
        String var3 = this.getFallLocation(var1);
        if (var2 != null && I18n.hasTranslation(var2)) {
            return I18n.translate(var2, var3);
        }

        if (var2 != null) {
            System.out.println("Unknown cause: " + var2);
        }

        return I18n.translate("death.fell.cause.generic", var3);
    }

    private String getFallLocation(DamageRecord var1) {
        String var2 = var1.getFallLocation() == null ? null : "death.fell.from." + var1.getFallLocation();
        if (var2 != null && I18n.hasTranslation(var2)) {
            return I18n.translate(var2);
        }

        if (var2 != null) {
            System.out.println("Unknown location: " + var2);
        }

        return I18n.translate("death.fell.from.generic", var1.getFallLocation());
    }

    private void clearFallLocation() {
        this.nextFallLocation = null;
    }

    private void resetStatus() {
        int var1 = this.inCombatWithMob ? 300 : 100;
        if (this.takingDamage && this.entity.ticks - this.lastDamageTime > var1) {
            this.records.clear();
            this.takingDamage = false;
            this.inCombatWithMob = false;
        }
    }
}

