package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Axis;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class LadderBlock extends Block {
    public static final DirectionProperty FACING = DirectionProperty.of("facing", Direction__Plane.HORIZONTAL);

    protected LadderBlock() {
        super(Material.DECORATION);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH));
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2, BlockState var3) {
        this.updateShape(var1, var2);
        return super.getCollisionShape(var1, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getOutlineShape(World var1, BlockPos var2) {
        this.updateShape(var1, var2);
        return super.getOutlineShape(var1, var2);
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        BlockState var3 = var1.getBlockState(var2);
        if (var3.getBlock() == this) {
            float var4 = 0.125F;
            switch ((Direction)var3.get(FACING)) {
                case NORTH:
                    this.setShape(0.0F, 0.0F, 1.0F - var4, 1.0F, 1.0F, 1.0F);
                    break;
                case SOUTH:
                    this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var4);
                    break;
                case WEST:
                    this.setShape(1.0F - var4, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
                    break;
                case EAST:
                default:
                    this.setShape(0.0F, 0.0F, 0.0F, var4, 1.0F, 1.0F);
            }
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
    public boolean canBePlaced(World var1, BlockPos var2) {
        if (var1.getBlockState(var2.west()).getBlock().isSolid()) {
            return true;
        } else if (var1.getBlockState(var2.east()).getBlock().isSolid()) {
            return true;
        } else {
            return var1.getBlockState(var2.north()).getBlock().isSolid() ? true : var1.getBlockState(var2.south()).getBlock().isSolid();
        }
    }

    @Override
    public BlockState getPlacementState(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        if (var3.getAxis().isHorizontal() && this.canSurvive(var1, var2, var3)) {
            return this.defaultState().set(FACING, var3);
        }

        for (Direction var10 : Direction__Plane.HORIZONTAL) {
            if (this.canSurvive(var1, var2, var10)) {
                return this.defaultState().set(FACING, var10);
            }
        }

        return this.defaultState();
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        Direction var5 = (Direction)var3.get(FACING);
        if (!this.canSurvive(var1, var2, var5)) {
            this.dropItems(var1, var2, var3, 0);
            var1.removeBlock(var2);
        }

        super.neighborChanged(var1, var2, var3, var4);
    }

    protected boolean canSurvive(World var1, BlockPos var2, Direction var3) {
        return var1.getBlockState(var2.offset(var3.getOpposite())).getBlock().isSolid();
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        Direction var2 = Direction.byId(var1);
        if (var2.getAxis() == Direction__Axis.Y) {
            var2 = Direction.NORTH;
        }

        return this.defaultState().set(FACING, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return ((Direction)var1.get(FACING)).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING);
    }
}

