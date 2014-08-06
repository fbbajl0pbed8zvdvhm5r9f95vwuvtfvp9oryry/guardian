package net.minecraft.entity.ai.pathing;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.entity.living.mob.passive.animal.ChickenEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class GroundPathNavigation extends PathNavigation {
    protected WalkNodeEvaluator nodeEvaluator;
    private boolean avoidSunLight;

    public GroundPathNavigation(MobEntity var1, World var2) {
        super(var1, var2);
    }

    @Override
    protected PathFinder createPathFinder() {
        this.nodeEvaluator = new WalkNodeEvaluator();
        this.nodeEvaluator.setCanPassThroughDoors(true);
        return new PathFinder(this.nodeEvaluator);
    }

    @Override
    protected boolean canUpdatePath() {
        return this.mob.onGround
            || this.canFloat() && this.isInLiquid()
            || this.mob.isRiding() && this.mob instanceof ZombieEntity && this.mob.vehicle instanceof ChickenEntity;
    }

    @Override
    protected Vec3d getTempPos() {
        return new Vec3d(this.mob.x, this.getSurfaceY(), this.mob.z);
    }

    private int getSurfaceY() {
        if (this.mob.isInWater() && this.canFloat()) {
            int var1 = (int)this.mob.getShape().minY;
            Block var2 = this.world.getBlockState(new BlockPos(MathHelper.floor(this.mob.x), var1, MathHelper.floor(this.mob.z))).getBlock();
            int var3 = 0;

            while (var2 == Blocks.FLOWING_WATER || var2 == Blocks.WATER) {
                var2 = this.world.getBlockState(new BlockPos(MathHelper.floor(this.mob.x), ++var1, MathHelper.floor(this.mob.z))).getBlock();
                if (++var3 > 16) {
                    return (int)this.mob.getShape().minY;
                }
            }

            return var1;
        } else {
            return (int)(this.mob.getShape().minY + 0.5);
        }
    }

    @Override
    protected void trimPath() {
        super.trimPath();
        if (this.avoidSunLight) {
            if (this.world.hasSkyAccess(new BlockPos(MathHelper.floor(this.mob.x), (int)(this.mob.getShape().minY + 0.5), MathHelper.floor(this.mob.z)))) {
                return;
            }

            for (int var1 = 0; var1 < this.path.length(); var1++) {
                PathNode var2 = this.path.getNode(var1);
                if (this.world.hasSkyAccess(new BlockPos(var2.x, var2.y, var2.z))) {
                    this.path.truncate(var1 - 1);
                    return;
                }
            }
        }
    }

    @Override
    protected boolean canMoveDirectly(Vec3d var1, Vec3d var2, int var3, int var4, int var5) {
        int var6 = MathHelper.floor(var1.x);
        int var7 = MathHelper.floor(var1.z);
        double var8 = var2.x - var1.x;
        double var10 = var2.z - var1.z;
        double var12 = var8 * var8 + var10 * var10;
        if (var12 < 1.0E-8) {
            return false;
        }

        double var14 = 1.0 / Math.sqrt(var12);
        var8 *= var14;
        var10 *= var14;
        var3 += 2;
        var5 += 2;
        if (!this.canWalkOn(var6, (int)var1.y, var7, var3, var4, var5, var1, var8, var10)) {
            return false;
        }

        var3 -= 2;
        var5 -= 2;
        double var16 = 1.0 / Math.abs(var8);
        double var18 = 1.0 / Math.abs(var10);
        double var20 = var6 * 1 - var1.x;
        double var22 = var7 * 1 - var1.z;
        if (var8 >= 0.0) {
            var20++;
        }

        if (var10 >= 0.0) {
            var22++;
        }

        var20 /= var8;
        var22 /= var10;
        int var24 = var8 < 0.0 ? -1 : 1;
        int var25 = var10 < 0.0 ? -1 : 1;
        int var26 = MathHelper.floor(var2.x);
        int var27 = MathHelper.floor(var2.z);
        int var28 = var26 - var6;
        int var29 = var27 - var7;

        while (var28 * var24 > 0 || var29 * var25 > 0) {
            if (var20 < var22) {
                var20 += var16;
                var6 += var24;
                var28 = var26 - var6;
            } else {
                var22 += var18;
                var7 += var25;
                var29 = var27 - var7;
            }

            if (!this.canWalkOn(var6, (int)var1.y, var7, var3, var4, var5, var1, var8, var10)) {
                return false;
            }
        }

        return true;
    }

    private boolean canWalkOn(int var1, int var2, int var3, int var4, int var5, int var6, Vec3d var7, double var8, double var10) {
        int var12 = var1 - var4 / 2;
        int var13 = var3 - var6 / 2;
        if (!this.canWalkAbove(var12, var2, var13, var4, var5, var6, var7, var8, var10)) {
            return false;
        }

        for (int var14 = var12; var14 < var12 + var4; var14++) {
            for (int var15 = var13; var15 < var13 + var6; var15++) {
                double var16 = var14 + 0.5 - var7.x;
                double var18 = var15 + 0.5 - var7.z;
                if (!(var16 * var8 + var18 * var10 < 0.0)) {
                    Block var20 = this.world.getBlockState(new BlockPos(var14, var2 - 1, var15)).getBlock();
                    Material var21 = var20.getMaterial();
                    if (var21 == Material.AIR) {
                        return false;
                    }

                    if (var21 == Material.WATER && !this.mob.isInWater()) {
                        return false;
                    }

                    if (var21 == Material.LAVA) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    private boolean canWalkAbove(int var1, int var2, int var3, int var4, int var5, int var6, Vec3d var7, double var8, double var10) {
        for (BlockPos var13 : BlockPos.iterateRegion(new BlockPos(var1, var2, var3), new BlockPos(var1 + var4 - 1, var2 + var5 - 1, var3 + var6 - 1))) {
            double var14 = var13.getX() + 0.5 - var7.x;
            double var16 = var13.getZ() + 0.5 - var7.z;
            if (!(var14 * var8 + var16 * var10 < 0.0)) {
                Block var18 = this.world.getBlockState(var13).getBlock();
                if (!var18.canWalkThrough(this.world, var13)) {
                    return false;
                }
            }
        }

        return true;
    }

    public void setCanSwim(boolean var1) {
        this.nodeEvaluator.setCanSwim(var1);
    }

    public boolean canSwim() {
        return this.nodeEvaluator.canSwim();
    }

    public void setCanOpenDoors(boolean var1) {
        this.nodeEvaluator.setCanOpenDoors(var1);
    }

    public void setCanPassThroughDoors(boolean var1) {
        this.nodeEvaluator.setCanPassThroughDoors(var1);
    }

    public boolean canPassThroughDoors() {
        return this.nodeEvaluator.canPassThroughDoors();
    }

    public void setCanFloat(boolean var1) {
        this.nodeEvaluator.setCanFloat(var1);
    }

    public boolean canFloat() {
        return this.nodeEvaluator.canFloat();
    }

    public void setAvoidSunLight(boolean var1) {
        this.avoidSunLight = var1;
    }
}

