package net.minecraft.client.render.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.WallBlock;
import net.minecraft.block.WallBlock__Variant;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.model.BlockModelProvider;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
class BlockRenderDispatcher__WallModelProvider implements BlockModelProvider {
    private final List models = Lists.newArrayList();

    public BlockRenderDispatcher__WallModelProvider() {
        String var1 = Block.REGISTRY.getKey(Blocks.COBBLESTONE_WALL);
        this.models.add(new ModelIdentifier(var1, "none"));
        this.models.add(new ModelIdentifier(var1, "w"));
        this.models.add(new ModelIdentifier(var1, "e"));
        this.models.add(new ModelIdentifier(var1, "ew"));
        this.models.add(new ModelIdentifier(var1, "s"));
        this.models.add(new ModelIdentifier(var1, "sw"));
        this.models.add(new ModelIdentifier(var1, "es"));
        this.models.add(new ModelIdentifier(var1, "sew"));
        this.models.add(new ModelIdentifier(var1, "n"));
        this.models.add(new ModelIdentifier(var1, "nw"));
        this.models.add(new ModelIdentifier(var1, "ne"));
        this.models.add(new ModelIdentifier(var1, "new"));
        this.models.add(new ModelIdentifier(var1, "ns"));
        this.models.add(new ModelIdentifier(var1, "swn"));
        this.models.add(new ModelIdentifier(var1, "nse"));
        this.models.add(new ModelIdentifier(var1, "nsew"));
        this.models.add(new ModelIdentifier(var1, "none"));
        this.models.add(new ModelIdentifier(var1, "mossy_w"));
        this.models.add(new ModelIdentifier(var1, "mossy_e"));
        this.models.add(new ModelIdentifier(var1, "mossy_ew"));
        this.models.add(new ModelIdentifier(var1, "mossy_s"));
        this.models.add(new ModelIdentifier(var1, "mossy_sw"));
        this.models.add(new ModelIdentifier(var1, "mossy_es"));
        this.models.add(new ModelIdentifier(var1, "mossy_sew"));
        this.models.add(new ModelIdentifier(var1, "mossy_n"));
        this.models.add(new ModelIdentifier(var1, "mossy_nw"));
        this.models.add(new ModelIdentifier(var1, "mossy_ne"));
        this.models.add(new ModelIdentifier(var1, "mossy_new"));
        this.models.add(new ModelIdentifier(var1, "mossy_ns"));
        this.models.add(new ModelIdentifier(var1, "mossy_swn"));
        this.models.add(new ModelIdentifier(var1, "mossy_nse"));
        this.models.add(new ModelIdentifier(var1, "mossy_nsew"));
        this.models.addAll(this.models);
        this.models.set(44, new ModelIdentifier(var1, "above_ns"));
        this.models.set(35, new ModelIdentifier(var1, "above_ew"));
        this.models.set(60, new ModelIdentifier(var1, "above_mossy_ns"));
        this.models.set(51, new ModelIdentifier(var1, "above_mossy_ew"));
    }

    @Override
    public ModelIdentifier provide(WorldView var1, BlockPos var2) {
        Block var3 = var1.getBlock(var2);
        int var4 = 0;
        if (var3 instanceof WallBlock) {
            WallBlock var5 = (WallBlock)var3;
            int var6 = var1.isAir(var2.up()) ? 0 : 32;
            int var7 = var5.shouldConnectTo(var1, var2.north()) ? 8 : 0;
            int var8 = var5.shouldConnectTo(var1, var2.south()) ? 4 : 0;
            int var9 = var5.shouldConnectTo(var1, var2.east()) ? 2 : 0;
            int var10 = var5.shouldConnectTo(var1, var2.west()) ? 1 : 0;
            int var11 = WallBlock__Variant.byId(var1.getBlockMetadata(var2)) == WallBlock__Variant.MOSSY ? 16 : 0;
            var4 = var6 | var11 | var7 | var8 | var9 | var10;
        }

        return (ModelIdentifier)this.models.get(var4);
    }
}

