package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

public class GravelBlock extends FallingBlock {
    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        if (i > 3) {
            i = 3;
        }

        return random.nextInt(10 - i * 3) == 0 ? Items.FLINT : super.getDropItem(blockState, random, i);
    }

    @Override
    public MapColor getMapColor(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return MapColor.STONE;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getParticleColor(BlockState blockState) {
        return -8356741;
    }
}

