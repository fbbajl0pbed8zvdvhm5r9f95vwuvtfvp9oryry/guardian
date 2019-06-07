package net.minecraft.entity.living.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_98660750;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameRules;

public class HungerManager {
    private int foodLevel = 20;
    private float saturationLevel;
    private float exhaustion;
    private int starvationTimer;
    private int lastFoodLevel = 20;

    public HungerManager() {
        this.saturationLevel = 5.0F;
    }

    public void add(int i, float f) {
        this.foodLevel = Math.min(i + this.foodLevel, 20);
        this.saturationLevel = Math.min(this.saturationLevel + i * f * 2.0F, this.foodLevel);
    }

    public void add(Item item, ItemStack itemStack) {
        if (item.m_12968870()) {
            C_98660750 c_98660750 = item.m_17558683();
            this.add(c_98660750.m_57930200(), c_98660750.m_01216436());
        }
    }

    public void tick(PlayerEntity playerEntity) {
        Difficulty difficulty = playerEntity.world.getDifficulty();
        this.lastFoodLevel = this.foodLevel;
        if (this.exhaustion > 4.0F) {
            this.exhaustion -= 4.0F;
            if (this.saturationLevel > 0.0F) {
                this.saturationLevel = Math.max(this.saturationLevel - 1.0F, 0.0F);
            } else if (difficulty != Difficulty.PEACEFUL) {
                this.foodLevel = Math.max(this.foodLevel - 1, 0);
            }
        }

        boolean bl = playerEntity.world.getGameRules().getBoolean(GameRules.NATURAL_REGENERATION);
        if (bl && this.saturationLevel > 0.0F && playerEntity.needsHealing() && this.foodLevel >= 20) {
            this.starvationTimer++;
            if (this.starvationTimer >= 10) {
                float f = Math.min(this.saturationLevel, 6.0F);
                playerEntity.heal(f / 6.0F);
                this.addExhaustion(f);
                this.starvationTimer = 0;
            }
        } else if (bl && this.foodLevel >= 18 && playerEntity.needsHealing()) {
            this.starvationTimer++;
            if (this.starvationTimer >= 80) {
                playerEntity.heal(1.0F);
                this.addExhaustion(6.0F);
                this.starvationTimer = 0;
            }
        } else if (this.foodLevel <= 0) {
            this.starvationTimer++;
            if (this.starvationTimer >= 80) {
                if (playerEntity.getHealth() > 10.0F || difficulty == Difficulty.HARD || playerEntity.getHealth() > 1.0F && difficulty == Difficulty.NORMAL) {
                    playerEntity.takeDamage(DamageSource.STARVE, 1.0F);
                }

                this.starvationTimer = 0;
            }
        } else {
            this.starvationTimer = 0;
        }
    }

    public void readNbt(NbtCompound nbtCompound) {
        if (nbtCompound.contains("foodLevel", 99)) {
            this.foodLevel = nbtCompound.getInt("foodLevel");
            this.starvationTimer = nbtCompound.getInt("foodTickTimer");
            this.saturationLevel = nbtCompound.getFloat("foodSaturationLevel");
            this.exhaustion = nbtCompound.getFloat("foodExhaustionLevel");
        }
    }

    public void writeNbt(NbtCompound nbtCompound) {
        nbtCompound.putInt("foodLevel", this.foodLevel);
        nbtCompound.putInt("foodTickTimer", this.starvationTimer);
        nbtCompound.putFloat("foodSaturationLevel", this.saturationLevel);
        nbtCompound.putFloat("foodExhaustionLevel", this.exhaustion);
    }

    public int getFoodLevel() {
        return this.foodLevel;
    }

    public boolean needsFood() {
        return this.foodLevel < 20;
    }

    public void addExhaustion(float f) {
        this.exhaustion = Math.min(this.exhaustion + f, 40.0F);
    }

    public float getSaturationLevel() {
        return this.saturationLevel;
    }

    public void setFoodLevel(int i) {
        this.foodLevel = i;
    }

    @Environment(EnvType.CLIENT)
    public void setSaturationLevel(float f) {
        this.saturationLevel = f;
    }
}

