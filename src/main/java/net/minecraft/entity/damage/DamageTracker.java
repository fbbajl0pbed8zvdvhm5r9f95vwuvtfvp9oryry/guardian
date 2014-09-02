package net.minecraft.entity.damage;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;

public class DamageTracker {
    private final List recentDamage = Lists.newArrayList();
    private final LivingEntity entity;
    private int ageOnLastDamage;
    private int ageOnLastAttacked;
    private int ageOnLastUpdate;
    private boolean recentlyAttacked;
    private boolean hasDamage;
    private String fallDeathSuffix;

    public DamageTracker(LivingEntity var1) {
        this.entity = var1;
    }

    public void setFallDeathSuffix() {
        this.clearFallDeathSuffix();
        if (this.entity.isClimbing()) {
            Block var1 = this.entity.world.getBlockState(new BlockPos(this.entity.x, this.entity.getBoundingBox().minY, this.entity.z)).getBlock();
            if (var1 == Blocks.LADDER) {
                this.fallDeathSuffix = "ladder";
            } else if (var1 == Blocks.VINE) {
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
        if (var4.isAttackerLiving() && !this.recentlyAttacked && this.entity.isAlive()) {
            this.recentlyAttacked = true;
            this.ageOnLastAttacked = this.entity.ticksAlive;
            this.ageOnLastUpdate = this.ageOnLastAttacked;
            this.entity.enterCombat();
        }
    }

    public Text getDeathMessage() {
        if (this.recentDamage.size() == 0) {
            return new TranslatableText("death.attack.generic", this.entity.getName());
        }

        DamageRecord var1 = this.getBiggestFall();
        DamageRecord var2 = (DamageRecord)this.recentDamage.get(this.recentDamage.size() - 1);
        Text var4 = var2.getAttackerName();
        Entity var5 = var2.getDamageSource().getAttacker();
        Text var3;
        if (var1 != null && var2.getDamageSource() == DamageSource.FALL) {
            Text var6 = var1.getAttackerName();
            if (var1.getDamageSource() == DamageSource.FALL || var1.getDamageSource() == DamageSource.OUT_OF_WORLD) {
                var3 = new TranslatableText("death.fell.accident." + this.getFallDeathSuffix(var1), this.entity.getName());
            } else if (var6 != null && (var4 == null || !var6.equals(var4))) {
                Entity var9 = var1.getDamageSource().getAttacker();
                ItemStack var8 = var9 instanceof LivingEntity ? ((LivingEntity)var9).getStackInHand() : null;
                if (var8 != null && var8.hasCustomName()) {
                    var3 = new TranslatableText("death.fell.assist.item", this.entity.getName(), var6, var8.toHoverableText());
                } else {
                    var3 = new TranslatableText("death.fell.assist", this.entity.getName(), var6);
                }
            } else if (var4 != null) {
                ItemStack var7 = var5 instanceof LivingEntity ? ((LivingEntity)var5).getStackInHand() : null;
                if (var7 != null && var7.hasCustomName()) {
                    var3 = new TranslatableText("death.fell.finish.item", this.entity.getName(), var4, var7.toHoverableText());
                } else {
                    var3 = new TranslatableText("death.fell.finish", this.entity.getName(), var4);
                }
            } else {
                var3 = new TranslatableText("death.fell.killer", this.entity.getName());
            }
        } else {
            var3 = var2.getDamageSource().getDeathMessage(this.entity);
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

    public int getTimeSinceLastAttack() {
        return this.recentlyAttacked ? this.entity.ticksAlive - this.ageOnLastAttacked : this.ageOnLastUpdate - this.ageOnLastAttacked;
    }

    private void clearFallDeathSuffix() {
        this.fallDeathSuffix = null;
    }

    public void update() {
        int var1 = this.recentlyAttacked ? 300 : 100;
        if (this.hasDamage && (!this.entity.isAlive() || this.entity.ticksAlive - this.ageOnLastDamage > var1)) {
            boolean var2 = this.recentlyAttacked;
            this.hasDamage = false;
            this.recentlyAttacked = false;
            this.ageOnLastUpdate = this.entity.ticksAlive;
            if (var2) {
                this.entity.endCombat();
            }

            this.recentDamage.clear();
        }
    }

    public LivingEntity getEntity() {
        return this.entity;
    }
}

