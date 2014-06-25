package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.model.BlockModelProvider;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
class BlockRenderDispatcher__22076142 implements BlockModelProvider {
    BlockRenderDispatcher__22076142(BlockRenderDispatcher var1) {
        this.f_06005004 = var1;
    }

    @Override
    public ModelIdentifier provide(WorldView var1, BlockPos var2) {
        Material var3 = var1.getBlock(var2.up()).getMaterial();
        return var3 != Material.SNOW_LAYER && var3 != Material.SNOW ? this.provide(var1.getBlockMetadata(var2)) : new ModelIdentifier("mycelium", "snowed");
    }

    @Override
    public ModelIdentifier provide(int var1) {
        return new ModelIdentifier("mycelium");
    }
}

