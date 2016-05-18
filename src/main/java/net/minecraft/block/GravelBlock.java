package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

public class GravelBlock extends FallingBlock {
    @Nullable
    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        if (i > 3) {
            i = 3;
        }

        return random.nextInt(10 - i * 3) == 0 ? Items.FLINT : Item.byBlock(this);
    }

    @Override
    public MapColor getMapColor(BlockState blockState) {
        return MapColor.STONE;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getParticleColor(BlockState blockState) {
        return -8356741;
    }
}

