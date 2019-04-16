package net.minecraft.entity.ai.goal;

import java.util.EnumSet;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class EscapeSunlightGoal extends Goal {
    protected final PathFinderMobEntity entity;
    private double targetX;
    private double targetY;
    private double targetZ;
    private final double speed;
    private final World world;

    public EscapeSunlightGoal(PathFinderMobEntity pathFinderMobEntity, double d) {
        this.entity = pathFinderMobEntity;
        this.speed = d;
        this.world = pathFinderMobEntity.world;
        this.setControls(EnumSet.of(Goal.C_6614172.f_0740888));
    }

    @Override
    public boolean canStart() {
        if (this.entity.getAttackTarget() != null) {
            return false;
        } else if (!this.world.isSunny()) {
            return false;
        } else if (!this.entity.isOnFire()) {
            return false;
        } else if (!this.world.hasSkyAccess(new BlockPos(this.entity.x, this.entity.getShape().minY, this.entity.z))) {
            return false;
        } else {
            return !this.entity.getEquipment(EquipmentSlot.HEAD).isEmpty() ? false : this.m_8813593();
        }
    }

    protected boolean m_8813593() {
        Vec3d vec3d = this.getShadedLocationPos();
        if (vec3d == null) {
            return false;
        }

        this.targetX = vec3d.x;
        this.targetY = vec3d.y;
        this.targetZ = vec3d.z;
        return true;
    }

    @Override
    public boolean shouldContinue() {
        return !this.entity.getNavigation().isDone();
    }

    @Override
    public void start() {
        this.entity.getNavigation().moveTo(this.targetX, this.targetY, this.targetZ, this.speed);
    }

    @Nullable
    protected Vec3d getShadedLocationPos() {
        Random random = this.entity.getRandom();
        BlockPos blockPos = new BlockPos(this.entity.x, this.entity.getShape().minY, this.entity.z);

        for (int i = 0; i < 10; i++) {
            BlockPos blockPos2 = blockPos.add(random.nextInt(20) - 10, random.nextInt(6) - 3, random.nextInt(20) - 10);
            if (!this.world.hasSkyAccess(blockPos2) && this.entity.m_1135392(blockPos2) < 0.0F) {
                return new Vec3d(blockPos2.getX(), blockPos2.getY(), blockPos2.getZ());
            }
        }

        return null;
    }
}

