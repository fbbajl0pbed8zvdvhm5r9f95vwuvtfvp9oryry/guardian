package net.minecraft.client.render.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.DoublePlantBlock;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.model.BlockModelProvider;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
class BlockRenderDispatcher__DoublePlantModelProvider implements BlockModelProvider {
    private final List models = Lists.newArrayList();

    public BlockRenderDispatcher__DoublePlantModelProvider() {
        this.models.add(new ModelIdentifier("double_plant", "sunflower_bottom"));
        this.models.add(new ModelIdentifier("double_plant", "syringa_bottom"));
        this.models.add(new ModelIdentifier("double_plant", "grass_bottom"));
        this.models.add(new ModelIdentifier("double_plant", "fern_bottom"));
        this.models.add(new ModelIdentifier("double_plant", "rose_bottom"));
        this.models.add(new ModelIdentifier("double_plant", "paeonia_bottom"));
        this.models.add(new ModelIdentifier("double_plant", "sunflower_top"));
        this.models.add(new ModelIdentifier("double_plant", "syringa_top"));
        this.models.add(new ModelIdentifier("double_plant", "grass_top"));
        this.models.add(new ModelIdentifier("double_plant", "fern_top"));
        this.models.add(new ModelIdentifier("double_plant", "rose_top"));
        this.models.add(new ModelIdentifier("double_plant", "paeonia_top"));
    }

    @Override
    public ModelIdentifier provide(WorldView var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        int var4 = 0;
        if (DoublePlantBlock.isBottomHalf(var3)) {
            var4 += 6 + var1.getBlockMetadata(var2.down()) & 7;
        } else {
            var4 += var3 & 7;
        }

        return (ModelIdentifier)this.models.get(var4);
    }
}

