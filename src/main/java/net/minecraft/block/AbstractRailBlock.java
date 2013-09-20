package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public abstract class AbstractRailBlock extends Block {
    protected final boolean alwaysStraight;

    public static final boolean isRail(World var0, int var1, int var2, int var3) {
        return isRail(var0.getBlock(var1, var2, var3));
    }

    public static final boolean isRail(Block var0) {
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
    public Box getCollisionShape(World var1, int var2, int var3, int var4) {
        return null;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public HitResult rayTrace(World var1, int var2, int var3, int var4, Vec3d var5, Vec3d var6) {
        this.updateShape(var1, var2, var3, var4);
        return super.rayTrace(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4);
        if (var5 >= 2 && var5 <= 5) {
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
        return 9;
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 1;
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4) {
        return World.hasSolidTop(var1, var2, var3 - 1, var4);
    }

    @Override
    public void onAdded(World var1, int var2, int var3, int var4) {
        if (!var1.isMultiplayer) {
            this.updateShape(var1, var2, var3, var4, true);
            if (this.alwaysStraight) {
                this.neighborChanged(var1, var2, var3, var4, this);
            }
        }
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, Block var5) {
        if (!var1.isMultiplayer) {
            int var6 = var1.getBlockMetadata(var2, var3, var4);
            int var7 = var6;
            if (this.alwaysStraight) {
                var7 &= 7;
            }

            boolean var8 = false;
            if (!World.hasSolidTop(var1, var2, var3 - 1, var4)) {
                var8 = true;
            }

            if (var7 == 2 && !World.hasSolidTop(var1, var2 + 1, var3, var4)) {
                var8 = true;
            }

            if (var7 == 3 && !World.hasSolidTop(var1, var2 - 1, var3, var4)) {
                var8 = true;
            }

            if (var7 == 4 && !World.hasSolidTop(var1, var2, var3, var4 - 1)) {
                var8 = true;
            }

            if (var7 == 5 && !World.hasSolidTop(var1, var2, var3, var4 + 1)) {
                var8 = true;
            }

            if (var8) {
                this.dropItems(var1, var2, var3, var4, var1.getBlockMetadata(var2, var3, var4), 0);
                var1.removeBlock(var2, var3, var4);
            } else {
                this.updateState(var1, var2, var3, var4, var6, var7, var5);
            }
        }
    }

    protected void updateState(World var1, int var2, int var3, int var4, int var5, int var6, Block var7) {
    }

    protected void updateShape(World var1, int var2, int var3, int var4, boolean var5) {
        if (!var1.isMultiplayer) {
            new AbstractRailBlock__RailNode(this, var1, var2, var3, var4).updateState(var1.hasNeighborSignal(var2, var3, var4), var5);
        }
    }

    @Override
    public int getPistonMoveBehavior() {
        return 0;
    }

    @Override
    public void onRemoved(World var1, int var2, int var3, int var4, Block var5, int var6) {
        int var7 = var6;
        if (this.alwaysStraight) {
            var7 &= 7;
        }

        super.onRemoved(var1, var2, var3, var4, var5, var6);
        if (var7 == 2 || var7 == 3 || var7 == 4 || var7 == 5) {
            var1.updateNeighbors(var2, var3 + 1, var4, var5);
        }

        if (this.alwaysStraight) {
            var1.updateNeighbors(var2, var3, var4, var5);
            var1.updateNeighbors(var2, var3 - 1, var4, var5);
        }
    }
}

