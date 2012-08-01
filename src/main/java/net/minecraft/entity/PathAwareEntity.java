package net.minecraft.entity;

import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public abstract class PathAwareEntity extends MobEntity {
    private Path field_3418;
    protected Entity field_3415;
    protected boolean field_3416 = false;
    protected int field_3417 = 0;

    public PathAwareEntity(World var1) {
        super(var1);
    }

    protected boolean method_2687() {
        return false;
    }

    @Override
    protected void method_2635() {
        this.world.profiler.push("ai");
        if (this.field_3417 > 0) {
            this.field_3417--;
        }

        this.field_3416 = this.method_2687();
        float var1 = 16.0F;
        if (this.field_3415 == null) {
            this.field_3415 = this.method_2689();
            if (this.field_3415 != null) {
                this.field_3418 = this.world.method_3635(this, this.field_3415, var1, true, false, false, true);
            }
        } else if (this.field_3415.isAlive()) {
            float var2 = this.field_3415.distanceTo(this);
            if (this.method_2673(this.field_3415)) {
                this.method_2685(this.field_3415, var2);
            }
        } else {
            this.field_3415 = null;
        }

        this.world.profiler.pop();
        if (this.field_3416 || this.field_3415 == null || this.field_3418 != null && this.random.nextInt(20) != 0) {
            if (!this.field_3416
                && (this.field_3418 == null && this.random.nextInt(180) == 0 || this.random.nextInt(120) == 0 || this.field_3417 > 0)
                && this.mobTicks < 100) {
                this.method_2688();
            }
        } else {
            this.field_3418 = this.world.method_3635(this, this.field_3415, var1, true, false, false, true);
        }

        int var21 = MathHelper.floor(this.boundingBox.minY + 0.5);
        boolean var3 = this.isTouchingWater();
        boolean var4 = this.method_2469();
        this.pitch = 0.0F;
        if (this.field_3418 != null && this.random.nextInt(100) != 0) {
            this.world.profiler.push("followpath");
            Vec3d var5 = this.field_3418.getCurrentPosition(this);
            double var6 = this.width * 2.0F;

            while (var5 != null && var5.squaredDistanceTo(this.x, var5.y, this.z) < var6 * var6) {
                this.field_3418.next();
                if (this.field_3418.isFinished()) {
                    var5 = null;
                    this.field_3418 = null;
                } else {
                    var5 = this.field_3418.getCurrentPosition(this);
                }
            }

            this.field_3350 = false;
            if (var5 != null) {
                double var8 = var5.x - this.x;
                double var10 = var5.z - this.z;
                double var12 = var5.y - var21;
                float var14 = (float)(Math.atan2(var10, var8) * 180.0 / (float) Math.PI) - 90.0F;
                float var15 = MathHelper.wrapDegrees(var14 - this.yaw);
                this.field_3348 = this.field_3352;
                if (var15 > 30.0F) {
                    var15 = 30.0F;
                }

                if (var15 < -30.0F) {
                    var15 = -30.0F;
                }

                this.yaw += var15;
                if (this.field_3416 && this.field_3415 != null) {
                    double var16 = this.field_3415.x - this.x;
                    double var18 = this.field_3415.z - this.z;
                    float var20 = this.yaw;
                    this.yaw = (float)(Math.atan2(var18, var16) * 180.0 / (float) Math.PI) - 90.0F;
                    var15 = (var20 - this.yaw + 90.0F) * (float) Math.PI / 180.0F;
                    this.field_3347 = -MathHelper.sin(var15) * this.field_3348 * 1.0F;
                    this.field_3348 = MathHelper.cos(var15) * this.field_3348 * 1.0F;
                }

                if (var12 > 0.0) {
                    this.field_3350 = true;
                }
            }

            if (this.field_3415 != null) {
                this.lookAtEntity(this.field_3415, 30.0F, 30.0F);
            }

            if (this.horizontalCollision && !this.shouldContinue()) {
                this.field_3350 = true;
            }

            if (this.random.nextFloat() < 0.8F && (var3 || var4)) {
                this.field_3350 = true;
            }

            this.world.profiler.pop();
        } else {
            super.method_2635();
            this.field_3418 = null;
        }
    }

    protected void method_2688() {
        this.world.profiler.push("stroll");
        boolean var1 = false;
        int var2 = -1;
        int var3 = -1;
        int var4 = -1;
        float var5 = -99999.0F;

        for (int var6 = 0; var6 < 10; var6++) {
            int var7 = MathHelper.floor(this.x + this.random.nextInt(13) - 6.0);
            int var8 = MathHelper.floor(this.y + this.random.nextInt(7) - 3.0);
            int var9 = MathHelper.floor(this.z + this.random.nextInt(13) - 6.0);
            float var10 = this.method_2683(var7, var8, var9);
            if (var10 > var5) {
                var5 = var10;
                var2 = var7;
                var3 = var8;
                var4 = var9;
                var1 = true;
            }
        }

        if (var1) {
            this.field_3418 = this.world.method_3632(this, var2, var3, var4, 10.0F, true, false, false, true);
        }

        this.world.profiler.pop();
    }

    protected void method_2685(Entity var1, float var2) {
    }

    public float method_2683(int var1, int var2, int var3) {
        return 0.0F;
    }

    protected Entity method_2689() {
        return null;
    }

    @Override
    public boolean canSpawn() {
        int var1 = MathHelper.floor(this.x);
        int var2 = MathHelper.floor(this.boundingBox.minY);
        int var3 = MathHelper.floor(this.z);
        return super.canSpawn() && this.method_2683(var1, var2, var3) >= 0.0F;
    }

    public boolean shouldContinue() {
        return this.field_3418 != null;
    }

    public void method_2684(Path var1) {
        this.field_3418 = var1;
    }

    public Entity method_2691() {
        return this.field_3415;
    }

    public void method_2686(Entity var1) {
        this.field_3415 = var1;
    }

    @Override
    protected float getSpeed() {
        if (this.method_2608()) {
            return 1.0F;
        }

        float var1 = super.getSpeed();
        if (this.field_3417 > 0) {
            var1 *= 2.0F;
        }

        return var1;
    }
}

