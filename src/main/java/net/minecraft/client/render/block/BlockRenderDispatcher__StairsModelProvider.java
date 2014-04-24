package net.minecraft.client.render.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.StairsBlock;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.model.BlockModelProvider;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
class BlockRenderDispatcher__StairsModelProvider implements BlockModelProvider {
    private final List models = Lists.newArrayList();
    private final StairsBlock block;

    public BlockRenderDispatcher__StairsModelProvider(Block var1) {
        this.block = (StairsBlock)var1;
        String var2 = Block.REGISTRY.getKey(var1);
        this.models.add(new ModelIdentifier(var2, "east"));
        this.models.add(new ModelIdentifier(var2, "west"));
        this.models.add(new ModelIdentifier(var2, "south"));
        this.models.add(new ModelIdentifier(var2, "north"));
        this.models.add(new ModelIdentifier(var2, "outer_corner_east"));
        this.models.add(new ModelIdentifier(var2, "outer_corner_west"));
        this.models.add(new ModelIdentifier(var2, "outer_corner_south"));
        this.models.add(new ModelIdentifier(var2, "outer_corner_north"));
        this.models.add(new ModelIdentifier(var2, "outer_corner_alt_east"));
        this.models.add(new ModelIdentifier(var2, "outer_corner_alt_west"));
        this.models.add(new ModelIdentifier(var2, "outer_corner_alt_south"));
        this.models.add(new ModelIdentifier(var2, "outer_corner_alt_north"));
        this.models.add(new ModelIdentifier(var2, "inner_corner_east"));
        this.models.add(new ModelIdentifier(var2, "inner_corner_west"));
        this.models.add(new ModelIdentifier(var2, "inner_corner_south"));
        this.models.add(new ModelIdentifier(var2, "inner_corner_north"));
        this.models.add(new ModelIdentifier(var2, "inner_corner_alt_east"));
        this.models.add(new ModelIdentifier(var2, "inner_corner_alt_west"));
        this.models.add(new ModelIdentifier(var2, "inner_corner_alt_south"));
        this.models.add(new ModelIdentifier(var2, "inner_corner_alt_north"));
        this.models.add(new ModelIdentifier(var2, "upper_east"));
        this.models.add(new ModelIdentifier(var2, "upper_west"));
        this.models.add(new ModelIdentifier(var2, "upper_south"));
        this.models.add(new ModelIdentifier(var2, "upper_north"));
        this.models.add(new ModelIdentifier(var2, "outer_corner_upper_east"));
        this.models.add(new ModelIdentifier(var2, "outer_corner_upper_west"));
        this.models.add(new ModelIdentifier(var2, "outer_corner_upper_south"));
        this.models.add(new ModelIdentifier(var2, "outer_corner_upper_north"));
        this.models.add(new ModelIdentifier(var2, "outer_corner_alt_upper_east"));
        this.models.add(new ModelIdentifier(var2, "outer_corner_alt_upper_west"));
        this.models.add(new ModelIdentifier(var2, "outer_corner_alt_upper_south"));
        this.models.add(new ModelIdentifier(var2, "outer_corner_alt_upper_north"));
        this.models.add(new ModelIdentifier(var2, "inner_corner_upper_east"));
        this.models.add(new ModelIdentifier(var2, "inner_corner_upper_west"));
        this.models.add(new ModelIdentifier(var2, "inner_corner_upper_south"));
        this.models.add(new ModelIdentifier(var2, "inner_corner_upper_north"));
        this.models.add(new ModelIdentifier(var2, "inner_corner_alt_upper_east"));
        this.models.add(new ModelIdentifier(var2, "inner_corner_alt_upper_west"));
        this.models.add(new ModelIdentifier(var2, "inner_corner_alt_upper_south"));
        this.models.add(new ModelIdentifier(var2, "inner_corner_alt_upper_north"));
    }

    @Override
    public ModelIdentifier provide(WorldView var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2) & 7;
        int var4 = var3 & 3;
        if ((var3 & 4) != 0) {
            var4 += 20;
        }

        boolean var5 = this.block.isInnerStair(var1, var2);
        if (var5) {
            switch (this.block.getMetadataForInnerStair(var1, var2)) {
                case 0:
                default:
                    break;
                case 1:
                    var4 += 12;
                    break;
                case 2:
                    var4 += 16;
            }
        } else {
            switch (this.block.getMetadataForOuterStair(var1, var2)) {
                case 0:
                default:
                    break;
                case 1:
                    var4 += 4;
                    break;
                case 2:
                    var4 += 8;
            }
        }

        return (ModelIdentifier)this.models.get(var4);
    }
}

