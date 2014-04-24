package net.minecraft.block;

import com.google.common.collect.Maps;
import java.util.HashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class WallSignBlock extends SignBlock {
    public static final DirectionProperty FACING = DirectionProperty.of("facing", new WallSignBlock__09850296());

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        Direction var3 = Direction.byId(var1.getBlockMetadata(var2));
        float var4 = 0.28125F;
        float var5 = 0.78125F;
        float var6 = 0.0F;
        float var7 = 1.0F;
        float var8 = 0.125F;
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        switch (var3) {
            case NORTH:
                this.setShape(var6, var4, 1.0F - var8, var7, var5, 1.0F);
                break;
            case SOUTH:
                this.setShape(var6, var4, 0.0F, var7, var5, var8);
                break;
            case WEST:
                this.setShape(1.0F - var8, var4, var6, 1.0F, var5, var7);
                break;
            case EAST:
                this.setShape(0.0F, var4, var6, var8, var5, var7);
        }
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        Direction var4 = Direction.byId(var1.getBlockMetadata(var2));
        if (!var1.getBlock(var2.offset(var4.getOpposite())).getMaterial().isSolid()) {
            this.dropItems(var1, var2, var1.getBlockMetadata(var2), 0);
            var1.removeBlock(var2);
        }

        super.neighborChanged(var1, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(FACING, Direction.byId(var3));
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        return ((Direction)var1.get(FACING)).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING);
    }
}

