package net.minecraft.entity.ai.goal;

import net.minecraft.block.Block;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.ai.pathing.PathBlockingType;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.InteractionHand;

public class PlayerControlGoal extends Goal {
    private final MobEntity mob;
    private final float maxVelocity;
    private float speed;
    private boolean moving;
    private int movingTicks;
    private int maxMovingTicks;

    public PlayerControlGoal(MobEntity mobEntity, float f) {
        this.mob = mobEntity;
        this.maxVelocity = f;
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
        return this.mob.isAlive()
            && this.mob.hasPassengers()
            && !this.mob.getPassengers().isEmpty()
            && this.mob.getPassengers().get(0) instanceof PlayerEntity
            && (this.moving || this.mob.canBeControlledByRider());
    }

    @Override
    public void tick() {
        PlayerEntity playerEntity = (PlayerEntity)this.mob.getPassengers().get(0);
        PathFinderMobEntity pathFinderMobEntity = (PathFinderMobEntity)this.mob;
        float f = MathHelper.wrapDegrees(playerEntity.yaw - this.mob.yaw) * 0.5F;
        if (f > 5.0F) {
            f = 5.0F;
        }

        if (f < -5.0F) {
            f = -5.0F;
        }

        this.mob.yaw = MathHelper.wrapDegrees(this.mob.yaw + f);
        if (this.speed < this.maxVelocity) {
            this.speed = this.speed + (this.maxVelocity - this.speed) * 0.01F;
        }

        if (this.speed > this.maxVelocity) {
            this.speed = this.maxVelocity;
        }

        int i = MathHelper.floor(this.mob.x);
        int j = MathHelper.floor(this.mob.y);
        int k = MathHelper.floor(this.mob.z);
        float g = this.speed;
        if (this.moving) {
            if (this.movingTicks++ > this.maxMovingTicks) {
                this.moving = false;
            }

            g += g * 1.15F * MathHelper.sin((float)this.movingTicks / this.maxMovingTicks * (float) Math.PI);
        }

        float h = 0.91F;
        if (this.mob.onGround) {
            h = this.mob.world.getBlockState(new BlockPos(MathHelper.floor(i), MathHelper.floor(j) - 1, MathHelper.floor(k))).getBlock().slipperiness * 0.91F;
        }

        float l = 0.16277136F / (h * h * h);
        float m = MathHelper.sin(pathFinderMobEntity.yaw * (float) (Math.PI / 180.0));
        float n = MathHelper.cos(pathFinderMobEntity.yaw * (float) (Math.PI / 180.0));
        float o = pathFinderMobEntity.getSpeed() * l;
        float p = Math.max(g, 1.0F);
        p = o / p;
        float q = g * p;
        float r = -(q * m);
        float s = q * n;
        if (MathHelper.abs(r) > MathHelper.abs(s)) {
            if (r < 0.0F) {
                r -= this.mob.width / 2.0F;
            }

            if (r > 0.0F) {
                r += this.mob.width / 2.0F;
            }

            s = 0.0F;
        } else {
            r = 0.0F;
            if (s < 0.0F) {
                s -= this.mob.width / 2.0F;
            }

            if (s > 0.0F) {
                s += this.mob.width / 2.0F;
            }
        }

        int t = MathHelper.floor(this.mob.x + r);
        int u = MathHelper.floor(this.mob.z + s);
        int v = MathHelper.floor(this.mob.width + 1.0F);
        int w = MathHelper.floor(this.mob.height + playerEntity.height + 1.0F);
        int x = MathHelper.floor(this.mob.width + 1.0F);
        if (i != t || k != u) {
            BlockState blockState = this.mob.world.getBlockState(new BlockPos(i, j, k));
            boolean bl = !this.canStepOnto(blockState.getBlock())
                && (blockState.getMaterial() != Material.AIR || !this.canStepOnto(this.mob.world.getBlockState(new BlockPos(i, j - 1, k)).getBlock()));
            if (bl
                && PathBlockingType.BLOCKED == this.mob.getNavigation().m_26953206().getBlockingType(this.mob.world, t, j, u, this.mob, v, w, x, false, true)
                && PathBlockingType.OPEN == this.mob.getNavigation().m_26953206().getBlockingType(this.mob.world, i, j + 1, k, this.mob, v, w, x, false, true)
                && PathBlockingType.OPEN == this.mob.getNavigation().m_26953206().getBlockingType(this.mob.world, t, j + 1, u, this.mob, v, w, x, false, true)) {
                pathFinderMobEntity.getJumpControl().setActive();
            }
        }

        if (!playerEntity.abilities.creativeMode && this.speed >= this.maxVelocity * 0.5F && this.mob.getRandom().nextFloat() < 0.006F && !this.moving) {
            InteractionHand interactionHand = this.m_86713559(playerEntity);
            if (interactionHand != null) {
                ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
                if (itemStack != null && itemStack.getItem() == Items.CARROT_ON_A_STICK) {
                    itemStack.takeDamageAndBreak(1, playerEntity);
                    if (itemStack.size == 0) {
                        ItemStack itemStack2 = new ItemStack(Items.FISHING_ROD);
                        itemStack2.setNbt(itemStack.getNbt());
                        playerEntity.setItemInHand(interactionHand, itemStack2);
                    }
                }
            }
        }

        this.mob.moveRelative(0.0F, g);
    }

    protected InteractionHand m_86713559(PlayerEntity playerEntity) {
        for (InteractionHand interactionHand : InteractionHand.values()) {
            ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
            if (itemStack != null && itemStack.getItem() == Items.CARROT_ON_A_STICK) {
                return interactionHand;
            }
        }

        return null;
    }

    private boolean canStepOnto(Block block) {
        return block instanceof StairsBlock || block instanceof SlabBlock;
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

