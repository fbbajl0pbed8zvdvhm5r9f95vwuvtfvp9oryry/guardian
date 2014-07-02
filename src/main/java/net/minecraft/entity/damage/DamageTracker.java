package net.minecraft.entity.damage;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;

public class DamageTracker {
    private final List records = Lists.newArrayList();
    private final LivingEntity entity;
    private int lastDamageTime;
    private int ageOfLastDamage;
    private int lastStatusChangeAge;
    private boolean inCombatWithMob;
    private boolean takingDamage;
    private String nextFallLocation;

    public DamageTracker(LivingEntity var1) {
        this.entity = var1;
    }

    public void prepareForNextDamage() {
        this.clearFallLocation();
        if (this.entity.isClimbing()) {
            Block var1 = this.entity.world.getBlockState(new BlockPos(this.entity.x, this.entity.getShape().minY, this.entity.z)).getBlock();
            if (var1 == Blocks.LADDER) {
                this.nextFallLocation = "ladder";
            } else if (var1 == Blocks.VINE) {
                this.nextFallLocation = "vines";
            }
        } else if (this.entity.isInWater()) {
            this.nextFallLocation = "water";
        }
    }

    public void recordDamage(DamageSource var1, float var2, float var3) {
        this.resetStatus();
        this.prepareForNextDamage();
        DamageRecord var4 = new DamageRecord(var1, this.entity.ticks, var2, var3, this.nextFallLocation, this.entity.fallDistance);
        this.records.add(var4);
        this.lastDamageTime = this.entity.ticks;
        this.takingDamage = true;
        if (var4.isCombat() && !this.inCombatWithMob && this.entity.isAlive()) {
            this.inCombatWithMob = true;
            this.ageOfLastDamage = this.entity.ticks;
            this.lastStatusChangeAge = this.ageOfLastDamage;
            this.entity.enterCombat();
        }
    }

    public Text getDeathMessage() {
        if (this.records.size() == 0) {
            return new TranslatableText("death.attack.generic", this.entity.getDisplayName());
        }

        DamageRecord var1 = this.getDamageBeforeLargestFall();
        DamageRecord var2 = (DamageRecord)this.records.get(this.records.size() - 1);
        Text var4 = var2.getAttackerName();
        Entity var5 = var2.getSource().getAttacker();
        Text var3;
        if (var1 != null && var2.getSource() == DamageSource.FALL) {
            Text var6 = var1.getAttackerName();
            if (var1.getSource() == DamageSource.FALL || var1.getSource() == DamageSource.OUT_OF_WORLD) {
                var3 = new TranslatableText("death.fell.accident." + this.getFallLocation(var1), this.entity.getDisplayName());
            } else if (var6 != null && (var4 == null || !var6.equals(var4))) {
                Entity var9 = var1.getSource().getAttacker();
                ItemStack var8 = var9 instanceof LivingEntity ? ((LivingEntity)var9).getDisplayItemInHand() : null;
                if (var8 != null && var8.hasCustomHoverName()) {
                    var3 = new TranslatableText("death.fell.assist.item", this.entity.getDisplayName(), var6, var8.getDisplayName());
                } else {
                    var3 = new TranslatableText("death.fell.assist", this.entity.getDisplayName(), var6);
                }
            } else if (var4 != null) {
                ItemStack var7 = var5 instanceof LivingEntity ? ((LivingEntity)var5).getDisplayItemInHand() : null;
                if (var7 != null && var7.hasCustomHoverName()) {
                    var3 = new TranslatableText("death.fell.finish.item", this.entity.getDisplayName(), var4, var7.getDisplayName());
                } else {
                    var3 = new TranslatableText("death.fell.finish", this.entity.getDisplayName(), var4);
                }
            } else {
                var3 = new TranslatableText("death.fell.killer", this.entity.getDisplayName());
            }
        } else {
            var3 = var2.getSource().getDeathMessage(this.entity);
        }

        return var3;
    }

    public LivingEntity getInitialAttacker() {
        LivingEntity var1 = null;
        PlayerEntity var2 = null;
        float var3 = 0.0F;
        float var4 = 0.0F;

        for (DamageRecord var6 : this.records) {
            if (var6.getSource().getAttacker() instanceof PlayerEntity && (var2 == null || var6.getDamage() > var4)) {
                var4 = var6.getDamage();
                var2 = (PlayerEntity)var6.getSource().getAttacker();
            }

            if (var6.getSource().getAttacker() instanceof LivingEntity && (var1 == null || var6.getDamage() > var3)) {
                var3 = var6.getDamage();
                var1 = (LivingEntity)var6.getSource().getAttacker();
            }
        }

        return var2 != null && var4 >= var3 / 3.0F ? var2 : var1;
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

    private String getFallLocation(DamageRecord var1) {
        return var1.getFallLocation() == null ? "generic" : var1.getFallLocation();
    }

    public int getDuration() {
        return this.inCombatWithMob ? this.entity.ticks - this.ageOfLastDamage : this.lastStatusChangeAge - this.ageOfLastDamage;
    }

    private void clearFallLocation() {
        this.nextFallLocation = null;
    }

    public void resetStatus() {
        int var1 = this.inCombatWithMob ? 300 : 100;
        if (this.takingDamage && (!this.entity.isAlive() || this.entity.ticks - this.lastDamageTime > var1)) {
            boolean var2 = this.inCombatWithMob;
            this.takingDamage = false;
            this.inCombatWithMob = false;
            this.lastStatusChangeAge = this.entity.ticks;
            if (var2) {
                this.entity.endCombat();
            }

            this.records.clear();
        }
    }

    public LivingEntity getPlayer() {
        return this.entity;
    }
}

