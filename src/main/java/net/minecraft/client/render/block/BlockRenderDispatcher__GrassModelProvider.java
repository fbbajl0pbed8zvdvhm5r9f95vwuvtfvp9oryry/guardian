package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
class BlockRenderDispatcher__GrassModelProvider extends BlockRenderDispatcher__BuiltInBlockModelProvider {
    public BlockRenderDispatcher__GrassModelProvider() {
        this.models.add(new ModelIdentifier("grass", "normal"));
        this.models.add(new ModelIdentifier("grass", "snowed"));
    }

    @Override
    public ModelIdentifier provide(WorldView var1, BlockPos var2) {
        Material var3 = var1.getBlock(var2.up()).getMaterial();
        return var3 != Material.SNOW_LAYER && var3 != Material.SNOW ? (ModelIdentifier)this.models.get(0) : (ModelIdentifier)this.models.get(1);
    }
}

