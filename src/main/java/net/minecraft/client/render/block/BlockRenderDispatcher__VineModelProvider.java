package net.minecraft.client.render.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.model.BlockModelProvider;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
class BlockRenderDispatcher__VineModelProvider implements BlockModelProvider {
    private final List models = Lists.newArrayList();

    public BlockRenderDispatcher__VineModelProvider() {
        String var1 = Block.REGISTRY.getKey(Blocks.VINE);

        for (String var3 : Blocks.VINE.getModelVariants()) {
            this.models.add(new ModelIdentifier(var1, var3));
        }
    }

    @Override
    public ModelIdentifier provide(WorldView var1, BlockPos var2) {
        int var3 = (var1.getBlock(var2.up()).blocksAmbientLight() ? 16 : 0) | var1.getBlockMetadata(var2);
        return (ModelIdentifier)this.models.get(Math.max(var3 - 1, 0));
    }
}

