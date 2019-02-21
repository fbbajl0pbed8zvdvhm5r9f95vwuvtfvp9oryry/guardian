package net.minecraft.entity.living.mob.monster.boss.dragon;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.feature.EndExitPortalFeature;

public class LandingPhase extends AbstractEnderDragonPhaseInstance {
    private Vec3d target;

    public LandingPhase(EnderDragonEntity enderDragonEntity) {
        super(enderDragonEntity);
    }

    @Override
    public void clientTick() {
        Vec3d vec3d = this.dragon.getRotationVectorFromPhase(1.0F).normalize();
        vec3d.rotateY((float) (-Math.PI / 4));
        double d = this.dragon.head.x;
        double e = this.dragon.head.y + this.dragon.head.m_94915055() / 2.0F;
        double f = this.dragon.head.z;

        for (int i = 0; i < 8; i++) {
            Random random = this.dragon.getRandom();
            double g = d + random.nextGaussian() / 2.0;
            double h = e + random.nextGaussian() / 2.0;
            double j = f + random.nextGaussian() / 2.0;
            Vec3d vec3d2 = this.dragon.m_94091929();
            this.dragon
                .world
                .addParticle(ParticleTypes.DRAGON_BREATH, g, h, j, -vec3d.x * 0.08F + vec3d2.x, -vec3d.y * 0.3F + vec3d2.y, -vec3d.z * 0.08F + vec3d2.z);
            vec3d.rotateY((float) (Math.PI / 16));
        }
    }

    @Override
    public void serverTick() {
        if (this.target == null) {
            this.target = new Vec3d(this.dragon.world.getHeight(HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, EndExitPortalFeature.PORTAL_POS));
        }

        if (this.target.squaredDistanceTo(this.dragon.x, this.dragon.y, this.dragon.z) < 1.0) {
            this.dragon.getPhaseManager().getPhase(EnderDragonPhase.SITTING_FLAMING).getFlameCount();
            this.dragon.getPhaseManager().setPhase(EnderDragonPhase.SITTING_SCANNING);
        }
    }

    @Override
    public float getFlightSpeed() {
        return 1.5F;
    }

    @Override
    public float getTurningSpeed() {
        float f = MathHelper.sqrt(Entity.m_23572928(this.dragon.m_94091929())) + 1.0F;
        float g = Math.min(f, 40.0F);
        return g / f;
    }

    @Override
    public void start() {
        this.target = null;
    }

    @Nullable
    @Override
    public Vec3d getTarget() {
        return this.target;
    }

    @Override
    public EnderDragonPhase<LandingPhase> getPhase() {
        return EnderDragonPhase.LANDING;
    }
}

