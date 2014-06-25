package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.DoublePlantBlock;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
class BlockRenderDispatcher__DoublePlantModelProvider extends BlockRenderDispatcher__BuiltInBlockModelProvider {
    public BlockRenderDispatcher__DoublePlantModelProvider() {
        super(null);
        this.models.add(new ModelIdentifier("sunflower", "bottom"));
        this.models.add(new ModelIdentifier("syringa", "bottom"));
        this.models.add(new ModelIdentifier("double_grass", "bottom"));
        this.models.add(new ModelIdentifier("double_fern", "bottom"));
        this.models.add(new ModelIdentifier("double_rose", "bottom"));
        this.models.add(new ModelIdentifier("paeonia", "bottom"));
        this.models.add(new ModelIdentifier("sunflower", "top"));
        this.models.add(new ModelIdentifier("syringa", "top"));
        this.models.add(new ModelIdentifier("double_grass", "top"));
        this.models.add(new ModelIdentifier("double_fern", "top"));
        this.models.add(new ModelIdentifier("double_rose", "top"));
        this.models.add(new ModelIdentifier("paeonia", "top"));
    }

    @Override
    public ModelIdentifier provide(WorldView var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        int var4 = 0;
        if (DoublePlantBlock.isBottomHalf(var3)) {
            var4 = var1.getBlockMetadata(var2.down()) & 7;
            var4 += 6;
        } else {
            var4 += var3 & 7;
        }

        return (ModelIdentifier)this.models.get(var4);
    }
}

