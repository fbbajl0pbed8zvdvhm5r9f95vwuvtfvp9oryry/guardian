package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
class BlockRenderDispatcher__FenceGateModelProvider extends BlockRenderDispatcher__BuiltInBlockModelProvider {
    public BlockRenderDispatcher__FenceGateModelProvider() {
        super(null);
        this.models.add(new ModelIdentifier("fence_gate", "closed_south"));
        this.models.add(new ModelIdentifier("fence_gate", "closed_west"));
        this.models.add(new ModelIdentifier("fence_gate", "closed_north"));
        this.models.add(new ModelIdentifier("fence_gate", "closed_east"));
        this.models.add(new ModelIdentifier("fence_gate", "open_south"));
        this.models.add(new ModelIdentifier("fence_gate", "open_west"));
        this.models.add(new ModelIdentifier("fence_gate", "open_north"));
        this.models.add(new ModelIdentifier("fence_gate", "open_east"));
        this.models.add(new ModelIdentifier("fence_gate", "open_south"));
        this.models.add(new ModelIdentifier("fence_gate", "open_west"));
        this.models.add(new ModelIdentifier("fence_gate", "open_north"));
        this.models.add(new ModelIdentifier("fence_gate", "open_east"));
        this.models.add(new ModelIdentifier("fence_gate", "open_south"));
        this.models.add(new ModelIdentifier("fence_gate", "open_west"));
        this.models.add(new ModelIdentifier("fence_gate", "open_north"));
        this.models.add(new ModelIdentifier("fence_gate", "open_east"));
        this.models.add(new ModelIdentifier("fence_gate", "wall_closed_south"));
        this.models.add(new ModelIdentifier("fence_gate", "wall_closed_west"));
        this.models.add(new ModelIdentifier("fence_gate", "wall_closed_north"));
        this.models.add(new ModelIdentifier("fence_gate", "wall_closed_east"));
        this.models.add(new ModelIdentifier("fence_gate", "wall_open_south"));
        this.models.add(new ModelIdentifier("fence_gate", "wall_open_west"));
        this.models.add(new ModelIdentifier("fence_gate", "wall_open_north"));
        this.models.add(new ModelIdentifier("fence_gate", "wall_open_east"));
        this.models.add(new ModelIdentifier("fence_gate", "wall_open_south"));
        this.models.add(new ModelIdentifier("fence_gate", "wall_open_west"));
        this.models.add(new ModelIdentifier("fence_gate", "wall_open_north"));
        this.models.add(new ModelIdentifier("fence_gate", "wall_open_east"));
        this.models.add(new ModelIdentifier("fence_gate", "wall_open_south"));
        this.models.add(new ModelIdentifier("fence_gate", "wall_open_west"));
        this.models.add(new ModelIdentifier("fence_gate", "wall_open_north"));
        this.models.add(new ModelIdentifier("fence_gate", "wall_open_east"));
    }

    @Override
    public ModelIdentifier provide(WorldView var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        int var4 = var3;
        Direction var5 = HorizontalFacingBlock.getFacing(var3);
        if ((var5 == Direction.NORTH || var5 == Direction.SOUTH)
                && var1.getBlock(var2.west()) == Blocks.COBBLESTONE_WALL
                && var1.getBlock(var2.east()) == Blocks.COBBLESTONE_WALL
            || (var5 == Direction.EAST || var5 == Direction.WEST)
                && var1.getBlock(var2.north()) == Blocks.COBBLESTONE_WALL
                && var1.getBlock(var2.south()) == Blocks.COBBLESTONE_WALL) {
            var4 += 16;
        }

        return (ModelIdentifier)this.models.get(var4);
    }
}

