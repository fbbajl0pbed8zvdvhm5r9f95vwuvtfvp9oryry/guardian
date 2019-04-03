package net.minecraft.item;

import javax.annotation.Nullable;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class ItemUseContext {
    protected final PlayerEntity player;
    protected final InteractionHand f_95126607;
    protected final BlockHitResult f_45692984;
    protected final World world;
    protected final ItemStack item;

    public ItemUseContext(PlayerEntity playerEntity, InteractionHand interactionHand, BlockHitResult blockHitResult) {
        this(playerEntity.world, playerEntity, interactionHand, playerEntity.getItemInHand(interactionHand), blockHitResult);
    }

    protected ItemUseContext(
        World world, @Nullable PlayerEntity playerEntity, InteractionHand interactionHand, ItemStack itemStack, BlockHitResult blockHitResult
    ) {
        this.player = playerEntity;
        this.f_95126607 = interactionHand;
        this.f_45692984 = blockHitResult;
        this.item = itemStack;
        this.world = world;
    }

    public BlockPos getPos() {
        return this.f_45692984.getPos();
    }

    public Direction getFace() {
        return this.f_45692984.getFace();
    }

    public Vec3d m_97766456() {
        return this.f_45692984.getFacePos();
    }

    public boolean m_56223526() {
        return this.f_45692984.isInside();
    }

    public ItemStack getItem() {
        return this.item;
    }

    @Nullable
    public PlayerEntity getPlayer() {
        return this.player;
    }

    public InteractionHand m_48447171() {
        return this.f_95126607;
    }

    public World getWorld() {
        return this.world;
    }

    public Direction getFacing() {
        return this.player == null ? Direction.NORTH : this.player.getHorizontalFacing();
    }

    public boolean isSneaking() {
        return this.player != null && this.player.isSneaking();
    }

    public float getRotation() {
        return this.player == null ? 0.0F : this.player.yaw;
    }
}

