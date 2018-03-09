package net.minecraft.fluid;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.world.WorldAccess;

public class EmptyFluid implements Fluid {
    @Override
    public FluidState createState(int i, boolean bl, boolean bl2) {
        return FluidState.EMPTY;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.SOLID;
    }

    @Override
    public Item asItem() {
        return Items.AIR;
    }

    @Override
    public int m_04813085(WorldAccess worldAccess) {
        return 0;
    }

    @Override
    public BlockState getLegacyBlockState(FluidState fluidState) {
        return Blocks.AIR.defaultState();
    }

    @Override
    public int m_11029529(WorldAccess worldAccess) {
        return 0;
    }

    @Override
    public int getTickRate(WorldAccess worldAccess) {
        return 0;
    }

    @Override
    public boolean canBeReplaced(Fluid fluid) {
        return true;
    }
}

