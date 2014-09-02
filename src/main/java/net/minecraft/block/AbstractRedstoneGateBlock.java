package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2558;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public abstract class AbstractRedstoneGateBlock extends FacingBlock {
    protected final boolean powered;

    protected AbstractRedstoneGateBlock(boolean var1) {
        super(Material.DECORATION);
        this.powered = var1;
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean canBePlacedAtPos(World var1, BlockPos var2) {
        return World.isOpaque(var1, var2.down()) ? super.canBePlacedAtPos(var1, var2) : false;
    }

    public boolean isOnOpaqueBlock(World var1, BlockPos var2) {
        return World.isOpaque(var1, var2.down());
    }

    @Override
    public void onRandomTick(World var1, BlockPos var2, BlockState var3, Random var4) {
    }

    @Override
    public void onScheduledTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (!this.isLocked(var1, var2, var3)) {
            boolean var5 = this.hasPower(var1, var2, var3);
            if (this.powered && !var5) {
                var1.setBlockState(var2, this.getUnpoweredState(var3), 2);
            } else if (!this.powered) {
                var1.setBlockState(var2, this.getPoweredState(var3), 2);
                if (!var5) {
                    var1.createAndScheduleBlockTick(var2, this.getPoweredState(var3).getBlock(), this.getUpdateDelay(var3), -1);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isSideInvisible(BlockView var1, BlockPos var2, Direction var3) {
        return var3.method_10538() != class_2558.Y;
    }

    protected boolean isPowered(BlockState var1) {
        return this.powered;
    }

    @Override
    public int getStrongRedstonePower(BlockView var1, BlockPos var2, BlockState var3, Direction var4) {
        return this.getWeakRedstonePower(var1, var2, var3, var4);
    }

    @Override
    public int getWeakRedstonePower(BlockView var1, BlockPos var2, BlockState var3, Direction var4) {
        if (!this.isPowered(var3)) {
            return 0;
        } else {
            return var3.get(FACING) == var4 ? this.getOutputLevel(var1, var2, var3) : 0;
        }
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (this.isOnOpaqueBlock(var1, var2)) {
            this.updatePowered(var1, var2, var3);
        } else {
            this.dropAsItem(var1, var2, var3, 0);
            var1.setAir(var2);

            for (Direction var8 : Direction.values()) {
                var1.updateNeighborsAlways(var2.offset(var8), this);
            }
        }
    }

    protected void updatePowered(World var1, BlockPos var2, BlockState var3) {
        if (!this.isLocked(var1, var2, var3)) {
            boolean var4 = this.hasPower(var1, var2, var3);
            if ((this.powered && !var4 || !this.powered && var4) && !var1.hasScheduledTick(var2, this)) {
                byte var5 = -1;
                if (this.isTargetNotAligned(var1, var2, var3)) {
                    var5 = -3;
                } else if (this.powered) {
                    var5 = -2;
                }

                var1.createAndScheduleBlockTick(var2, this, this.getUpdateDelayInternal(var3), var5);
            }
        }
    }

    public boolean isLocked(BlockView var1, BlockPos var2, BlockState var3) {
        return false;
    }

    protected boolean hasPower(World var1, BlockPos var2, BlockState var3) {
        return this.getPower(var1, var2, var3) > 0;
    }

    protected int getPower(World var1, BlockPos var2, BlockState var3) {
        Direction var4 = (Direction)var3.get(FACING);
        BlockPos var5 = var2.offset(var4);
        int var6 = var1.getEmittedRedstonePower(var5, var4);
        if (var6 >= 15) {
            return var6;
        }

        BlockState var7 = var1.getBlockState(var5);
        return Math.max(var6, var7.getBlock() == Blocks.REDSTONE_WIRE ? (Integer)var7.get(RedstoneWireBlock.POWER) : 0);
    }

    protected int getMaxInputLevelSides(BlockView var1, BlockPos var2, BlockState var3) {
        Direction var4 = (Direction)var3.get(FACING);
        Direction var5 = var4.rotateYClockwise();
        Direction var6 = var4.rotateYCounterclockwise();
        return Math.max(this.getInputLevel(var1, var2.offset(var5), var5), this.getInputLevel(var1, var2.offset(var6), var6));
    }

    protected int getInputLevel(BlockView var1, BlockPos var2, Direction var3) {
        BlockState var4 = var1.getBlockState(var2);
        Block var5 = var4.getBlock();
        if (this.emitsRedstonePower(var5)) {
            return var5 == Blocks.REDSTONE_WIRE ? (Integer)var4.get(RedstoneWireBlock.POWER) : var1.getStrongRedstonePower(var2, var3);
        } else {
            return 0;
        }
    }

    @Override
    public boolean emitsRedstonePower() {
        return true;
    }

    @Override
    public BlockState getStateFromData(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return this.getDefaultState().with(FACING, var8.getHorizontalDirection().getOpposite());
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, BlockState var3, LivingEntity var4, ItemStack var5) {
        if (this.hasPower(var1, var2, var3)) {
            var1.createAndScheduleBlockTick(var2, this, 1);
        }
    }

    @Override
    public void onCreation(World var1, BlockPos var2, BlockState var3) {
        this.updateTarget(var1, var2, var3);
    }

    protected void updateTarget(World var1, BlockPos var2, BlockState var3) {
        Direction var4 = (Direction)var3.get(FACING);
        BlockPos var5 = var2.offset(var4.getOpposite());
        var1.neighbourUpdate(var5, this);
        var1.updateNeighborsExcept(var5, this, var4);
    }

    @Override
    public void onBreakByPlayer(World var1, BlockPos var2, BlockState var3) {
        if (this.powered) {
            for (Direction var7 : Direction.values()) {
                var1.updateNeighborsAlways(var2.offset(var7), this);
            }
        }

        super.onBreakByPlayer(var1, var2, var3);
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    protected boolean emitsRedstonePower(Block var1) {
        return var1.emitsRedstonePower();
    }

    protected int getOutputLevel(BlockView var1, BlockPos var2, BlockState var3) {
        return 15;
    }

    public static boolean isRedstoneGate(Block var0) {
        return Blocks.UNPOWERED_REPEATER.isComparator(var0) || Blocks.UNPOWERED_COMPARATOR.isComparator(var0);
    }

    public boolean isComparator(Block var1) {
        return var1 == this.getPoweredState(this.getDefaultState()).getBlock() || var1 == this.getUnpoweredState(this.getDefaultState()).getBlock();
    }

    public boolean isTargetNotAligned(World var1, BlockPos var2, BlockState var3) {
        Direction var4 = ((Direction)var3.get(FACING)).getOpposite();
        BlockPos var5 = var2.offset(var4);
        return isRedstoneGate(var1.getBlockState(var5).getBlock()) ? var1.getBlockState(var5).get(FACING) != var4 : false;
    }

    protected int getUpdateDelay(BlockState var1) {
        return this.getUpdateDelayInternal(var1);
    }

    protected abstract int getUpdateDelayInternal(BlockState state);

    protected abstract BlockState getPoweredState(BlockState state);

    protected abstract BlockState getUnpoweredState(BlockState state);

    @Override
    public boolean isEqualTo(Block var1) {
        return this.isComparator(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public RenderLayer getRenderLayerType() {
        return RenderLayer.CUTOUT;
    }
}

