package net.minecraft.client.render.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.model.BlockModelProvider;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
class BlockRenderDispatcher__TripwireHookModelProvider implements BlockModelProvider {
    private final List models = Lists.newArrayList();

    public BlockRenderDispatcher__TripwireHookModelProvider() {
        this.models.add(new ModelIdentifier("tripwire_hook", "south"));
        this.models.add(new ModelIdentifier("tripwire_hook", "west"));
        this.models.add(new ModelIdentifier("tripwire_hook", "north"));
        this.models.add(new ModelIdentifier("tripwire_hook", "east"));
        this.models.add(new ModelIdentifier("tripwire_hook", "attached_south"));
        this.models.add(new ModelIdentifier("tripwire_hook", "attached_west"));
        this.models.add(new ModelIdentifier("tripwire_hook", "attached_north"));
        this.models.add(new ModelIdentifier("tripwire_hook", "attached_east"));
        this.models.add(new ModelIdentifier("tripwire_hook", "powered_south"));
        this.models.add(new ModelIdentifier("tripwire_hook", "powered_west"));
        this.models.add(new ModelIdentifier("tripwire_hook", "powered_north"));
        this.models.add(new ModelIdentifier("tripwire_hook", "powered_east"));
        this.models.add(new ModelIdentifier("tripwire_hook", "attached_powered_south"));
        this.models.add(new ModelIdentifier("tripwire_hook", "attached_powered_west"));
        this.models.add(new ModelIdentifier("tripwire_hook", "attached_powered_north"));
        this.models.add(new ModelIdentifier("tripwire_hook", "attached_powered_east"));
        this.models.add(new ModelIdentifier("tripwire_hook", "south"));
        this.models.add(new ModelIdentifier("tripwire_hook", "west"));
        this.models.add(new ModelIdentifier("tripwire_hook", "north"));
        this.models.add(new ModelIdentifier("tripwire_hook", "east"));
        this.models.add(new ModelIdentifier("tripwire_hook", "attached_suspended_south"));
        this.models.add(new ModelIdentifier("tripwire_hook", "attached_suspended_west"));
        this.models.add(new ModelIdentifier("tripwire_hook", "attached_suspended_north"));
        this.models.add(new ModelIdentifier("tripwire_hook", "attached_suspended_east"));
        this.models.add(new ModelIdentifier("tripwire_hook", "powered_south"));
        this.models.add(new ModelIdentifier("tripwire_hook", "powered_west"));
        this.models.add(new ModelIdentifier("tripwire_hook", "powered_north"));
        this.models.add(new ModelIdentifier("tripwire_hook", "powered_east"));
        this.models.add(new ModelIdentifier("tripwire_hook", "attached_suspended_powered_south"));
        this.models.add(new ModelIdentifier("tripwire_hook", "attached_suspended_powered_west"));
        this.models.add(new ModelIdentifier("tripwire_hook", "attached_suspended_powered_north"));
        this.models.add(new ModelIdentifier("tripwire_hook", "attached_suspended_powered_east"));
    }

    @Override
    public ModelIdentifier provide(WorldView var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        if (!World.hasSolidTop(var1, var2.down())) {
            var3 += 16;
        }

        return (ModelIdentifier)this.models.get(var3);
    }
}

