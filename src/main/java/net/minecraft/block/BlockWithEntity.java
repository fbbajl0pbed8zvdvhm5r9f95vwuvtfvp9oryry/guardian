package net.minecraft.block;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public abstract class BlockWithEntity extends Block implements BlockEntityProvider {
    protected BlockWithEntity(Material var1) {
        this(var1, var1.getColor());
    }

    protected BlockWithEntity(Material var1, MaterialColor var2) {
        super(var1, var2);
        this.blockEntity = true;
    }

    protected boolean isAdjacentToCactus(World var1, BlockPos var2, Direction var3) {
        return var1.getBlockState(var2.offset(var3)).getBlock().getMaterial() == Material.CACTUS;
    }

    protected boolean isAdjacentToCactus(World var1, BlockPos var2) {
        return this.isAdjacentToCactus(var1, var2, Direction.NORTH)
            || this.isAdjacentToCactus(var1, var2, Direction.SOUTH)
            || this.isAdjacentToCactus(var1, var2, Direction.WEST)
            || this.isAdjacentToCactus(var1, var2, Direction.EAST);
    }

    @Override
    public int getBlockType() {
        return -1;
    }

    @Override
    public void onBreaking(World var1, BlockPos var2, BlockState var3) {
        super.onBreaking(var1, var2, var3);
        var1.removeBlockEntity(var2);
    }

    @Override
    public boolean onEvent(World var1, BlockPos var2, BlockState var3, int var4, int var5) {
        super.onEvent(var1, var2, var3, var4, var5);
        BlockEntity var6 = var1.getBlockEntity(var2);
        return var6 == null ? false : var6.onBlockAction(var4, var5);
    }
}

