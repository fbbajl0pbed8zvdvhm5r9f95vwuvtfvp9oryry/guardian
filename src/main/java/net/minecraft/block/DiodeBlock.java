package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Axis;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public abstract class DiodeBlock extends HorizontalFacingBlock {
    protected final boolean powered;

    protected DiodeBlock(boolean var1) {
        super(Material.DECORATION);
        this.powered = var1;
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        return World.hasSolidTop(var1, var2.down()) ? super.canBePlaced(var1, var2) : false;
    }

    public boolean canSurvive(World var1, BlockPos var2) {
        return World.hasSolidTop(var1, var2.down());
    }

    @Override
    public void randomTick(World var1, BlockPos var2, BlockState var3, Random var4) {
    }

    @Override
    public void tick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (!this.isLocked(var1, var2, var3)) {
            boolean var5 = this.shouldBePowered(var1, var2, var3);
            if (this.powered && !var5) {
                var1.setBlockState(var2, this.setPowered(var3), 2);
            } else if (!this.powered) {
                var1.setBlockState(var2, this.setUnpowered(var3), 2);
                if (!var5) {
                    var1.scheduleTick(var2, this.setUnpowered(var3).getBlock(), this.getTickingDelay(var3), -1);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, BlockPos var2, Direction var3) {
        return var3.getAxis() != Direction__Axis.Y;
    }

    protected boolean isPowered(BlockState var1) {
        return this.powered;
    }

    @Override
    public int getDirectSignal(WorldView var1, BlockPos var2, BlockState var3, Direction var4) {
        return this.getSignal(var1, var2, var3, var4);
    }

    @Override
    public int getSignal(WorldView var1, BlockPos var2, BlockState var3, Direction var4) {
        if (!this.isPowered(var3)) {
            return 0;
        } else {
            return var3.get(FACING) == var4 ? this.getOutputSignal(var1, var2, var3) : 0;
        }
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (this.canSurvive(var1, var2)) {
            this.checkOutputState(var1, var2, var3);
        } else {
            this.dropItems(var1, var2, var3, 0);
            var1.removeBlock(var2);

            for (Direction var8 : Direction.values()) {
                var1.updateNeighbors(var2.offset(var8), this);
            }
        }
    }

    protected void checkOutputState(World var1, BlockPos var2, BlockState var3) {
        if (!this.isLocked(var1, var2, var3)) {
            boolean var4 = this.shouldBePowered(var1, var2, var3);
            if ((this.powered && !var4 || !this.powered && var4) && !var1.willTickThisTick(var2, this)) {
                byte var5 = -1;
                if (this.shouldPrioritize(var1, var2, var3)) {
                    var5 = -3;
                } else if (this.powered) {
                    var5 = -2;
                }

                var1.scheduleTick(var2, this, this.getDelay(var3), var5);
            }
        }
    }

    public boolean isLocked(WorldView var1, BlockPos var2, BlockState var3) {
        return false;
    }

    protected boolean shouldBePowered(World var1, BlockPos var2, BlockState var3) {
        return this.getInputSignal(var1, var2, var3) > 0;
    }

    protected int getInputSignal(World var1, BlockPos var2, BlockState var3) {
        Direction var4 = (Direction)var3.get(FACING);
        BlockPos var5 = var2.offset(var4);
        int var6 = var1.getSignal(var5, var4);
        if (var6 >= 15) {
            return var6;
        }

        BlockState var7 = var1.getBlockState(var5);
        return Math.max(var6, var7.getBlock() == Blocks.REDSTONE_WIRE ? (Integer)var7.get(RedstoneWireBlock.POWER) : 0);
    }

    protected int getInputSignalFromSides(WorldView var1, BlockPos var2, BlockState var3) {
        Direction var4 = (Direction)var3.get(FACING);
        Direction var5 = var4.clockwiseY();
        Direction var6 = var4.counterClockwiseY();
        return Math.max(this.getInputSignalFromSide(var1, var2.offset(var5), var5), this.getInputSignalFromSide(var1, var2.offset(var6), var6));
    }

    protected int getInputSignalFromSide(WorldView var1, BlockPos var2, Direction var3) {
        BlockState var4 = var1.getBlockState(var2);
        Block var5 = var4.getBlock();
        if (this.isValidSideInput(var5)) {
            return var5 == Blocks.REDSTONE_WIRE ? (Integer)var4.get(RedstoneWireBlock.POWER) : var1.getDirectSignal(var2, var3);
        } else {
            return 0;
        }
    }

    @Override
    public boolean isSignalSource() {
        return true;
    }

    @Override
    public BlockState getPlacementState(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return this.defaultState().set(FACING, var8.getHorizontalFacing().getOpposite());
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, BlockState var3, LivingEntity var4, ItemStack var5) {
        if (this.shouldBePowered(var1, var2, var3)) {
            var1.scheduleTick(var2, this, 1);
        }
    }

    @Override
    public void onAdded(World var1, BlockPos var2, BlockState var3) {
        this.updateNeighbors(var1, var2, var3);
    }

    protected void updateNeighbors(World var1, BlockPos var2, BlockState var3) {
        Direction var4 = (Direction)var3.get(FACING);
        BlockPos var5 = var2.offset(var4.getOpposite());
        var1.neighborChanged(var5, this);
        var1.updateNeighborsExcept(var5, this, var4);
    }

    @Override
    public void onBroken(World var1, BlockPos var2, BlockState var3) {
        if (this.powered) {
            for (Direction var7 : Direction.values()) {
                var1.updateNeighbors(var2.offset(var7), this);
            }
        }

        super.onBroken(var1, var2, var3);
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    protected boolean isValidSideInput(Block var1) {
        return var1.isSignalSource();
    }

    protected int getOutputSignal(WorldView var1, BlockPos var2, BlockState var3) {
        return 15;
    }

    public static boolean isDiode(Block var0) {
        return Blocks.REPEATER.isSameDiode(var0) || Blocks.COMPARATOR.isSameDiode(var0);
    }

    public boolean isSameDiode(Block var1) {
        return var1 == this.setUnpowered(this.defaultState()).getBlock() || var1 == this.setPowered(this.defaultState()).getBlock();
    }

    public boolean shouldPrioritize(World var1, BlockPos var2, BlockState var3) {
        Direction var4 = ((Direction)var3.get(FACING)).getOpposite();
        BlockPos var5 = var2.offset(var4);
        return isDiode(var1.getBlockState(var5).getBlock()) ? var1.getBlockState(var5).get(FACING) != var4 : false;
    }

    protected int getTickingDelay(BlockState var1) {
        return this.getDelay(var1);
    }

    protected abstract int getDelay(BlockState blockState);

    protected abstract BlockState setUnpowered(BlockState blockState);

    protected abstract BlockState setPowered(BlockState blockState);

    @Override
    public boolean is(Block var1) {
        return this.isSameDiode(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }
}

