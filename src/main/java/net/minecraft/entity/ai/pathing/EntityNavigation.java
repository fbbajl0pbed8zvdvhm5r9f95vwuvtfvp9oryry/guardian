package net.minecraft.entity.ai.pathing;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class EntityNavigation {
    private MobEntity mob;
    private World world;
    private Path currentPath;
    private double speed;
    private EntityAttributeInstance followRange;
    private boolean field_3649;
    private int tickCount;
    private int pathStartTime;
    private Vec3d pathStartPos = Vec3d.of(0.0, 0.0, 0.0);
    private boolean field_3653 = true;
    private boolean field_3654;
    private boolean field_3655;
    private boolean field_3656;

    public EntityNavigation(MobEntity var1, World var2) {
        this.mob = var1;
        this.world = var2;
        this.followRange = var1.initializeAttribute(EntityAttributes.GENERIC_FOLLOW_RANGE);
    }

    public void method_2780(boolean var1) {
        this.field_3655 = var1;
    }

    public boolean method_2771() {
        return this.field_3655;
    }

    public void method_2782(boolean var1) {
        this.field_3654 = var1;
    }

    public void method_2784(boolean var1) {
        this.field_3653 = var1;
    }

    public boolean method_2783() {
        return this.field_3654;
    }

    public void method_2786(boolean var1) {
        this.field_3649 = var1;
    }

    public void setSpeed(double var1) {
        this.speed = var1;
    }

    public void method_2788(boolean var1) {
        this.field_3656 = var1;
    }

    public float getFollowRange() {
        return (float)this.followRange.getValue();
    }

    public Path findPathTo(double var1, double var3, double var5) {
        return !this.isAtValidPosition()
            ? null
            : this.world
                .method_3632(
                    this.mob,
                    MathHelper.floor(var1),
                    (int)var3,
                    MathHelper.floor(var5),
                    this.getFollowRange(),
                    this.field_3653,
                    this.field_3654,
                    this.field_3655,
                    this.field_3656
                );
    }

    public boolean startMovingTo(double var1, double var3, double var5, double var7) {
        Path var9 = this.findPathTo(MathHelper.floor(var1), (int)var3, MathHelper.floor(var5));
        return this.startMovingAlong(var9, var7);
    }

    public Path findPathTo(Entity var1) {
        return !this.isAtValidPosition()
            ? null
            : this.world.method_3635(this.mob, var1, this.getFollowRange(), this.field_3653, this.field_3654, this.field_3655, this.field_3656);
    }

    public boolean startMovingTo(Entity var1, double var2) {
        Path var4 = this.findPathTo(var1);
        return var4 != null ? this.startMovingAlong(var4, var2) : false;
    }

    public boolean startMovingAlong(Path var1, double var2) {
        if (var1 == null) {
            this.currentPath = null;
            return false;
        }

        if (!var1.equalsPath(this.currentPath)) {
            this.currentPath = var1;
        }

        if (this.field_3649) {
            this.adjustPath();
        }

        if (this.currentPath.getNodeCount() == 0) {
            return false;
        }

        this.speed = var2;
        Vec3d var4 = this.getPos();
        this.pathStartTime = this.tickCount;
        this.pathStartPos.x = var4.x;
        this.pathStartPos.y = var4.y;
        this.pathStartPos.z = var4.z;
        return true;
    }

    public Path getCurrentPath() {
        return this.currentPath;
    }

    public void tick() {
        this.tickCount++;
        if (!this.isIdle()) {
            if (this.isAtValidPosition()) {
                this.continueFollowingPath();
            }

            if (!this.isIdle()) {
                Vec3d var1 = this.currentPath.getCurrentPosition(this.mob);
                if (var1 != null) {
                    this.mob.getMotionHelper().moveTo(var1.x, var1.y, var1.z, this.speed);
                }
            }
        }
    }

    private void continueFollowingPath() {
        Vec3d var1 = this.getPos();
        int var2 = this.currentPath.getNodeCount();

        for (int var3 = this.currentPath.getCurrentNode(); var3 < this.currentPath.getNodeCount(); var3++) {
            if (this.currentPath.getNode(var3).posY != (int)var1.y) {
                var2 = var3;
                break;
            }
        }

        float var8 = this.mob.width * this.mob.width;

        for (int var4 = this.currentPath.getCurrentNode(); var4 < var2; var4++) {
            if (var1.squaredDistanceTo(this.currentPath.getNodePosition(this.mob, var4)) < var8) {
                this.currentPath.setCurrentNode(var4 + 1);
            }
        }

        int var9 = MathHelper.ceil(this.mob.width);
        int var5 = (int)this.mob.height + 1;
        int var6 = var9;

        for (int var7 = var2 - 1; var7 >= this.currentPath.getCurrentNode(); var7--) {
            if (this.canPathDirectlyThrough(var1, this.currentPath.getNodePosition(this.mob, var7), var9, var5, var6)) {
                this.currentPath.setCurrentNode(var7);
                break;
            }
        }

        if (this.tickCount - this.pathStartTime > 100) {
            if (var1.squaredDistanceTo(this.pathStartPos) < 2.25) {
                this.stop();
            }

            this.pathStartTime = this.tickCount;
            this.pathStartPos.x = var1.x;
            this.pathStartPos.y = var1.y;
            this.pathStartPos.z = var1.z;
        }
    }

    public boolean isIdle() {
        return this.currentPath == null || this.currentPath.isFinished();
    }

    public void stop() {
        this.currentPath = null;
    }

    private Vec3d getPos() {
        return this.world.method_22399().method_22408(this.mob.x, this.method_2793(), this.mob.z);
    }

    private int method_2793() {
        if (this.mob.isTouchingWater() && this.field_3656) {
            int var1 = (int)this.mob.boundingBox.minY;
            Block var2 = this.world.getBlock(MathHelper.floor(this.mob.x), var1, MathHelper.floor(this.mob.z));
            int var3 = 0;

            while (var2 == Blocks.FLOWING_WATER || var2 == Blocks.WATER) {
                var2 = this.world.getBlock(MathHelper.floor(this.mob.x), ++var1, MathHelper.floor(this.mob.z));
                if (++var3 > 16) {
                    return (int)this.mob.boundingBox.minY;
                }
            }

            return var1;
        } else {
            return (int)(this.mob.boundingBox.minY + 0.5);
        }
    }

    private boolean isAtValidPosition() {
        return this.mob.onGround
            || this.field_3656 && this.isInLiquid()
            || this.mob.hasVehicle() && this.mob instanceof ZombieEntity && this.mob.vehicle instanceof ChickenEntity;
    }

    private boolean isInLiquid() {
        return this.mob.isTouchingWater() || this.mob.method_2469();
    }

    private void adjustPath() {
        if (!this.world.isAboveHighestBlock(MathHelper.floor(this.mob.x), (int)(this.mob.boundingBox.minY + 0.5), MathHelper.floor(this.mob.z))) {
            for (int var1 = 0; var1 < this.currentPath.getNodeCount(); var1++) {
                PathNode var2 = this.currentPath.getNode(var1);
                if (this.world.isAboveHighestBlock(var2.posX, var2.posY, var2.posZ)) {
                    this.currentPath.setNodeCount(var1 - 1);
                    return;
                }
            }
        }
    }

    private boolean canPathDirectlyThrough(Vec3d var1, Vec3d var2, int var3, int var4, int var5) {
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
        if (!this.method_2775(var6, (int)var1.y, var7, var3, var4, var5, var1, var8, var10)) {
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

            if (!this.method_2775(var6, (int)var1.y, var7, var3, var4, var5, var1, var8, var10)) {
                return false;
            }
        }

        return true;
    }

    private boolean method_2775(int var1, int var2, int var3, int var4, int var5, int var6, Vec3d var7, double var8, double var10) {
        int var12 = var1 - var4 / 2;
        int var13 = var3 - var6 / 2;
        if (!this.method_2781(var12, var2, var13, var4, var5, var6, var7, var8, var10)) {
            return false;
        }

        for (int var14 = var12; var14 < var12 + var4; var14++) {
            for (int var15 = var13; var15 < var13 + var6; var15++) {
                double var16 = var14 + 0.5 - var7.x;
                double var18 = var15 + 0.5 - var7.z;
                if (!(var16 * var8 + var18 * var10 < 0.0)) {
                    Block var20 = this.world.getBlock(var14, var2 - 1, var15);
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

    private boolean method_2781(int var1, int var2, int var3, int var4, int var5, int var6, Vec3d var7, double var8, double var10) {
        for (int var12 = var1; var12 < var1 + var4; var12++) {
            for (int var13 = var2; var13 < var2 + var5; var13++) {
                for (int var14 = var3; var14 < var3 + var6; var14++) {
                    double var15 = var12 + 0.5 - var7.x;
                    double var17 = var14 + 0.5 - var7.z;
                    if (!(var15 * var8 + var17 * var10 < 0.0)) {
                        Block var19 = this.world.getBlock(var12, var13, var14);
                        if (!var19.method_446(this.world, var12, var13, var14)) {
                            return false;
                        }
                    }
                }
            }
        }

        return true;
    }
}

