package net.minecraft.entity.living.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.FoodItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.Difficulty;

public class HungerManager {
    private int foodLevel = 20;
    private float saturationLevel;
    private float exhaustion;
    private int starvationTimer;
    private int lastFoodLevel = 20;

    public HungerManager() {
        this.saturationLevel = 5.0F;
    }

    public void add(int var1, float var2) {
        this.foodLevel = Math.min(var1 + this.foodLevel, 20);
        this.saturationLevel = Math.min(this.saturationLevel + var1 * var2 * 2.0F, this.foodLevel);
    }

    public void add(FoodItem var1, ItemStack var2) {
        this.add(var1.getHungerPoints(var2), var1.getSaturation(var2));
    }

    public void tick(PlayerEntity var1) {
        Difficulty var2 = var1.world.getDifficulty();
        this.lastFoodLevel = this.foodLevel;
        if (this.exhaustion > 4.0F) {
            this.exhaustion -= 4.0F;
            if (this.saturationLevel > 0.0F) {
                this.saturationLevel = Math.max(this.saturationLevel - 1.0F, 0.0F);
            } else if (var2 != Difficulty.PEACEFUL) {
                this.foodLevel = Math.max(this.foodLevel - 1, 0);
            }
        }

        if (var1.world.getGameRules().getBoolean("naturalRegeneration") && this.foodLevel >= 18 && var1.needsHealing()) {
            this.starvationTimer++;
            if (this.starvationTimer >= 80) {
                var1.heal(1.0F);
                this.addExhaustion(3.0F);
                this.starvationTimer = 0;
            }
        } else if (this.foodLevel <= 0) {
            this.starvationTimer++;
            if (this.starvationTimer >= 80) {
                if (var1.getHealth() > 10.0F || var2 == Difficulty.HARD || var1.getHealth() > 1.0F && var2 == Difficulty.NORMAL) {
                    var1.takeDamage(DamageSource.STARVE, 1.0F);
                }

                this.starvationTimer = 0;
            }
        } else {
            this.starvationTimer = 0;
        }
    }

    public void readNbt(NbtCompound var1) {
        if (var1.contains("foodLevel", 99)) {
            this.foodLevel = var1.getInt("foodLevel");
            this.starvationTimer = var1.getInt("foodTickTimer");
            this.saturationLevel = var1.getFloat("foodSaturationLevel");
            this.exhaustion = var1.getFloat("foodExhaustionLevel");
        }
    }

    public void writeNbt(NbtCompound var1) {
        var1.putInt("foodLevel", this.foodLevel);
        var1.putInt("foodTickTimer", this.starvationTimer);
        var1.putFloat("foodSaturationLevel", this.saturationLevel);
        var1.putFloat("foodExhaustionLevel", this.exhaustion);
    }

    public int getFoodLevel() {
        return this.foodLevel;
    }

    @Environment(EnvType.CLIENT)
    public int getLastFoodLevel() {
        return this.lastFoodLevel;
    }

    public boolean needsFood() {
        return this.foodLevel < 20;
    }

    public void addExhaustion(float var1) {
        this.exhaustion = Math.min(this.exhaustion + var1, 40.0F);
    }

    public float getSaturationLevel() {
        return this.saturationLevel;
    }

    @Environment(EnvType.CLIENT)
    public void setFoodLevel(int var1) {
        this.foodLevel = var1;
    }

    @Environment(EnvType.CLIENT)
    public void setSaturationLevel(float var1) {
        this.saturationLevel = var1;
    }
}

