package net.minecraft.item;

import javax.annotation.Nullable;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class BlockPlaceContext extends ItemUseContext {
    private final BlockPos offsetPos;
    protected boolean replace = true;

    public BlockPlaceContext(ItemUseContext itemUseContext) {
        this(
            itemUseContext.getWorld(),
            itemUseContext.getPlayer(),
            itemUseContext.getItem(),
            itemUseContext.getPos(),
            itemUseContext.getFace(),
            itemUseContext.getFaceX(),
            itemUseContext.getFaceY(),
            itemUseContext.getFaceZ()
        );
    }

    protected BlockPlaceContext(
        World world, @Nullable PlayerEntity playerEntity, ItemStack itemStack, BlockPos blockPos, Direction direction, float f, float g, float h
    ) {
        super(world, playerEntity, itemStack, blockPos, direction, f, g, h);
        this.offsetPos = this.pos.offset(this.face);
        this.replace = this.getWorld().getBlockState(this.pos).canBeReplaced(this);
    }

    private BlockPlaceContext(BlockPlaceContext blockPlaceContext, BlockPos blockPos, Direction direction) {
        super(
            blockPlaceContext.getWorld(),
            blockPlaceContext.getPlayer(),
            blockPlaceContext.getItem(),
            blockPos.offset(direction.getOpposite()),
            direction,
            blockPlaceContext.getFaceX(),
            blockPlaceContext.getFaceY(),
            blockPlaceContext.getFaceZ()
        );
        this.offsetPos = blockPos;
        this.replace = false;
    }

    public static BlockPlaceContext m_93300922(BlockPlaceContext blockPlaceContext, BlockPos.Mutable mutable, Direction direction) {
        return new BlockPlaceContext(blockPlaceContext, mutable, direction);
    }

    @Override
    public BlockPos getPos() {
        return this.replace ? this.pos : this.offsetPos;
    }

    public boolean canPlace() {
        return this.replace || this.getWorld().getBlockState(this.getPos()).canBeReplaced(this);
    }

    public boolean canReplace() {
        return this.replace;
    }

    public Direction getNearestLookingDirection() {
        return Direction.getFacingOrder(this.player)[0];
    }

    public Direction[] getNearestLookingDirections() {
        Direction[] directions = Direction.getFacingOrder(this.player);
        if (this.replace) {
            return directions;
        }

        int i = 0;

        while (i < directions.length && directions[i] != this.face.getOpposite()) {
            i++;
        }

        if (i > 0) {
            System.arraycopy(directions, 0, directions, 1, i);
            directions[0] = this.face.getOpposite();
        }

        return directions;
    }
}

