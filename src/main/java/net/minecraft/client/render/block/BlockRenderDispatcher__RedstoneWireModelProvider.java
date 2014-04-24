package net.minecraft.client.render.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.RedstoneWireBlock;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.model.BlockModelProvider;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
class BlockRenderDispatcher__RedstoneWireModelProvider implements BlockModelProvider {
    private final List models = Lists.newArrayList();

    public BlockRenderDispatcher__RedstoneWireModelProvider() {
        this.models.add(new ModelIdentifier("redstone_wire", "none"));
        this.models.add(new ModelIdentifier("redstone_wire", "n"));
        this.models.add(new ModelIdentifier("redstone_wire", "un"));
        this.models.add(new ModelIdentifier("redstone_wire", "s"));
        this.models.add(new ModelIdentifier("redstone_wire", "ns"));
        this.models.add(new ModelIdentifier("redstone_wire", "uns"));
        this.models.add(new ModelIdentifier("redstone_wire", "us"));
        this.models.add(new ModelIdentifier("redstone_wire", "nus"));
        this.models.add(new ModelIdentifier("redstone_wire", "unus"));
        this.models.add(new ModelIdentifier("redstone_wire", "e"));
        this.models.add(new ModelIdentifier("redstone_wire", "ne"));
        this.models.add(new ModelIdentifier("redstone_wire", "une"));
        this.models.add(new ModelIdentifier("redstone_wire", "se"));
        this.models.add(new ModelIdentifier("redstone_wire", "nse"));
        this.models.add(new ModelIdentifier("redstone_wire", "unse"));
        this.models.add(new ModelIdentifier("redstone_wire", "use"));
        this.models.add(new ModelIdentifier("redstone_wire", "nuse"));
        this.models.add(new ModelIdentifier("redstone_wire", "unuse"));
        this.models.add(new ModelIdentifier("redstone_wire", "ue"));
        this.models.add(new ModelIdentifier("redstone_wire", "nue"));
        this.models.add(new ModelIdentifier("redstone_wire", "unue"));
        this.models.add(new ModelIdentifier("redstone_wire", "sue"));
        this.models.add(new ModelIdentifier("redstone_wire", "nsue"));
        this.models.add(new ModelIdentifier("redstone_wire", "unsue"));
        this.models.add(new ModelIdentifier("redstone_wire", "usue"));
        this.models.add(new ModelIdentifier("redstone_wire", "nusue"));
        this.models.add(new ModelIdentifier("redstone_wire", "unusue"));
        this.models.add(new ModelIdentifier("redstone_wire", "w"));
        this.models.add(new ModelIdentifier("redstone_wire", "nw"));
        this.models.add(new ModelIdentifier("redstone_wire", "unw"));
        this.models.add(new ModelIdentifier("redstone_wire", "sw"));
        this.models.add(new ModelIdentifier("redstone_wire", "nsw"));
        this.models.add(new ModelIdentifier("redstone_wire", "unsw"));
        this.models.add(new ModelIdentifier("redstone_wire", "usw"));
        this.models.add(new ModelIdentifier("redstone_wire", "nusw"));
        this.models.add(new ModelIdentifier("redstone_wire", "unusw"));
        this.models.add(new ModelIdentifier("redstone_wire", "ew"));
        this.models.add(new ModelIdentifier("redstone_wire", "new"));
        this.models.add(new ModelIdentifier("redstone_wire", "unew"));
        this.models.add(new ModelIdentifier("redstone_wire", "sew"));
        this.models.add(new ModelIdentifier("redstone_wire", "nsew"));
        this.models.add(new ModelIdentifier("redstone_wire", "unsew"));
        this.models.add(new ModelIdentifier("redstone_wire", "usew"));
        this.models.add(new ModelIdentifier("redstone_wire", "nusew"));
        this.models.add(new ModelIdentifier("redstone_wire", "unusew"));
        this.models.add(new ModelIdentifier("redstone_wire", "uew"));
        this.models.add(new ModelIdentifier("redstone_wire", "nuew"));
        this.models.add(new ModelIdentifier("redstone_wire", "unuew"));
        this.models.add(new ModelIdentifier("redstone_wire", "suew"));
        this.models.add(new ModelIdentifier("redstone_wire", "nsuew"));
        this.models.add(new ModelIdentifier("redstone_wire", "unsuew"));
        this.models.add(new ModelIdentifier("redstone_wire", "usuew"));
        this.models.add(new ModelIdentifier("redstone_wire", "nusuew"));
        this.models.add(new ModelIdentifier("redstone_wire", "unusuew"));
        this.models.add(new ModelIdentifier("redstone_wire", "uw"));
        this.models.add(new ModelIdentifier("redstone_wire", "nuw"));
        this.models.add(new ModelIdentifier("redstone_wire", "unuw"));
        this.models.add(new ModelIdentifier("redstone_wire", "suw"));
        this.models.add(new ModelIdentifier("redstone_wire", "nsuw"));
        this.models.add(new ModelIdentifier("redstone_wire", "unsuw"));
        this.models.add(new ModelIdentifier("redstone_wire", "usuw"));
        this.models.add(new ModelIdentifier("redstone_wire", "nusuw"));
        this.models.add(new ModelIdentifier("redstone_wire", "unusuw"));
        this.models.add(new ModelIdentifier("redstone_wire", "euw"));
        this.models.add(new ModelIdentifier("redstone_wire", "neuw"));
        this.models.add(new ModelIdentifier("redstone_wire", "uneuw"));
        this.models.add(new ModelIdentifier("redstone_wire", "seuw"));
        this.models.add(new ModelIdentifier("redstone_wire", "nseuw"));
        this.models.add(new ModelIdentifier("redstone_wire", "unseuw"));
        this.models.add(new ModelIdentifier("redstone_wire", "useuw"));
        this.models.add(new ModelIdentifier("redstone_wire", "nuseuw"));
        this.models.add(new ModelIdentifier("redstone_wire", "unuseuw"));
        this.models.add(new ModelIdentifier("redstone_wire", "ueuw"));
        this.models.add(new ModelIdentifier("redstone_wire", "nueuw"));
        this.models.add(new ModelIdentifier("redstone_wire", "unueuw"));
        this.models.add(new ModelIdentifier("redstone_wire", "sueuw"));
        this.models.add(new ModelIdentifier("redstone_wire", "nsueuw"));
        this.models.add(new ModelIdentifier("redstone_wire", "unsueuw"));
        this.models.add(new ModelIdentifier("redstone_wire", "usueuw"));
        this.models.add(new ModelIdentifier("redstone_wire", "nusueuw"));
        this.models.add(new ModelIdentifier("redstone_wire", "unusueuw"));
    }

    @Override
    public ModelIdentifier provide(WorldView var1, BlockPos var2) {
        BlockPos var3 = var2.west();
        BlockPos var4 = var2.east();
        BlockPos var5 = var2.north();
        BlockPos var6 = var2.south();
        boolean var7 = RedstoneWireBlock.shouldConnectTo(var1, var5, Direction.NORTH)
            || !var1.getBlock(var5).blocksAmbientLight() && RedstoneWireBlock.shouldRenderConnectionTo(var1, var5.down());
        boolean var8 = RedstoneWireBlock.shouldConnectTo(var1, var6, Direction.SOUTH)
            || !var1.getBlock(var6).blocksAmbientLight() && RedstoneWireBlock.shouldRenderConnectionTo(var1, var6.down());
        boolean var9 = RedstoneWireBlock.shouldConnectTo(var1, var4, Direction.EAST)
            || !var1.getBlock(var4).blocksAmbientLight() && RedstoneWireBlock.shouldRenderConnectionTo(var1, var4.down());
        boolean var10 = RedstoneWireBlock.shouldConnectTo(var1, var3, Direction.WEST)
            || !var1.getBlock(var3).blocksAmbientLight() && RedstoneWireBlock.shouldRenderConnectionTo(var1, var3.down());
        int var11 = var7 ? 1 : 0;
        int var12 = var8 ? 1 : 0;
        int var13 = var9 ? 1 : 0;
        int var14 = var10 ? 1 : 0;
        if (!var1.getBlock(var2.up()).blocksAmbientLight()) {
            if (var1.getBlock(var5).blocksAmbientLight() && RedstoneWireBlock.shouldRenderConnectionTo(var1, var5.up())) {
                var11 = 2;
            }

            if (var1.getBlock(var6).blocksAmbientLight() && RedstoneWireBlock.shouldRenderConnectionTo(var1, var6.up())) {
                var12 = 2;
            }

            if (var1.getBlock(var4).blocksAmbientLight() && RedstoneWireBlock.shouldRenderConnectionTo(var1, var4.up())) {
                var13 = 2;
            }

            if (var1.getBlock(var3).blocksAmbientLight() && RedstoneWireBlock.shouldRenderConnectionTo(var1, var3.up())) {
                var14 = 2;
            }
        }

        int var15 = var11 * 1 + var12 * 3 + var13 * 9 + var14 * 27;
        return (ModelIdentifier)this.models.get(var15);
    }
}

