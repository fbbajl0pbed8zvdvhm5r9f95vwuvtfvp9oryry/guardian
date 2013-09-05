package net.minecraft.entity.ai.goal;

import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.World;

public class WolfBegGoal extends Goal {
    private WolfEntity wolfEntity;
    private PlayerEntity playerEntity;
    private World world;
    private float begDistance;
    private int timer;

    public WolfBegGoal(WolfEntity var1, float var2) {
        this.wolfEntity = var1;
        this.world = var1.world;
        this.begDistance = var2;
        this.setControls(2);
    }

    @Override
    public boolean canStart() {
        this.playerEntity = this.world.getNearestPlayer(this.wolfEntity, this.begDistance);
        return this.playerEntity == null ? false : this.isAttractive(this.playerEntity);
    }

    @Override
    public boolean shouldContinue() {
        if (!this.playerEntity.isAlive()) {
            return false;
        } else {
            return this.wolfEntity.squaredDistanceTo(this.playerEntity) > this.begDistance * this.begDistance
                ? false
                : this.timer > 0 && this.isAttractive(this.playerEntity);
        }
    }

    @Override
    public void start() {
        this.wolfEntity.setBegging(true);
        this.timer = 40 + this.wolfEntity.getRandom().nextInt(40);
    }

    @Override
    public void stop() {
        this.wolfEntity.setBegging(false);
        this.playerEntity = null;
    }

    @Override
    public void tick() {
        this.wolfEntity
            .getLookControl()
            .lookAt(
                this.playerEntity.x, this.playerEntity.y + this.playerEntity.getEyeHeight(), this.playerEntity.z, 10.0F, this.wolfEntity.getLookPitchSpeed()
            );
        this.timer--;
    }

    private boolean isAttractive(PlayerEntity var1) {
        ItemStack var2 = var1.inventory.getSelectedItem();
        if (var2 == null) {
            return false;
        } else {
            return !this.wolfEntity.isTamed() && var2.getItem() == Items.BONE ? true : this.wolfEntity.isBreedingItem(var2);
        }
    }
}

