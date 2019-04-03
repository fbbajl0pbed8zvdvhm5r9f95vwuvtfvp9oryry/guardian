package net.minecraft.unmapped;

import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class ShulkerBoxPlaceContext extends BlockPlaceContext {
    private final Direction facing;

    public ShulkerBoxPlaceContext(World world, BlockPos blockPos, Direction direction, ItemStack itemStack, Direction direction2) {
        super(
            world,
            null,
            InteractionHand.MAIN_HAND,
            itemStack,
            new BlockHitResult(new Vec3d(blockPos.getX() + 0.5, blockPos.getY(), blockPos.getZ() + 0.5), direction2, blockPos, false)
        );
        this.facing = direction;
    }

    @Override
    public BlockPos getPos() {
        return this.f_45692984.getPos();
    }

    @Override
    public boolean canPlace() {
        return this.world.getBlockState(this.f_45692984.getPos()).canBeReplaced(this);
    }

    @Override
    public boolean canReplace() {
        return this.canPlace();
    }

    @Override
    public Direction getNearestLookingDirection() {
        return Direction.DOWN;
    }

    @Override
    public Direction[] getNearestLookingDirections() {
        switch (this.facing) {
            case DOWN:
            default:
                return new Direction[]{Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP};
            case UP:
                return new Direction[]{Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
            case NORTH:
                return new Direction[]{Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.WEST, Direction.UP, Direction.SOUTH};
            case SOUTH:
                return new Direction[]{Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.UP, Direction.NORTH};
            case WEST:
                return new Direction[]{Direction.DOWN, Direction.WEST, Direction.SOUTH, Direction.UP, Direction.NORTH, Direction.EAST};
            case EAST:
                return new Direction[]{Direction.DOWN, Direction.EAST, Direction.SOUTH, Direction.UP, Direction.NORTH, Direction.WEST};
        }
    }

    @Override
    public Direction getFacing() {
        return this.facing.getAxis() == Direction.Axis.Y ? Direction.NORTH : this.facing;
    }

    @Override
    public boolean isSneaking() {
        return false;
    }

    @Override
    public float getRotation() {
        return this.facing.getIdHorizontal() * 90;
    }
}

