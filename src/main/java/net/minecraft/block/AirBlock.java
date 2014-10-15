package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class AirBlock extends Block {
    protected AirBlock() {
        super(Material.AIR);
    }

    @Override
    public int getRenderType() {
        return -1;
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2, BlockState var3) {
        return null;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean canRayTrace(BlockState var1, boolean var2) {
        return false;
    }

    @Override
    public void dropItems(World var1, BlockPos var2, BlockState var3, float var4, int var5) {
    }

    @Override
    public boolean canBeReplaced(World var1, BlockPos var2) {
        return true;
    }
}

