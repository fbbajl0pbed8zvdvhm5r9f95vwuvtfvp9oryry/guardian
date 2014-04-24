package net.minecraft.client.render.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.TripwireBlock;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.model.BlockModelProvider;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
class BlockRenderDispatcher__TripwireModelProvider implements BlockModelProvider {
    private final List models = Lists.newArrayList();

    public BlockRenderDispatcher__TripwireModelProvider() {
        this.models.add(new ModelIdentifier("tripwire", "none"));
        this.models.add(new ModelIdentifier("tripwire", "n"));
        this.models.add(new ModelIdentifier("tripwire", "s"));
        this.models.add(new ModelIdentifier("tripwire", "ns"));
        this.models.add(new ModelIdentifier("tripwire", "e"));
        this.models.add(new ModelIdentifier("tripwire", "ne"));
        this.models.add(new ModelIdentifier("tripwire", "se"));
        this.models.add(new ModelIdentifier("tripwire", "nse"));
        this.models.add(new ModelIdentifier("tripwire", "w"));
        this.models.add(new ModelIdentifier("tripwire", "nw"));
        this.models.add(new ModelIdentifier("tripwire", "sw"));
        this.models.add(new ModelIdentifier("tripwire", "nsw"));
        this.models.add(new ModelIdentifier("tripwire", "ew"));
        this.models.add(new ModelIdentifier("tripwire", "new"));
        this.models.add(new ModelIdentifier("tripwire", "sew"));
        this.models.add(new ModelIdentifier("tripwire", "nsew"));
        this.models.add(new ModelIdentifier("tripwire", "suspended_none"));
        this.models.add(new ModelIdentifier("tripwire", "suspended_n"));
        this.models.add(new ModelIdentifier("tripwire", "suspended_s"));
        this.models.add(new ModelIdentifier("tripwire", "suspended_ns"));
        this.models.add(new ModelIdentifier("tripwire", "suspended_e"));
        this.models.add(new ModelIdentifier("tripwire", "suspended_ne"));
        this.models.add(new ModelIdentifier("tripwire", "suspended_se"));
        this.models.add(new ModelIdentifier("tripwire", "suspended_nse"));
        this.models.add(new ModelIdentifier("tripwire", "suspended_w"));
        this.models.add(new ModelIdentifier("tripwire", "suspended_nw"));
        this.models.add(new ModelIdentifier("tripwire", "suspended_sw"));
        this.models.add(new ModelIdentifier("tripwire", "suspended_nsw"));
        this.models.add(new ModelIdentifier("tripwire", "suspended_ew"));
        this.models.add(new ModelIdentifier("tripwire", "suspended_new"));
        this.models.add(new ModelIdentifier("tripwire", "suspended_sew"));
        this.models.add(new ModelIdentifier("tripwire", "suspended_nsew"));
        this.models.add(new ModelIdentifier("tripwire", "attached_none"));
        this.models.add(new ModelIdentifier("tripwire", "attached_n"));
        this.models.add(new ModelIdentifier("tripwire", "attached_s"));
        this.models.add(new ModelIdentifier("tripwire", "attached_ns"));
        this.models.add(new ModelIdentifier("tripwire", "attached_e"));
        this.models.add(new ModelIdentifier("tripwire", "attached_ne"));
        this.models.add(new ModelIdentifier("tripwire", "attached_se"));
        this.models.add(new ModelIdentifier("tripwire", "attached_nse"));
        this.models.add(new ModelIdentifier("tripwire", "attached_w"));
        this.models.add(new ModelIdentifier("tripwire", "attached_nw"));
        this.models.add(new ModelIdentifier("tripwire", "attached_sw"));
        this.models.add(new ModelIdentifier("tripwire", "attached_nsw"));
        this.models.add(new ModelIdentifier("tripwire", "attached_ew"));
        this.models.add(new ModelIdentifier("tripwire", "attached_new"));
        this.models.add(new ModelIdentifier("tripwire", "attached_sew"));
        this.models.add(new ModelIdentifier("tripwire", "attached_nsew"));
        this.models.add(new ModelIdentifier("tripwire", "attached_suspended_none"));
        this.models.add(new ModelIdentifier("tripwire", "attached_suspended_n"));
        this.models.add(new ModelIdentifier("tripwire", "attached_suspended_s"));
        this.models.add(new ModelIdentifier("tripwire", "attached_suspended_ns"));
        this.models.add(new ModelIdentifier("tripwire", "attached_suspended_e"));
        this.models.add(new ModelIdentifier("tripwire", "attached_suspended_ne"));
        this.models.add(new ModelIdentifier("tripwire", "attached_suspended_se"));
        this.models.add(new ModelIdentifier("tripwire", "attached_suspended_nse"));
        this.models.add(new ModelIdentifier("tripwire", "attached_suspended_w"));
        this.models.add(new ModelIdentifier("tripwire", "attached_suspended_nw"));
        this.models.add(new ModelIdentifier("tripwire", "attached_suspended_sw"));
        this.models.add(new ModelIdentifier("tripwire", "attached_suspended_nsw"));
        this.models.add(new ModelIdentifier("tripwire", "attached_suspended_ew"));
        this.models.add(new ModelIdentifier("tripwire", "attached_suspended_new"));
        this.models.add(new ModelIdentifier("tripwire", "attached_suspended_sew"));
        this.models.add(new ModelIdentifier("tripwire", "attached_suspended_nsew"));
    }

    @Override
    public ModelIdentifier provide(WorldView var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        int var4 = 0;
        var4 |= TripwireBlock.shouldConnectTo(var1, var2, var3, Direction.NORTH) ? 1 : 0;
        var4 |= TripwireBlock.shouldConnectTo(var1, var2, var3, Direction.SOUTH) ? 2 : 0;
        var4 |= TripwireBlock.shouldConnectTo(var1, var2, var3, Direction.EAST) ? 4 : 0;
        var4 |= TripwireBlock.shouldConnectTo(var1, var2, var3, Direction.WEST) ? 8 : 0;
        var4 |= (var3 & 2) != 0 ? 16 : 0;
        var4 |= (var3 & 4) != 0 ? 32 : 0;
        return (ModelIdentifier)this.models.get(var4);
    }
}

