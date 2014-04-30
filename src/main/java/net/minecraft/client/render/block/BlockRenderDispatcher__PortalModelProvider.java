package net.minecraft.client.render.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.PortalBlock;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.model.BlockModelProvider;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction__Axis;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
class BlockRenderDispatcher__PortalModelProvider implements BlockModelProvider {
    private final List models = Lists.newArrayList();

    public BlockRenderDispatcher__PortalModelProvider() {
        this.models.add(new ModelIdentifier("portal", "eastwest"));
        this.models.add(new ModelIdentifier("portal", "northsouth"));
    }

    @Override
    public ModelIdentifier provide(WorldView var1, BlockPos var2) {
        Direction__Axis var3 = PortalBlock.getAxis(var1.getBlockMetadata(var2));
        if (var3 == null) {
            if (var1.getBlock(var2.west()) != Blocks.NETHER_PORTAL && var1.getBlock(var2.east()) != Blocks.NETHER_PORTAL) {
                var3 = Direction__Axis.Z;
            } else {
                var3 = Direction__Axis.X;
            }
        }

        return var3 == Direction__Axis.X ? (ModelIdentifier)this.models.get(1) : (ModelIdentifier)this.models.get(0);
    }
}

