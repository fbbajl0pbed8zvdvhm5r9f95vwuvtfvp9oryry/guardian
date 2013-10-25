package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public abstract class AbstractRailBlock extends Block {
    protected final boolean forbidCurves;

    public static final boolean isRail(World var0, int var1, int var2, int var3) {
        return isRail(var0.getBlock(var1, var2, var3));
    }

    public static final boolean isRail(Block var0) {
        return var0 == Blocks.RAIL || var0 == Blocks.POWERED_RAIL || var0 == Blocks.DETECTOR_RAIL || var0 == Blocks.ACTIVATOR_RAIL;
    }

    protected AbstractRailBlock(boolean var1) {
        super(Material.DECORATION);
        this.forbidCurves = var1;
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
        this.setItemGroup(ItemGroup.TRANSPORTATION);
    }

    public boolean isForbidCurves() {
        return this.forbidCurves;
    }

    @Override
    public Box getBoundingBox(World var1, int var2, int var3, int var4) {
        return null;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public BlockHitResult method_414(World var1, int var2, int var3, int var4, Vec3d var5, Vec3d var6) {
        this.onRender(var1, var2, var3, var4);
        return super.method_414(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4);
        if (var5 >= 2 && var5 <= 5) {
            this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.625F, 1.0F);
        } else {
            this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
        }
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getBlockType() {
        return 9;
    }

    @Override
    public int getDropCount(Random var1) {
        return 1;
    }

    @Override
    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        return World.canBuildOnTopOfBlock(var1, var2, var3 - 1, var4);
    }

    @Override
    public void breakNaturally(World var1, int var2, int var3, int var4) {
        if (!var1.isClient) {
            this.method_4738(var1, var2, var3, var4, true);
            if (this.forbidCurves) {
                this.onNeighborUpdate(var1, var2, var3, var4, this);
            }
        }
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, Block var5) {
        if (!var1.isClient) {
            int var6 = var1.getBlockData(var2, var3, var4);
            int var7 = var6;
            if (this.forbidCurves) {
                var7 &= 7;
            }

            boolean var8 = false;
            if (!World.canBuildOnTopOfBlock(var1, var2, var3 - 1, var4)) {
                var8 = true;
            }

            if (var7 == 2 && !World.canBuildOnTopOfBlock(var1, var2 + 1, var3, var4)) {
                var8 = true;
            }

            if (var7 == 3 && !World.canBuildOnTopOfBlock(var1, var2 - 1, var3, var4)) {
                var8 = true;
            }

            if (var7 == 4 && !World.canBuildOnTopOfBlock(var1, var2, var3, var4 - 1)) {
                var8 = true;
            }

            if (var7 == 5 && !World.canBuildOnTopOfBlock(var1, var2, var3, var4 + 1)) {
                var8 = true;
            }

            if (var8) {
                this.canStayPlaced(var1, var2, var3, var4, var1.getBlockData(var2, var3, var4), 0);
                var1.method_4722(var2, var3, var4);
            } else {
                this.method_4737(var1, var2, var3, var4, var6, var7, var5);
            }
        }
    }

    protected void method_4737(World var1, int var2, int var3, int var4, int var5, int var6, Block var7) {
    }

    protected void method_4738(World var1, int var2, int var3, int var4, boolean var5) {
        if (!var1.isClient) {
            new class_174(this, var1, var2, var3, var4).method_4742(var1.isAnyFacePowered(var2, var3, var4), var5);
        }
    }

    @Override
    public int getPistonInteractionType() {
        return 0;
    }

    @Override
    public void method_411(World var1, int var2, int var3, int var4, Block var5, int var6) {
        int var7 = var6;
        if (this.forbidCurves) {
            var7 &= 7;
        }

        super.method_411(var1, var2, var3, var4, var5, var6);
        if (var7 == 2 || var7 == 3 || var7 == 4 || var7 == 5) {
            var1.notifyOfNeighborChange(var2, var3 + 1, var4, var5);
        }

        if (this.forbidCurves) {
            var1.notifyOfNeighborChange(var2, var3, var4, var5);
            var1.notifyOfNeighborChange(var2, var3 - 1, var4, var5);
        }
    }
}

