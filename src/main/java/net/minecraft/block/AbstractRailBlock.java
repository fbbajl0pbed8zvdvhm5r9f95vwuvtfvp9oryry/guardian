package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public abstract class AbstractRailBlock extends Block {
    protected final boolean alwaysStraight;

    public static boolean isRail(World var0, BlockPos var1) {
        return isRail(var0.getBlock(var1));
    }

    public static boolean isRail(Block var0) {
        return var0 == Blocks.RAIL || var0 == Blocks.POWERED_RAIL || var0 == Blocks.DETECTOR_RAIL || var0 == Blocks.ACTIVATOR_RAIL;
    }

    protected AbstractRailBlock(boolean var1) {
        super(Material.DECORATION);
        this.alwaysStraight = var1;
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
        this.setCreativeModeTab(CreativeModeTab.TRANSPORTATION);
    }

    public boolean isAlwaysStraight() {
        return this.alwaysStraight;
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2) {
        return null;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public HitResult rayTrace(World var1, BlockPos var2, Vec3d var3, Vec3d var4) {
        this.updateShape(var1, var2);
        return super.rayTrace(var1, var2, var3, var4);
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        if (var3 >= 2 && var3 <= 5) {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.625F, 1.0F);
        } else {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
        }
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public int getRenderType() {
        return 43;
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 1;
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        return World.hasSolidTop(var1, var2.down());
    }

    @Override
    public void onAdded(World var1, BlockPos var2) {
        if (!var1.isClient) {
            this.updateShape(var1, var2, true);
            if (this.alwaysStraight) {
                this.neighborChanged(var1, var2, this);
            }
        }
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        if (!var1.isClient) {
            int var4 = var1.getBlockMetadata(var2);
            int var5 = var4;
            if (this.alwaysStraight) {
                var5 &= 7;
            }

            boolean var6 = false;
            if (!World.hasSolidTop(var1, var2.down())) {
                var6 = true;
            }

            if (var5 == 2 && !World.hasSolidTop(var1, var2.east())) {
                var6 = true;
            } else if (var5 == 3 && !World.hasSolidTop(var1, var2.west())) {
                var6 = true;
            } else if (var5 == 4 && !World.hasSolidTop(var1, var2.north())) {
                var6 = true;
            } else if (var5 == 5 && !World.hasSolidTop(var1, var2.south())) {
                var6 = true;
            }

            if (var6) {
                this.dropItems(var1, var2, var1.getBlockMetadata(var2), 0);
                var1.removeBlock(var2);
            } else {
                this.updateState(var1, var2, var4, var5, var3);
            }
        }
    }

    protected void updateState(World var1, BlockPos var2, int var3, int var4, Block var5) {
    }

    protected void updateShape(World var1, BlockPos var2, boolean var3) {
        if (!var1.isClient) {
            new AbstractRailBlock__RailNode(this, var1, var2).updateState(var1.hasNeighborSignal(var2), var3);
        }
    }

    @Override
    public int getPistonMoveBehavior() {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, Block var3, int var4) {
        int var5 = var4;
        if (this.alwaysStraight) {
            var5 &= 7;
        }

        super.onRemoved(var1, var2, var3, var4);
        if (var5 >= 2 && var5 <= 5) {
            var1.updateNeighbors(var2.up(), var3);
        }

        if (this.alwaysStraight) {
            var1.updateNeighbors(var2, var3);
            var1.updateNeighbors(var2.down(), var3);
        }
    }
}

