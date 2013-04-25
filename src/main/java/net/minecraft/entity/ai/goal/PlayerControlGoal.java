package net.minecraft.entity.ai.goal;

import net.minecraft.block.Block;
import net.minecraft.block.SlabBlock;
import net.minecraft.entity.ai.pathing.PathFinder;
import net.minecraft.entity.ai.pathing.PathNode;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;

public class PlayerControlGoal extends Goal {
    private final MobEntity mob;
    private final float maxVelocity;
    private float speed = 0.0F;
    private boolean moving = false;
    private int movingTicks = 0;
    private int maxMovingTicks = 0;

    public PlayerControlGoal(MobEntity var1, float var2) {
        this.mob = var1;
        this.maxVelocity = var2;
        this.setControls(7);
    }

    @Override
    public void start() {
        this.speed = 0.0F;
    }

    @Override
    public void stop() {
        this.moving = false;
        this.speed = 0.0F;
    }

    @Override
    public boolean canStart() {
        return this.mob.isAlive() && this.mob.rider != null && this.mob.rider instanceof PlayerEntity && (this.moving || this.mob.canBeControlledByRider());
    }

    @Override
    public void tick() {
        PlayerEntity var1 = (PlayerEntity)this.mob.rider;
        PathFinderMobEntity var2 = (PathFinderMobEntity)this.mob;
        float var3 = MathHelper.wrapDegrees(var1.yaw - this.mob.yaw) * 0.5F;
        if (var3 > 5.0F) {
            var3 = 5.0F;
        }

        if (var3 < -5.0F) {
            var3 = -5.0F;
        }

        this.mob.yaw = MathHelper.wrapDegrees(this.mob.yaw + var3);
        if (this.speed < this.maxVelocity) {
            this.speed = this.speed + (this.maxVelocity - this.speed) * 0.01F;
        }

        if (this.speed > this.maxVelocity) {
            this.speed = this.maxVelocity;
        }

        int var4 = MathHelper.floor(this.mob.x);
        int var5 = MathHelper.floor(this.mob.y);
        int var6 = MathHelper.floor(this.mob.z);
        float var7 = this.speed;
        if (this.moving) {
            if (this.movingTicks++ > this.maxMovingTicks) {
                this.moving = false;
            }

            var7 += var7 * 1.15F * MathHelper.sin((float)this.movingTicks / this.maxMovingTicks * (float) Math.PI);
        }

        float var8 = 0.91F;
        if (this.mob.onGround) {
            var8 = 0.54600006F;
            int var9 = this.mob.world.getBlock(MathHelper.floor(var4), MathHelper.floor(var5) - 1, MathHelper.floor(var6));
            if (var9 > 0) {
                var8 = Block.BY_ID[var9].slipperiness * 0.91F;
            }
        }

        float var23 = 0.16277136F / (var8 * var8 * var8);
        float var10 = MathHelper.sin(var2.yaw * (float) Math.PI / 180.0F);
        float var11 = MathHelper.cos(var2.yaw * (float) Math.PI / 180.0F);
        float var12 = var2.getSpeed() * var23;
        float var13 = Math.max(var7, 1.0F);
        var13 = var12 / var13;
        float var14 = var7 * var13;
        float var15 = -(var14 * var10);
        float var16 = var14 * var11;
        if (MathHelper.abs(var15) > MathHelper.abs(var16)) {
            if (var15 < 0.0F) {
                var15 -= this.mob.width / 2.0F;
            }

            if (var15 > 0.0F) {
                var15 += this.mob.width / 2.0F;
            }

            var16 = 0.0F;
        } else {
            var15 = 0.0F;
            if (var16 < 0.0F) {
                var16 -= this.mob.width / 2.0F;
            }

            if (var16 > 0.0F) {
                var16 += this.mob.width / 2.0F;
            }
        }

        int var17 = MathHelper.floor(this.mob.x + var15);
        int var18 = MathHelper.floor(this.mob.z + var16);
        PathNode var19 = new PathNode(
            MathHelper.floor(this.mob.width + 1.0F), MathHelper.floor(this.mob.height + var1.height + 1.0F), MathHelper.floor(this.mob.width + 1.0F)
        );
        if (var4 != var17 || var6 != var18) {
            int var20 = this.mob.world.getBlock(var4, var5, var6);
            int var21 = this.mob.world.getBlock(var4, var5 - 1, var6);
            boolean var22 = this.canStepOnto(var20) || Block.BY_ID[var20] == null && this.canStepOnto(var21);
            if (!var22
                && PathFinder.getBlockingType(this.mob, var17, var5, var18, var19, false, false, true) == 0
                && PathFinder.getBlockingType(this.mob, var4, var5 + 1, var6, var19, false, false, true) == 1
                && PathFinder.getBlockingType(this.mob, var17, var5 + 1, var18, var19, false, false, true) == 1) {
                var2.getJumpControl().setActive();
            }
        }

        if (!var1.abilities.creativeMode && this.speed >= this.maxVelocity * 0.5F && this.mob.getRandom().nextFloat() < 0.006F && !this.moving) {
            ItemStack var25 = var1.getDisplayItemInHand();
            if (var25 != null && var25.id == Item.CARROT_ON_A_STICK.id) {
                var25.takeDamageAndBreak(1, var1);
                if (var25.size == 0) {
                    ItemStack var26 = new ItemStack(Item.FISHING_ROD);
                    var26.setNbt(var25.nbt);
                    var1.inventory.items[var1.inventory.selectedSlot] = var26;
                }
            }
        }

        this.mob.moveRelative(0.0F, var7);
    }

    private boolean canStepOnto(int var1) {
        return Block.BY_ID[var1] != null && (Block.BY_ID[var1].getRenderType() == 10 || Block.BY_ID[var1] instanceof SlabBlock);
    }

    public boolean isMoving() {
        return this.moving;
    }

    public void startMoving() {
        this.moving = true;
        this.movingTicks = 0;
        this.maxMovingTicks = this.mob.getRandom().nextInt(841) + 140;
    }

    public boolean canStartMoving() {
        return !this.isMoving() && this.speed > this.maxVelocity * 0.3F;
    }
}

