package net.minecraft.world.entity.boss.enderdragon.phases;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.phys.Vec3;

public class DragonSittingScanningPhase extends AbstractDragonSittingPhase {
    private static final TargetingConditions CHARGE_TARGETING = (new TargetingConditions()).range(150.0);
    private final TargetingConditions scanTargeting;
    private int scanningTime;

    public DragonSittingScanningPhase(EnderDragon enderDragon) {
        super(enderDragon);
        this.scanTargeting = (new TargetingConditions()).range(20.0).selector((livingEntity) -> {
            return Math.abs(livingEntity.y - enderDragon.y) <= 10.0;
        });
    }

    public void doServerTick() {
        ++this.scanningTime;
        LivingEntity livingEntity = this.dragon.level.getNearestPlayer(this.scanTargeting, this.dragon, this.dragon.x, this.dragon.y, this.dragon.z);
        if (livingEntity != null) {
            if (this.scanningTime > 25) {
                this.dragon.getPhaseManager().setPhase(EnderDragonPhase.SITTING_ATTACKING);
            } else {
                Vec3 vec3 = (new Vec3(livingEntity.x - this.dragon.x, 0.0, livingEntity.z - this.dragon.z)).normalize();
                Vec3 vec32 = (new Vec3((double)Mth.sin(this.dragon.yRot * 0.017453292F), 0.0, (double)(-Mth.cos(this.dragon.yRot * 0.017453292F)))).normalize();
                float f = (float)vec32.dot(vec3);
                float g = (float)(Math.acos((double)f) * 57.2957763671875) + 0.5F;
                if (g < 0.0F || g > 10.0F) {
                    double d = livingEntity.x - this.dragon.head.x;
                    double e = livingEntity.z - this.dragon.head.z;
                    double h = Mth.clamp(Mth.wrapDegrees(180.0 - Mth.atan2(d, e) * 57.2957763671875 - (double)this.dragon.yRot), -100.0, 100.0);
                    EnderDragon var10000 = this.dragon;
                    var10000.yRotA *= 0.8F;
                    float i = Mth.sqrt(d * d + e * e) + 1.0F;
                    float j = i;
                    if (i > 40.0F) {
                        i = 40.0F;
                    }

                    var10000 = this.dragon;
                    var10000.yRotA = (float)((double)var10000.yRotA + h * (double)(0.7F / i / j));
                    var10000 = this.dragon;
                    var10000.yRot += this.dragon.yRotA;
                }
            }
        } else if (this.scanningTime >= 100) {
            livingEntity = this.dragon.level.getNearestPlayer(CHARGE_TARGETING, this.dragon, this.dragon.x, this.dragon.y, this.dragon.z);
            this.dragon.getPhaseManager().setPhase(EnderDragonPhase.TAKEOFF);
            if (livingEntity != null) {
                this.dragon.getPhaseManager().setPhase(EnderDragonPhase.CHARGING_PLAYER);
                ((DragonChargePlayerPhase)this.dragon.getPhaseManager().getPhase(EnderDragonPhase.CHARGING_PLAYER)).setTarget(new Vec3(livingEntity.x, livingEntity.y, livingEntity.z));
            }
        }

    }

    public void begin() {
        this.scanningTime = 0;
    }

    public EnderDragonPhase<DragonSittingScanningPhase> getPhase() {
        return EnderDragonPhase.SITTING_SCANNING;
    }
}

