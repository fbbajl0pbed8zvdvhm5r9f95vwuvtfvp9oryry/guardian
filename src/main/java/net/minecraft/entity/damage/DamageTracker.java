package net.minecraft.entity.damage;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.ChatMessage;
import net.minecraft.util.math.MathHelper;

public class DamageTracker {
    private final List recentDamage = new ArrayList();
    private final LivingEntity entity;
    private int ageOnLastDamage;
    private boolean recentlyAttacked;
    private boolean hasDamage;
    private String fallDeathSuffix;

    public DamageTracker(LivingEntity var1) {
        this.entity = var1;
    }

    public void setFallDeathSuffix() {
        this.clearFallDeathSuffix();
        if (this.entity.isClimbing()) {
            int var1 = this.entity
                .world
                .getBlock(MathHelper.floor(this.entity.x), MathHelper.floor(this.entity.boundingBox.minY), MathHelper.floor(this.entity.z));
            if (var1 == Block.LADDER_BLOCK.id) {
                this.fallDeathSuffix = "ladder";
            } else if (var1 == Block.VINE.id) {
                this.fallDeathSuffix = "vines";
            }
        } else if (this.entity.isTouchingWater()) {
            this.fallDeathSuffix = "water";
        }
    }

    public void onDamage(DamageSource var1, float var2, float var3) {
        this.update();
        this.setFallDeathSuffix();
        DamageRecord var4 = new DamageRecord(var1, this.entity.ticksAlive, var2, var3, this.fallDeathSuffix, this.entity.fallDistance);
        this.recentDamage.add(var4);
        this.ageOnLastDamage = this.entity.ticksAlive;
        this.hasDamage = true;
        this.recentlyAttacked = this.recentlyAttacked | var4.isAttackerLiving();
    }

    public ChatMessage method_6076() {
        if (this.recentDamage.size() == 0) {
            return ChatMessage.createTranslateMessage("death.attack.generic", this.entity.getLocalizationKey());
        }

        DamageRecord var1 = this.getBiggestFall();
        DamageRecord var2 = (DamageRecord)this.recentDamage.get(this.recentDamage.size() - 1);
        String var4 = var2.getAttackerTranslationKey();
        Entity var5 = var2.getDamageSource().getAttacker();
        ChatMessage var3;
        if (var1 != null && var2.getDamageSource() == DamageSource.FALL) {
            String var6 = var1.getAttackerTranslationKey();
            if (var1.getDamageSource() == DamageSource.FALL || var1.getDamageSource() == DamageSource.OUT_OF_WORLD) {
                var3 = ChatMessage.createTranslateMessage("death.fell.accident." + this.getFallDeathSuffix(var1), this.entity.getLocalizationKey());
            } else if (var6 != null && (var4 == null || !var6.equals(var4))) {
                Entity var9 = var1.getDamageSource().getAttacker();
                ItemStack var8 = var9 instanceof LivingEntity ? ((LivingEntity)var9).getStackInHand() : null;
                if (var8 != null && var8.hasCustomName()) {
                    var3 = ChatMessage.createTranslateMessage("death.fell.assist.item", this.entity.getLocalizationKey(), var6, var8.getCustomName());
                } else {
                    var3 = ChatMessage.createTranslateMessage("death.fell.assist", this.entity.getLocalizationKey(), var6);
                }
            } else if (var4 != null) {
                ItemStack var7 = var5 instanceof LivingEntity ? ((LivingEntity)var5).getStackInHand() : null;
                if (var7 != null && var7.hasCustomName()) {
                    var3 = ChatMessage.createTranslateMessage("death.fell.finish.item", this.entity.getLocalizationKey(), var4, var7.getCustomName());
                } else {
                    var3 = ChatMessage.createTranslateMessage("death.fell.finish", this.entity.getLocalizationKey(), var4);
                }
            } else {
                var3 = ChatMessage.createTranslateMessage("death.fell.killer", this.entity.getLocalizationKey());
            }
        } else {
            var3 = var2.getDamageSource().method_6079(this.entity);
        }

        return var3;
    }

    public LivingEntity getLastAttacker() {
        LivingEntity var1 = null;
        PlayerEntity var2 = null;
        float var3 = 0.0F;
        float var4 = 0.0F;

        for (DamageRecord var6 : this.recentDamage) {
            if (var6.getDamageSource().getAttacker() instanceof PlayerEntity && (var2 == null || var6.getDamage() > var4)) {
                var4 = var6.getDamage();
                var2 = (PlayerEntity)var6.getDamageSource().getAttacker();
            }

            if (var6.getDamageSource().getAttacker() instanceof LivingEntity && (var1 == null || var6.getDamage() > var3)) {
                var3 = var6.getDamage();
                var1 = (LivingEntity)var6.getDamageSource().getAttacker();
            }
        }

        return var2 != null && var4 >= var3 / 3.0F ? var2 : var1;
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

            if (var6.getFallDeathSuffix() != null && (var2 == null || var6.getDamage() > var3)) {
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
        if (this.hasDamage && this.entity.ticksAlive - this.ageOnLastDamage > var1) {
            this.recentDamage.clear();
            this.hasDamage = false;
            this.recentlyAttacked = false;
        }
    }
}

