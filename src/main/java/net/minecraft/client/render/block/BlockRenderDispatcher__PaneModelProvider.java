package net.minecraft.client.render.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.PaneBlock;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.model.BlockModelProvider;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
class BlockRenderDispatcher__PaneModelProvider implements BlockModelProvider {
    private final List models = Lists.newArrayList();

    public BlockRenderDispatcher__PaneModelProvider(Block var1) {
        String var2 = Block.REGISTRY.getKey(var1);
        this.models.add(new ModelIdentifier(var2, "none"));
        this.models.add(new ModelIdentifier(var2, "w"));
        this.models.add(new ModelIdentifier(var2, "e"));
        this.models.add(new ModelIdentifier(var2, "ew"));
        this.models.add(new ModelIdentifier(var2, "s"));
        this.models.add(new ModelIdentifier(var2, "sw"));
        this.models.add(new ModelIdentifier(var2, "es"));
        this.models.add(new ModelIdentifier(var2, "sew"));
        this.models.add(new ModelIdentifier(var2, "n"));
        this.models.add(new ModelIdentifier(var2, "nw"));
        this.models.add(new ModelIdentifier(var2, "ne"));
        this.models.add(new ModelIdentifier(var2, "new"));
        this.models.add(new ModelIdentifier(var2, "ns"));
        this.models.add(new ModelIdentifier(var2, "swn"));
        this.models.add(new ModelIdentifier(var2, "nse"));
        this.models.add(new ModelIdentifier(var2, "nsew"));
    }

    @Override
    public ModelIdentifier provide(WorldView var1, BlockPos var2) {
        Block var3 = var1.getBlock(var2);
        int var4 = 0;
        if (var3 instanceof PaneBlock) {
            PaneBlock var5 = (PaneBlock)var3;
            int var6 = var5.shouldConnectTo(var1.getBlock(var2.north())) ? 8 : 0;
            int var7 = var5.shouldConnectTo(var1.getBlock(var2.south())) ? 4 : 0;
            int var8 = var5.shouldConnectTo(var1.getBlock(var2.east())) ? 2 : 0;
            int var9 = var5.shouldConnectTo(var1.getBlock(var2.west())) ? 1 : 0;
            var4 = var6 | var7 | var8 | var9;
        }

        return (ModelIdentifier)this.models.get(var4);
    }
}

