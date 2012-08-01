package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class StairsBlock extends Block {
    /**
     * Represents an array of corners that are ignored when performing a ray trace of a
     * straight stairs block.
     * <p>
     * The numbers stored in the inner arrays refer to the following corners that will
     * be ignored:
     * <ul>
     * <li>0 - Lower-North-West</li>
     * <li>1 - Lower-North-East</li>
     * <li>2 - Lower-South-West</li>
     * <li>3 - Lower-South-East</li>
     * <li>4 - Upper-North-West</li>
     * <li>5 - Upper-North-East</li>
     * <li>6 - Upper-South-West</li>
     * <li>7 - Upper-South-East</li>
     * </ul>
     */
    private static final int[][] ignoredCornersByDirection = new int[][]{{2, 6}, {3, 7}, {2, 3}, {6, 7}, {0, 4}, {1, 5}, {0, 1}, {4, 5}};
    private final Block block;
    private final int field_325;
    private boolean isRayTraced = false;
    private int rayTracePass = 0;

    protected StairsBlock(int var1, Block var2, int var3) {
        super(var1, var2.field_439, var2.material);
        this.block = var2;
        this.field_325 = var3;
        this.setStrength(var2.hardness);
        this.setResistance(var2.blastResistance / 3.0F);
        this.setBlockSoundGroup(var2.soundGroup);
        this.method_462(255);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        if (this.isRayTraced) {
            this.setBoundingBox(
                0.5F * (this.rayTracePass % 2),
                0.5F * (this.rayTracePass / 2 % 2),
                0.5F * (this.rayTracePass / 4 % 2),
                0.5F + 0.5F * (this.rayTracePass % 2),
                0.5F + 0.5F * (this.rayTracePass / 2 % 2),
                0.5F + 0.5F * (this.rayTracePass / 4 % 2)
            );
        } else {
            this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getBlockType() {
        return 10;
    }

    @Override
    public void appendCollisionBoxes(World var1, int var2, int var3, int var4, Box var5, List var6, Entity var7) {
        int var8 = var1.getBlockData(var2, var3, var4);
        int var9 = var8 & 3;
        float var10 = 0.0F;
        float var11 = 0.5F;
        float var12 = 0.5F;
        float var13 = 1.0F;
        if ((var8 & 4) != 0) {
            var10 = 0.5F;
            var11 = 1.0F;
            var12 = 0.0F;
            var13 = 0.5F;
        }

        this.setBoundingBox(0.0F, var10, 0.0F, 1.0F, var11, 1.0F);
        super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
        if (var9 == 0) {
            this.setBoundingBox(0.5F, var12, 0.0F, 1.0F, var13, 1.0F);
            super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
        } else if (var9 == 1) {
            this.setBoundingBox(0.0F, var12, 0.0F, 0.5F, var13, 1.0F);
            super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
        } else if (var9 == 2) {
            this.setBoundingBox(0.0F, var12, 0.5F, 1.0F, var13, 1.0F);
            super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
        } else if (var9 == 3) {
            this.setBoundingBox(0.0F, var12, 0.0F, 1.0F, var13, 0.5F);
            super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
        }

        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void spawnParticles(World var1, int var2, int var3, int var4, Random var5) {
        this.block.spawnParticles(var1, var2, var3, var4, var5);
    }

    @Override
    public void onBlockBreakStart(World var1, int var2, int var3, int var4, PlayerEntity var5) {
        this.block.onBlockBreakStart(var1, var2, var3, var4, var5);
    }

    @Override
    public void onDestroyed(World var1, int var2, int var3, int var4, int var5) {
        this.block.onDestroyed(var1, var2, var3, var4, var5);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLight(BlockView var1, int var2, int var3, int var4) {
        return this.block.getLight(var1, var2, var3, var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float method_458(BlockView var1, int var2, int var3, int var4) {
        return this.block.method_458(var1, var2, var3, var4);
    }

    @Override
    public float getBlastResistance(Entity var1) {
        return this.block.getBlastResistance(var1);
    }

    @Override
    public int method_396(int var1, int var2) {
        return this.block.method_396(var1, this.field_325);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_479() {
        return this.block.method_479();
    }

    @Override
    public int method_395(int var1) {
        return this.block.method_396(var1, this.field_325);
    }

    @Override
    public int method_473() {
        return this.block.method_473();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getRenderBoundingBox(World var1, int var2, int var3, int var4) {
        return this.block.getRenderBoundingBox(var1, var2, var3, var4);
    }

    @Override
    public void method_418(World var1, int var2, int var3, int var4, Entity var5, Vec3d var6) {
        this.block.method_418(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public boolean hasCollision() {
        return this.block.hasCollision();
    }

    @Override
    public boolean method_400(int var1, boolean var2) {
        return this.block.method_400(var1, var2);
    }

    @Override
    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        return this.block.canPlaceBlockAt(var1, var2, var3, var4);
    }

    @Override
    public void breakNaturally(World var1, int var2, int var3, int var4) {
        this.onNeighborUpdate(var1, var2, var3, var4, 0);
        this.block.breakNaturally(var1, var2, var3, var4);
    }

    @Override
    public void method_411(World var1, int var2, int var3, int var4, int var5, int var6) {
        this.block.method_411(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public void method_437(World var1, int var2, int var3, int var4, Entity var5) {
        this.block.method_437(var1, var2, var3, var4, var5);
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        this.block.onTick(var1, var2, var3, var4, var5);
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        return this.block.onActivated(var1, var2, var3, var4, var5, 0, 0.0F, 0.0F, 0.0F);
    }

    @Override
    public void method_468(World var1, int var2, int var3, int var4) {
        this.block.method_468(var1, var2, var3, var4);
    }

    @Override
    public void method_419(World var1, int var2, int var3, int var4, MobEntity var5) {
        int var6 = MathHelper.floor(var5.yaw * 4.0F / 360.0F + 0.5) & 3;
        int var7 = var1.getBlockData(var2, var3, var4) & 4;
        if (var6 == 0) {
            var1.method_3672(var2, var3, var4, 2 | var7);
        }

        if (var6 == 1) {
            var1.method_3672(var2, var3, var4, 1 | var7);
        }

        if (var6 == 2) {
            var1.method_3672(var2, var3, var4, 3 | var7);
        }

        if (var6 == 3) {
            var1.method_3672(var2, var3, var4, 0 | var7);
        }
    }

    @Override
    public void method_409(World var1, int var2, int var3, int var4, int var5, float var6, float var7, float var8) {
        if (var5 == 0 || var5 != 1 && var7 > 0.5) {
            int var9 = var1.getBlockData(var2, var3, var4);
            var1.method_3672(var2, var3, var4, var9 | 4);
        }
    }

    @Override
    public BlockHitResult method_414(World var1, int var2, int var3, int var4, Vec3d var5, Vec3d var6) {
        BlockHitResult[] var7 = new BlockHitResult[8];
        int var8 = var1.getBlockData(var2, var3, var4);
        int var9 = var8 & 3;
        boolean var10 = (var8 & 4) == 4;
        int[] var11 = ignoredCornersByDirection[var9 + (var10 ? 4 : 0)];
        this.isRayTraced = true;

        for (int var12 = 0; var12 < 8; var12++) {
            this.rayTracePass = var12;

            for (int var16 : var11) {
                if (var16 == var12) {
                }
            }

            var7[var12] = super.method_414(var1, var2, var3, var4, var5, var6);
        }

        for (int var26 : var11) {
            var7[var26] = null;
        }

        BlockHitResult var22 = null;
        double var24 = 0.0;

        for (BlockHitResult var18 : var7) {
            if (var18 != null) {
                double var19 = var18.pos.squaredDistanceTo(var6);
                if (var19 > var24) {
                    var22 = var18;
                    var24 = var19;
                }
            }
        }

        return var22;
    }
}

