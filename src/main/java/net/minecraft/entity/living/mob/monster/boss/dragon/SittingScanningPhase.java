package net.minecraft.entity.living.mob.monster.boss.dragon;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.unmapped.C_33411697;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class SittingScanningPhase extends SittingPhase {
    private static final C_33411697 f_38810327 = new C_33411697().m_19840068(150.0);
    private final C_33411697 f_95440639;
    private int sittingTime;

    public SittingScanningPhase(EnderDragonEntity enderDragonEntity) {
        super(enderDragonEntity);
        this.f_95440639 = new C_33411697().m_19840068(20.0).m_83486930(livingEntity -> Math.abs(livingEntity.y - enderDragonEntity.y) <= 10.0);
    }

    @Override
    public void serverTick() {
        this.sittingTime++;
        LivingEntity livingEntity = this.dragon.world.m_36344344(this.f_95440639, this.dragon, this.dragon.x, this.dragon.y, this.dragon.z);
        if (livingEntity != null) {
            if (this.sittingTime > 25) {
                this.dragon.getPhaseManager().setPhase(EnderDragonPhase.SITTING_ATTACKING);
            } else {
                Vec3d vec3d = new Vec3d(livingEntity.x - this.dragon.x, 0.0, livingEntity.z - this.dragon.z).normalize();
                Vec3d vec3d2 = new Vec3d(
                        MathHelper.sin(this.dragon.yaw * (float) (Math.PI / 180.0)), 0.0, -MathHelper.cos(this.dragon.yaw * (float) (Math.PI / 180.0))
                    )
                    .normalize();
                float f = (float)vec3d2.dot(vec3d);
                float g = (float)(Math.acos(f) * 180.0F / (float)Math.PI) + 0.5F;
                if (g < 0.0F || g > 10.0F) {
                    double d = livingEntity.x - this.dragon.head.x;
                    double e = livingEntity.z - this.dragon.head.z;
                    double h = MathHelper.clamp(
                        MathHelper.wrapDegrees(180.0 - MathHelper.fastAtan2(d, e) * 180.0F / (float)Math.PI - this.dragon.yaw), -100.0, 100.0
                    );
                    this.dragon.rotationSpeed *= 0.8F;
                    float i = MathHelper.sqrt(d * d + e * e) + 1.0F;
                    float j = i;
                    if (i > 40.0F) {
                        i = 40.0F;
                    }

                    this.dragon.rotationSpeed = (float)(this.dragon.rotationSpeed + h * (0.7F / i / j));
                    this.dragon.yaw = this.dragon.yaw + this.dragon.rotationSpeed;
                }
            }
        } else if (this.sittingTime >= 100) {
            livingEntity = this.dragon.world.m_36344344(f_38810327, this.dragon, this.dragon.x, this.dragon.y, this.dragon.z);
            this.dragon.getPhaseManager().setPhase(EnderDragonPhase.TAKEOFF);
            if (livingEntity != null) {
                this.dragon.getPhaseManager().setPhase(EnderDragonPhase.CHARGING_PLAYER);
                this.dragon.getPhaseManager().getPhase(EnderDragonPhase.CHARGING_PLAYER).setTarget(new Vec3d(livingEntity.x, livingEntity.y, livingEntity.z));
            }
        }
    }

    @Override
    public void start() {
        this.sittingTime = 0;
    }

    @Override
    public EnderDragonPhase<SittingScanningPhase> getPhase() {
        return EnderDragonPhase.SITTING_SCANNING;
    }
}

