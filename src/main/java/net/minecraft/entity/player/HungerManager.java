package net.minecraft.entity.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.FoodItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.Difficulty;

public class HungerManager {
    private int foodLevel = 20;
    private float foodSaturationLevel;
    private float exhaustion;
    private int foodStarvationTimer;
    private int prevFoodLevel = 20;

    public HungerManager() {
        this.foodSaturationLevel = 5.0F;
    }

    public void add(int var1, float var2) {
        this.foodLevel = Math.min(var1 + this.foodLevel, 20);
        this.foodSaturationLevel = Math.min(this.foodSaturationLevel + var1 * var2 * 2.0F, this.foodLevel);
    }

    public void incrementStat(FoodItem var1, ItemStack var2) {
        this.add(var1.getHungerPoints(var2), var1.getSaturation(var2));
    }

    public void update(PlayerEntity var1) {
        Difficulty var2 = var1.world.difficulty;
        this.prevFoodLevel = this.foodLevel;
        if (this.exhaustion > 4.0F) {
            this.exhaustion -= 4.0F;
            if (this.foodSaturationLevel > 0.0F) {
                this.foodSaturationLevel = Math.max(this.foodSaturationLevel - 1.0F, 0.0F);
            } else if (var2 != Difficulty.PEACEFUL) {
                this.foodLevel = Math.max(this.foodLevel - 1, 0);
            }
        }

        if (var1.world.getGameRules().getBoolean("naturalRegeneration") && this.foodLevel >= 18 && var1.canFoodHeal()) {
            this.foodStarvationTimer++;
            if (this.foodStarvationTimer >= 80) {
                var1.heal(1.0F);
                this.addExhaustion(3.0F);
                this.foodStarvationTimer = 0;
            }
        } else if (this.foodLevel <= 0) {
            this.foodStarvationTimer++;
            if (this.foodStarvationTimer >= 80) {
                if (var1.getHealth() > 10.0F || var2 == Difficulty.HARD || var1.getHealth() > 1.0F && var2 == Difficulty.NORMAL) {
                    var1.damage(DamageSource.STARVE, 1.0F);
                }

                this.foodStarvationTimer = 0;
            }
        } else {
            this.foodStarvationTimer = 0;
        }
    }

    public void deserialize(NbtCompound var1) {
        if (var1.contains("foodLevel", 99)) {
            this.foodLevel = var1.getInt("foodLevel");
            this.foodStarvationTimer = var1.getInt("foodTickTimer");
            this.foodSaturationLevel = var1.getFloat("foodSaturationLevel");
            this.exhaustion = var1.getFloat("foodExhaustionLevel");
        }
    }

    public void serialize(NbtCompound var1) {
        var1.putInt("foodLevel", this.foodLevel);
        var1.putInt("foodTickTimer", this.foodStarvationTimer);
        var1.putFloat("foodSaturationLevel", this.foodSaturationLevel);
        var1.putFloat("foodExhaustionLevel", this.exhaustion);
    }

    public int getFoodLevel() {
        return this.foodLevel;
    }

    @Environment(EnvType.CLIENT)
    public int getPrevFoodLevel() {
        return this.prevFoodLevel;
    }

    public boolean isNotFull() {
        return this.foodLevel < 20;
    }

    public void addExhaustion(float var1) {
        this.exhaustion = Math.min(this.exhaustion + var1, 40.0F);
    }

    public float getSaturationLevel() {
        return this.foodSaturationLevel;
    }

    @Environment(EnvType.CLIENT)
    public void setFoodLevel(int var1) {
        this.foodLevel = var1;
    }

    @Environment(EnvType.CLIENT)
    public void setSaturationLevelClient(float var1) {
        this.foodSaturationLevel = var1;
    }
}

