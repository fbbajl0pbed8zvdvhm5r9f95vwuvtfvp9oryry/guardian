package net.minecraft.client.render.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.StemBlock;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.model.BlockModelProvider;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
class BlockRenderDispatcher__StemModelProvider implements BlockModelProvider {
    private final List models = Lists.newArrayList();

    public BlockRenderDispatcher__StemModelProvider(Block var1) {
        this.models.add(new ModelIdentifier(Block.REGISTRY.getKey(var1), "growth0"));
        this.models.add(new ModelIdentifier(Block.REGISTRY.getKey(var1), "growth1"));
        this.models.add(new ModelIdentifier(Block.REGISTRY.getKey(var1), "growth2"));
        this.models.add(new ModelIdentifier(Block.REGISTRY.getKey(var1), "growth3"));
        this.models.add(new ModelIdentifier(Block.REGISTRY.getKey(var1), "growth4"));
        this.models.add(new ModelIdentifier(Block.REGISTRY.getKey(var1), "growth5"));
        this.models.add(new ModelIdentifier(Block.REGISTRY.getKey(var1), "growth6"));
        this.models.add(new ModelIdentifier(Block.REGISTRY.getKey(var1), "growth7"));
        this.models.add(new ModelIdentifier(Block.REGISTRY.getKey(var1), "fruit_west"));
        this.models.add(new ModelIdentifier(Block.REGISTRY.getKey(var1), "fruit_east"));
        this.models.add(new ModelIdentifier(Block.REGISTRY.getKey(var1), "fruit_north"));
        this.models.add(new ModelIdentifier(Block.REGISTRY.getKey(var1), "fruit_south"));
    }

    @Override
    public ModelIdentifier provide(WorldView var1, BlockPos var2) {
        StemBlock var3 = (StemBlock)var1.getBlock(var2);
        int var4 = var3.getConnectDirection(var1, var2);
        return var4 == 0 ? (ModelIdentifier)this.models.get(var1.getBlockMetadata(var2)) : (ModelIdentifier)this.models.get(7 + var4);
    }
}

