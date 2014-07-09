package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Axis;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class FenceGateBlock extends HorizontalFacingBlock {
    public static final BooleanProperty OPEN = BooleanProperty.of("open");
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");
    public static final BooleanProperty IN_WALL = BooleanProperty.of("in_wall");

    public FenceGateBlock() {
        super(Material.WOOD);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public BlockState defaultState() {
        BlockState var1 = super.defaultState();
        return var1.set(OPEN, false).set(POWERED, false).set(IN_WALL, false);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState resolveVirtualProperties(BlockState var1, WorldView var2, BlockPos var3) {
        Direction var4 = (Direction)var1.get(FACING);
        Direction__Axis var5 = var4.getAxis();
        if (var5 == Direction__Axis.Z
                && (
                    var2.getBlockState(var3.west()).getBlock() == Blocks.COBBLESTONE_WALL
                        || var2.getBlockState(var3.east()).getBlock() == Blocks.COBBLESTONE_WALL
                )
            || var5 == Direction__Axis.X
                && (
                    var2.getBlockState(var3.north()).getBlock() == Blocks.COBBLESTONE_WALL
                        || var2.getBlockState(var3.south()).getBlock() == Blocks.COBBLESTONE_WALL
                )) {
            var1 = var1.set(IN_WALL, true);
        }

        return var1;
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        return !var1.getBlockState(var2.down()).getBlock().getMaterial().isSolid() ? false : super.canBePlaced(var1, var2);
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2, BlockState var3) {
        if ((Boolean)var3.get(OPEN)) {
            return null;
        }

        Direction var4 = (Direction)var3.get(FACING);
        return var4 != Direction.NORTH && var4 != Direction.SOUTH
            ? new Box(var2.getX() + 0.375F, var2.getY(), var2.getZ(), var2.getX() + 0.625F, var2.getY() + 1.5F, var2.getZ() + 1)
            : new Box(var2.getX(), var2.getY(), var2.getZ() + 0.375F, var2.getX() + 1, var2.getY() + 1.5F, var2.getZ() + 0.625F);
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        Direction var3 = (Direction)var1.getBlockState(var2).get(FACING);
        if (var3 != Direction.NORTH && var3 != Direction.SOUTH) {
            this.setShape(0.375F, 0.0F, 0.0F, 0.625F, 1.0F, 1.0F);
        } else {
            this.setShape(0.0F, 0.0F, 0.375F, 1.0F, 1.0F, 0.625F);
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
    public boolean canWalkThrough(WorldView var1, BlockPos var2) {
        return (Boolean)var1.getBlockState(var2).get(OPEN);
    }

    @Override
    public BlockState getPlacementState(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return this.defaultState().set(FACING, var8.getHorizontalFacing()).set(OPEN, false).set(POWERED, false).set(IN_WALL, false);
    }

    @Override
    public boolean use(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if ((Boolean)var3.get(OPEN)) {
            var1.setBlockState(var2, var3.set(OPEN, false), 2);
        } else {
            int var9 = (MathHelper.floor(var4.yaw * 4.0F / 360.0F + 0.5) & 3) % 4;
            int var10 = ((Direction)var3.get(FACING)).getIdHorizontal();
            if (var10 == (var9 + 2) % 4) {
                var3 = var3.set(FACING, Direction.byIdHorizontal(var9));
            }

            var1.setBlockState(var2, var3.set(OPEN, true), 2);
        }

        var1.doEvent(var4, 1003, var2, 0);
        return true;
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (!var1.isClient) {
            boolean var5 = var1.hasNeighborSignal(var2);
            if (var5 || var4.isSignalSource()) {
                if (var5 && !(Boolean)var3.get(OPEN) && !(Boolean)var3.get(POWERED)) {
                    var1.setBlockState(var2, var3.set(OPEN, true).set(POWERED, true), 2);
                    var1.doEvent(null, 1003, var2, 0);
                } else if (!var5 && (Boolean)var3.get(OPEN) && (Boolean)var3.get(POWERED)) {
                    var1.setBlockState(var2, var3.set(OPEN, false).set(POWERED, false), 2);
                    var1.doEvent(null, 1003, var2, 0);
                } else if (var5 && (Boolean)var3.get(OPEN) && !(Boolean)var3.get(POWERED)) {
                    var1.setBlockState(var2, var3.set(POWERED, true), 2);
                }
            }
        }
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(FACING, Direction.byIdHorizontal(var1)).set(OPEN, (var1 & 4) != 0).set(POWERED, (var1 & 8) != 0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, BlockPos var2, Direction var3) {
        return true;
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((Direction)var1.get(FACING)).getIdHorizontal();
        if ((Boolean)var1.get(POWERED)) {
            var2 |= 8;
        }

        if ((Boolean)var1.get(OPEN)) {
            var2 |= 4;
        }

        return var2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, OPEN, POWERED, IN_WALL);
    }
}

