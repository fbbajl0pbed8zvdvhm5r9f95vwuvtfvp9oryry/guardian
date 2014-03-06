package net.minecraft.client.render.block;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.DoorBlock;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.model.BlockModelProvider;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
class BlockRenderDispatcher__DoorModelProvider implements BlockModelProvider {
    private final List models = Lists.newArrayList();

    public BlockRenderDispatcher__DoorModelProvider(Block var1) {
        ArrayList var2 = Lists.newArrayList();
        ArrayList var3 = Lists.newArrayList();
        var2.add(new ModelIdentifier(Block.REGISTRY.getKey(var1), "closed_east"));
        var2.add(new ModelIdentifier(Block.REGISTRY.getKey(var1), "closed_south"));
        var2.add(new ModelIdentifier(Block.REGISTRY.getKey(var1), "closed_west"));
        var2.add(new ModelIdentifier(Block.REGISTRY.getKey(var1), "closed_north"));
        var2.add(new ModelIdentifier(Block.REGISTRY.getKey(var1), "lh_open_east"));
        var2.add(new ModelIdentifier(Block.REGISTRY.getKey(var1), "lh_open_south"));
        var2.add(new ModelIdentifier(Block.REGISTRY.getKey(var1), "lh_open_west"));
        var2.add(new ModelIdentifier(Block.REGISTRY.getKey(var1), "lh_open_north"));
        var2.addAll(var2);
        var3.add(new ModelIdentifier(Block.REGISTRY.getKey(var1), "closed_east"));
        var3.add(new ModelIdentifier(Block.REGISTRY.getKey(var1), "closed_south"));
        var3.add(new ModelIdentifier(Block.REGISTRY.getKey(var1), "closed_west"));
        var3.add(new ModelIdentifier(Block.REGISTRY.getKey(var1), "closed_north"));
        var3.add(new ModelIdentifier(Block.REGISTRY.getKey(var1), "rh_open_east"));
        var3.add(new ModelIdentifier(Block.REGISTRY.getKey(var1), "rh_open_south"));
        var3.add(new ModelIdentifier(Block.REGISTRY.getKey(var1), "rh_open_west"));
        var3.add(new ModelIdentifier(Block.REGISTRY.getKey(var1), "rh_open_north"));
        var3.addAll(var3);
        this.models.addAll(var2);
        this.models.addAll(var3);
        this.models.addAll(this.models);
    }

    @Override
    public ModelIdentifier provide(WorldView var1, BlockPos var2) {
        return (ModelIdentifier)this.models.get(DoorBlock.getCombinedMetadata(var1, var2));
    }
}

