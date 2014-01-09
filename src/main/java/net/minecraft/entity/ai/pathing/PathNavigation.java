package net.minecraft.entity.ai.pathing;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.entity.living.mob.passive.animal.ChickenEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class PathNavigation {
    private MobEntity mob;
    private World world;
    private Path path;
    private double speed;
    private EntityAttributeInstance followRange;
    private boolean avoidSunlight;
    private int ticks;
    private int lastStuckCheckTime;
    private Vec3d lastStuckCheckPos = new Vec3d(0.0, 0.0, 0.0);
    private boolean canWalkThroughDoors = true;
    private boolean canOpenDoors;
    private boolean canFloat;
    private boolean canSwim;

    public PathNavigation(MobEntity var1, World var2) {
        this.mob = var1;
        this.world = var2;
        this.followRange = var1.getAttribute(EntityAttributes.FOLLOW_RANGE);
    }

    public void setCanFloat(boolean var1) {
        this.canFloat = var1;
    }

    public boolean canFloat() {
        return this.canFloat;
    }

    public void setCanOpenDoors(boolean var1) {
        this.canOpenDoors = var1;
    }

    public void setCanWalkThroughDoors(boolean var1) {
        this.canWalkThroughDoors = var1;
    }

    public boolean canOpenDoors() {
        return this.canOpenDoors;
    }

    public void setAvoidSunlight(boolean var1) {
        this.avoidSunlight = var1;
    }

    public void setSpeed(double var1) {
        this.speed = var1;
    }

    public void setCanSwim(boolean var1) {
        this.canSwim = var1;
    }

    public float getFollowRange() {
        return (float)this.followRange.get();
    }

    public Path findPath(double var1, double var3, double var5) {
        return !this.canUpdatePath()
            ? null
            : this.world
                .findPath(
                    this.mob,
                    new BlockPos(MathHelper.floor(var1), (int)var3, MathHelper.floor(var5)),
                    this.getFollowRange(),
                    this.canWalkThroughDoors,
                    this.canOpenDoors,
                    this.canFloat,
                    this.canSwim
                );
    }

    public Path findPath(BlockPos var1) {
        return !this.canUpdatePath()
            ? null
            : this.world.findPath(this.mob, var1, this.getFollowRange(), this.canWalkThroughDoors, this.canOpenDoors, this.canFloat, this.canSwim);
    }

    public boolean moveTo(double var1, double var3, double var5, double var7) {
        Path var9 = this.findPath(MathHelper.floor(var1), (int)var3, MathHelper.floor(var5));
        return this.moveAlong(var9, var7);
    }

    public Path findPath(Entity var1) {
        return !this.canUpdatePath()
            ? null
            : this.world.findPath(this.mob, var1, this.getFollowRange(), this.canWalkThroughDoors, this.canOpenDoors, this.canFloat, this.canSwim);
    }

    public boolean moveTo(Entity var1, double var2) {
        Path var4 = this.findPath(var1);
        return var4 != null ? this.moveAlong(var4, var2) : false;
    }

    public boolean moveAlong(Path var1, double var2) {
        if (var1 == null) {
            this.path = null;
            return false;
        }

        if (!var1.equals(this.path)) {
            this.path = var1;
        }

        if (this.avoidSunlight) {
            this.trimPath();
        }

        if (this.path.length() == 0) {
            return false;
        }

        this.speed = var2;
        Vec3d var4 = this.getTempPos();
        this.lastStuckCheckTime = this.ticks;
        this.lastStuckCheckPos = var4;
        return true;
    }

    public Path getPath() {
        return this.path;
    }

    public void tick() {
        this.ticks++;
        if (!this.isDone()) {
            if (this.canUpdatePath()) {
                this.updatePath();
            }

            if (!this.isDone()) {
                Vec3d var1 = this.path.getCurrentPos(this.mob);
                if (var1 != null) {
                    this.mob.getMovementControl().update(var1.x, var1.y, var1.z, this.speed);
                }
            }
        }
    }

    private void updatePath() {
        Vec3d var1 = this.getTempPos();
        int var2 = this.path.length();

        for (int var3 = this.path.getCurrentIndex(); var3 < this.path.length(); var3++) {
            if (this.path.getNode(var3).y != (int)var1.y) {
                var2 = var3;
                break;
            }
        }

        float var8 = this.mob.width * this.mob.width;

        for (int var4 = this.path.getCurrentIndex(); var4 < var2; var4++) {
            if (var1.squaredDistanceTo(this.path.getPos(this.mob, var4)) < var8) {
                this.path.setCurrentIndex(var4 + 1);
            }
        }

        int var9 = MathHelper.ceil(this.mob.width);
        int var5 = (int)this.mob.height + 1;
        int var6 = var9;

        for (int var7 = var2 - 1; var7 >= this.path.getCurrentIndex(); var7--) {
            if (this.canMoveDirectly(var1, this.path.getPos(this.mob, var7), var9, var5, var6)) {
                this.path.setCurrentIndex(var7);
                break;
            }
        }

        if (this.ticks - this.lastStuckCheckTime > 100) {
            if (var1.squaredDistanceTo(this.lastStuckCheckPos) < 2.25) {
                this.stop();
            }

            this.lastStuckCheckTime = this.ticks;
            this.lastStuckCheckPos = var1;
        }
    }

    public boolean isDone() {
        return this.path == null || this.path.isDone();
    }

    public void stop() {
        this.path = null;
    }

    private Vec3d getTempPos() {
        return new Vec3d(this.mob.x, this.getSurfaceY(), this.mob.z);
    }

    private int getSurfaceY() {
        if (this.mob.isInWater() && this.canSwim) {
            int var1 = (int)this.mob.shape.minY;
            Block var2 = this.world.getBlock(new BlockPos(MathHelper.floor(this.mob.x), var1, MathHelper.floor(this.mob.z)));
            int var3 = 0;

            while (var2 == Blocks.FLOWING_WATER || var2 == Blocks.WATER) {
                var2 = this.world.getBlock(new BlockPos(MathHelper.floor(this.mob.x), ++var1, MathHelper.floor(this.mob.z)));
                if (++var3 > 16) {
                    return (int)this.mob.shape.minY;
                }
            }

            return var1;
        } else {
            return (int)(this.mob.shape.minY + 0.5);
        }
    }

    private boolean canUpdatePath() {
        return this.mob.onGround
            || this.canSwim && this.isInLiquid()
            || this.mob.isRiding() && this.mob instanceof ZombieEntity && this.mob.vehicle instanceof ChickenEntity;
    }

    private boolean isInLiquid() {
        return this.mob.isInWater() || this.mob.isInLava();
    }

    private void trimPath() {
        if (!this.world.hasSkyAccess(new BlockPos(MathHelper.floor(this.mob.x), (int)(this.mob.shape.minY + 0.5), MathHelper.floor(this.mob.z)))) {
            for (int var1 = 0; var1 < this.path.length(); var1++) {
                PathNode var2 = this.path.getNode(var1);
                if (this.world.hasSkyAccess(new BlockPos(var2.x, var2.y, var2.z))) {
                    this.path.truncate(var1 - 1);
                    return;
                }
            }
        }
    }

    private boolean canMoveDirectly(Vec3d var1, Vec3d var2, int var3, int var4, int var5) {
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
                    Block var20 = this.world.getBlock(new BlockPos(var14, var2 - 1, var15));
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
        for (int var12 = var1; var12 < var1 + var4; var12++) {
            for (int var13 = var2; var13 < var2 + var5; var13++) {
                for (int var14 = var3; var14 < var3 + var6; var14++) {
                    double var15 = var12 + 0.5 - var7.x;
                    double var17 = var14 + 0.5 - var7.z;
                    if (!(var15 * var8 + var17 * var10 < 0.0)) {
                        Block var19 = this.world.getBlock(new BlockPos(var12, var13, var14));
                        if (!var19.canWalkThrough(this.world, new BlockPos(var12, var13, var14))) {
                            return false;
                        }
                    }
                }
            }
        }

        return true;
    }
}

