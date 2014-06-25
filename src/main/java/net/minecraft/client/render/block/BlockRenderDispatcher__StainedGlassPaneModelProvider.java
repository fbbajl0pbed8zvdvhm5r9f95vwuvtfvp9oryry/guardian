package net.minecraft.client.render.block;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.PaneBlock;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.item.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
class BlockRenderDispatcher__StainedGlassPaneModelProvider extends BlockRenderDispatcher__BuiltInBlockModelProvider {
    public BlockRenderDispatcher__StainedGlassPaneModelProvider(Block var1) {
        super(null);
        ArrayList var2 = Lists.newArrayList();
        var2.add("none");
        var2.add("w");
        var2.add("e");
        var2.add("ew");
        var2.add("s");
        var2.add("sw");
        var2.add("es");
        var2.add("sew");
        var2.add("n");
        var2.add("nw");
        var2.add("ne");
        var2.add("new");
        var2.add("ns");
        var2.add("swn");
        var2.add("nse");
        var2.add("nsew");

        for (DyeColor var6 : DyeColor.values()) {
            for (String var8 : var2) {
                this.models.add(new ModelIdentifier(var6.getKey() + "_stained_glass_pane", var8));
            }
        }
    }

    @Override
    public ModelIdentifier provide(WorldView var1, BlockPos var2) {
        Block var3 = var1.getBlock(var2);
        int var4 = var1.getBlockMetadata(var2) << 4;
        if (var3 instanceof PaneBlock) {
            PaneBlock var5 = (PaneBlock)var3;
            var4 |= var5.shouldConnectTo(var1.getBlock(var2.north())) ? 8 : 0;
            var4 |= var5.shouldConnectTo(var1.getBlock(var2.south())) ? 4 : 0;
            var4 |= var5.shouldConnectTo(var1.getBlock(var2.east())) ? 2 : 0;
            var4 |= var5.shouldConnectTo(var1.getBlock(var2.west())) ? 1 : 0;
        }

        return (ModelIdentifier)this.models.get(var4);
    }

    @Override
    public ModelIdentifier provide(int var1) {
        return (ModelIdentifier)this.models.get(var1 * 16);
    }
}

