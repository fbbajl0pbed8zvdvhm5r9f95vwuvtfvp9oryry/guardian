package net.minecraft.item;

import javax.annotation.Nullable;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class ItemUseContext {
    protected final PlayerEntity player;
    protected final float faceX;
    protected final float faceY;
    protected final float faceZ;
    protected final Direction face;
    protected final World world;
    protected final ItemStack item;
    protected final BlockPos pos;

    public ItemUseContext(PlayerEntity playerEntity, ItemStack itemStack, BlockPos blockPos, Direction direction, float f, float g, float h) {
        this(playerEntity.world, playerEntity, itemStack, blockPos, direction, f, g, h);
    }

    protected ItemUseContext(
        World world, @Nullable PlayerEntity playerEntity, ItemStack itemStack, BlockPos blockPos, Direction direction, float f, float g, float h
    ) {
        this.player = playerEntity;
        this.face = direction;
        this.faceX = f;
        this.faceY = g;
        this.faceZ = h;
        this.pos = blockPos;
        this.item = itemStack;
        this.world = world;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public ItemStack getItem() {
        return this.item;
    }

    @Nullable
    public PlayerEntity getPlayer() {
        return this.player;
    }

    public World getWorld() {
        return this.world;
    }

    public Direction getFace() {
        return this.face;
    }

    public float getFaceX() {
        return this.faceX;
    }

    public float getFaceY() {
        return this.faceY;
    }

    public float getFaceZ() {
        return this.faceZ;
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

