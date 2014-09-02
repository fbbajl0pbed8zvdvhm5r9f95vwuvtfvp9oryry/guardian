package net.minecraft.entity.ai.pathing;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class MobNavigation extends EntityNavigation {
    protected LandPathNodeMaker nodeMaker;
    private boolean avoidSunlight;

    public MobNavigation(MobEntity var1, World var2) {
        super(var1, var2);
    }

    @Override
    protected PathNodeNavigator createNavigator() {
        this.nodeMaker = new LandPathNodeMaker();
        this.nodeMaker.setCanEnterOpenDoors(true);
        return new PathNodeNavigator(this.nodeMaker);
    }

    @Override
    protected boolean isAtValidPosition() {
        return this.mob.onGround
            || this.canSwim() && this.isInLiquid()
            || this.mob.hasVehicle() && this.mob instanceof ZombieEntity && this.mob.vehicle instanceof ChickenEntity;
    }

    @Override
    protected Vec3d getPos() {
        return new Vec3d(this.mob.x, this.getPathfindingY(), this.mob.z);
    }

    private int getPathfindingY() {
        if (this.mob.isTouchingWater() && this.canSwim()) {
            int var1 = (int)this.mob.getBoundingBox().minY;
            Block var2 = this.world.getBlockState(new BlockPos(MathHelper.floor(this.mob.x), var1, MathHelper.floor(this.mob.z))).getBlock();
            int var3 = 0;

            while (var2 == Blocks.FLOWING_WATER || var2 == Blocks.WATER) {
                var2 = this.world.getBlockState(new BlockPos(MathHelper.floor(this.mob.x), ++var1, MathHelper.floor(this.mob.z))).getBlock();
                if (++var3 > 16) {
                    return (int)this.mob.getBoundingBox().minY;
                }
            }

            return var1;
        } else {
            return (int)(this.mob.getBoundingBox().minY + 0.5);
        }
    }

    @Override
    protected void adjustPath() {
        super.adjustPath();
        if (this.avoidSunlight) {
            if (this.world
                .hasDirectSunlight(new BlockPos(MathHelper.floor(this.mob.x), (int)(this.mob.getBoundingBox().minY + 0.5), MathHelper.floor(this.mob.z)))) {
                return;
            }

            for (int var1 = 0; var1 < this.currentPath.getNodeCount(); var1++) {
                PathNode var2 = this.currentPath.getNode(var1);
                if (this.world.hasDirectSunlight(new BlockPos(var2.posX, var2.posY, var2.posZ))) {
                    this.currentPath.setNodeCount(var1 - 1);
                    return;
                }
            }
        }
    }

    @Override
    protected boolean canPathDirectlyThrough(Vec3d var1, Vec3d var2, int var3, int var4, int var5) {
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
        if (!this.allVisibleAreSafe(var6, (int)var1.y, var7, var3, var4, var5, var1, var8, var10)) {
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

            if (!this.allVisibleAreSafe(var6, (int)var1.y, var7, var3, var4, var5, var1, var8, var10)) {
                return false;
            }
        }

        return true;
    }

    private boolean allVisibleAreSafe(int var1, int var2, int var3, int var4, int var5, int var6, Vec3d var7, double var8, double var10) {
        int var12 = var1 - var4 / 2;
        int var13 = var3 - var6 / 2;
        if (!this.allVisibleArePassable(var12, var2, var13, var4, var5, var6, var7, var8, var10)) {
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

                    if (var21 == Material.WATER && !this.mob.isTouchingWater()) {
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

    /**
     * Checks whether all blocks in the box which are visible (in front of) the mob can be pathed through
     */
    private boolean allVisibleArePassable(int var1, int var2, int var3, int var4, int var5, int var6, Vec3d var7, double var8, double var10) {
        for (BlockPos var13 : BlockPos.iterate(new BlockPos(var1, var2, var3), new BlockPos(var1 + var4 - 1, var2 + var5 - 1, var3 + var6 - 1))) {
            double var14 = var13.getX() + 0.5 - var7.x;
            double var16 = var13.getZ() + 0.5 - var7.z;
            if (!(var14 * var8 + var16 * var10 < 0.0)) {
                Block var18 = this.world.getBlockState(var13).getBlock();
                if (!var18.blocksMovement(this.world, var13)) {
                    return false;
                }
            }
        }

        return true;
    }

    public void method_11027(boolean var1) {
        this.nodeMaker.method_9300(var1);
    }

    public boolean method_11032() {
        return this.nodeMaker.method_9303();
    }

    public void setCanPathThroughDoors(boolean var1) {
        this.nodeMaker.setCanOpenDoors(var1);
    }

    public void setCanEnterOpenDoors(boolean var1) {
        this.nodeMaker.setCanEnterOpenDoors(var1);
    }

    public boolean canEnterOpenDoors() {
        return this.nodeMaker.canEnterOpenDoors();
    }

    public void setCanSwim(boolean var1) {
        this.nodeMaker.setCanSwim(var1);
    }

    public boolean canSwim() {
        return this.nodeMaker.canSwim();
    }

    public void setAvoidSunlight(boolean var1) {
        this.avoidSunlight = var1;
    }
}

