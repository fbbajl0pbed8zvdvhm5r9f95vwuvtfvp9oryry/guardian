package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.DoorBlock;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
class BlockRenderDispatcher__DoorModelProvider extends BlockRenderDispatcher__BuiltInBlockModelProvider {
    public BlockRenderDispatcher__DoorModelProvider(Block var1) {
        super(null);
        String var2 = Block.REGISTRY.getKey(var1);
        this.models.add(new ModelIdentifier(var2, "bottom_lh_closed_east"));
        this.models.add(new ModelIdentifier(var2, "bottom_lh_closed_south"));
        this.models.add(new ModelIdentifier(var2, "bottom_lh_closed_west"));
        this.models.add(new ModelIdentifier(var2, "bottom_lh_closed_north"));
        this.models.add(new ModelIdentifier(var2, "bottom_lh_open_east"));
        this.models.add(new ModelIdentifier(var2, "bottom_lh_open_south"));
        this.models.add(new ModelIdentifier(var2, "bottom_lh_open_west"));
        this.models.add(new ModelIdentifier(var2, "bottom_lh_open_north"));
        this.models.add(new ModelIdentifier(var2, "top_lh_closed_east"));
        this.models.add(new ModelIdentifier(var2, "top_lh_closed_south"));
        this.models.add(new ModelIdentifier(var2, "top_lh_closed_west"));
        this.models.add(new ModelIdentifier(var2, "top_lh_closed_north"));
        this.models.add(new ModelIdentifier(var2, "top_lh_open_east"));
        this.models.add(new ModelIdentifier(var2, "top_lh_open_south"));
        this.models.add(new ModelIdentifier(var2, "top_lh_open_west"));
        this.models.add(new ModelIdentifier(var2, "top_lh_open_north"));
        this.models.add(new ModelIdentifier(var2, "bottom_rh_closed_east"));
        this.models.add(new ModelIdentifier(var2, "bottom_rh_closed_south"));
        this.models.add(new ModelIdentifier(var2, "bottom_rh_closed_west"));
        this.models.add(new ModelIdentifier(var2, "bottom_rh_closed_north"));
        this.models.add(new ModelIdentifier(var2, "bottom_rh_open_east"));
        this.models.add(new ModelIdentifier(var2, "bottom_rh_open_south"));
        this.models.add(new ModelIdentifier(var2, "bottom_rh_open_west"));
        this.models.add(new ModelIdentifier(var2, "bottom_rh_open_north"));
        this.models.add(new ModelIdentifier(var2, "top_rh_closed_east"));
        this.models.add(new ModelIdentifier(var2, "top_rh_closed_south"));
        this.models.add(new ModelIdentifier(var2, "top_rh_closed_west"));
        this.models.add(new ModelIdentifier(var2, "top_rh_closed_north"));
        this.models.add(new ModelIdentifier(var2, "top_rh_open_east"));
        this.models.add(new ModelIdentifier(var2, "top_rh_open_south"));
        this.models.add(new ModelIdentifier(var2, "top_rh_open_west"));
        this.models.add(new ModelIdentifier(var2, "top_rh_open_north"));
        this.models.addAll(this.models);
    }

    @Override
    public ModelIdentifier provide(WorldView var1, BlockPos var2) {
        return (ModelIdentifier)this.models.get(DoorBlock.getCombinedMetadata(var1, var2));
    }
}

