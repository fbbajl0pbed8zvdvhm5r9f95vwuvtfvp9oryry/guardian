package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class LadderBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList("north", "south", "west", "east");
    public static final DirectionProperty FACING = DirectionProperty.of("facing", new LadderBlock__65577176());

    protected LadderBlock() {
        super(Material.DECORATION);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2) {
        this.updateShape(var1, var2);
        return super.getCollisionShape(var1, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getOutlineShape(World var1, BlockPos var2) {
        this.updateShape(var1, var2);
        return super.getOutlineShape(var1, var2);
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        this.updateShape(var1.getBlockMetadata(var2));
    }

    public void updateShape(int var1) {
        int var2 = var1;
        float var3 = 0.125F;
        if (var2 == 2) {
            this.setShape(0.0F, 0.0F, 1.0F - var3, 1.0F, 1.0F, 1.0F);
        }

        if (var2 == 3) {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var3);
        }

        if (var2 == 4) {
            this.setShape(1.0F - var3, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        }

        if (var2 == 5) {
            this.setShape(0.0F, 0.0F, 0.0F, var3, 1.0F, 1.0F);
        }
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        if (var1.getBlock(var2.west()).isSolid()) {
            return true;
        } else if (var1.getBlock(var2.east()).isSolid()) {
            return true;
        } else {
            return var1.getBlock(var2.north()).isSolid() ? true : var1.getBlock(var2.south()).isSolid();
        }
    }

    @Override
    public int getPlacementMetadata(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7) {
        int var8 = var7;
        if ((var8 == 0 || var3 == Direction.NORTH) && var1.getBlock(var2.south()).isSolid()) {
            var8 = 2;
        }

        if ((var8 == 0 || var3 == Direction.SOUTH) && var1.getBlock(var2.north()).isSolid()) {
            var8 = 3;
        }

        if ((var8 == 0 || var3 == Direction.WEST) && var1.getBlock(var2.east()).isSolid()) {
            var8 = 4;
        }

        if ((var8 == 0 || var3 == Direction.EAST) && var1.getBlock(var2.west()).isSolid()) {
            var8 = 5;
        }

        return var8;
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        int var4 = var1.getBlockMetadata(var2);
        boolean var5 = false;
        if (var4 == 2 && var1.getBlock(var2.south()).isSolid()) {
            var5 = true;
        }

        if (var4 == 3 && var1.getBlock(var2.north()).isSolid()) {
            var5 = true;
        }

        if (var4 == 4 && var1.getBlock(var2.east()).isSolid()) {
            var5 = true;
        }

        if (var4 == 5 && var1.getBlock(var2.west()).isSolid()) {
            var5 = true;
        }

        if (!var5) {
            this.dropItems(var1, var2, var4, 0);
            var1.removeBlock(var2);
        }

        super.neighborChanged(var1, var2, var3);
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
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

