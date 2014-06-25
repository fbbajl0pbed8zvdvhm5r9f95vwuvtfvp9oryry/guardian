package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.RepeaterBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
class BlockRenderDispatcher__DiodeModelProvider extends BlockRenderDispatcher__BuiltInBlockModelProvider {
    public BlockRenderDispatcher__DiodeModelProvider(Block var1) {
        super(null);
        String var2 = Block.REGISTRY.getKey(var1);

        for (String var4 : var1.getModelVariants(null)) {
            this.models.add(new ModelIdentifier(var2, var4));
        }
    }

    @Override
    public ModelIdentifier provide(WorldView var1, BlockPos var2) {
        RepeaterBlock var3 = (RepeaterBlock)var1.getBlock(var2);
        BlockState var4 = var1.getBlockState(var2);
        int var5 = var3.getMetadataFromState(var4);
        return (ModelIdentifier)this.models.get((var3.isLocked(var1, var2, var4) ? 16 : 0) | var5);
    }
}

