package net.minecraft.entity.ai.goal;

import java.util.Random;
import net.minecraft.entity.PathAwareEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class EscapeSunlightGoal extends Goal {
    private PathAwareEntity mob;
    private double targetX;
    private double targetY;
    private double targetZ;
    private float field_3489;
    private World world;

    public EscapeSunlightGoal(PathAwareEntity var1, float var2) {
        this.mob = var1;
        this.field_3489 = var2;
        this.world = var1.world;
        this.setCategoryBits(1);
    }

    @Override
    public boolean canStart() {
        if (!this.world.isDay()) {
            return false;
        }

        if (!this.mob.isOnFire()) {
            return false;
        }

        if (!this.world.isAboveHighestBlock(MathHelper.floor(this.mob.x), (int)this.mob.boundingBox.minY, MathHelper.floor(this.mob.z))) {
            return false;
        }

        Vec3d var1 = this.locateShadedPos();
        if (var1 == null) {
            return false;
        }

        this.targetX = var1.x;
        this.targetY = var1.y;
        this.targetZ = var1.z;
        return true;
    }

    @Override
    public boolean shouldContinue() {
        return !this.mob.getNavigation().isIdle();
    }

    @Override
    public void start() {
        this.mob.getNavigation().method_2773(this.targetX, this.targetY, this.targetZ, this.field_3489);
    }

    private Vec3d locateShadedPos() {
        Random var1 = this.mob.method_2618();

        for (int var2 = 0; var2 < 10; var2++) {
            int var3 = MathHelper.floor(this.mob.x + var1.nextInt(20) - 10.0);
            int var4 = MathHelper.floor(this.mob.boundingBox.minY + var1.nextInt(6) - 3.0);
            int var5 = MathHelper.floor(this.mob.z + var1.nextInt(20) - 10.0);
            if (!this.world.isAboveHighestBlock(var3, var4, var5) && this.mob.method_2683(var3, var4, var5) < 0.0F) {
                return this.world.getVectorPool().getOrCreate(var3, var4, var5);
            }
        }

        return null;
    }
}

