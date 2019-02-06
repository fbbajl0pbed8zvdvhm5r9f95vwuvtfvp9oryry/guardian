package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.unmapped.C_27478844;
import net.minecraft.unmapped.C_36462708;
import net.minecraft.unmapped.C_47379217;
import net.minecraft.unmapped.C_82176092;
import net.minecraft.unmapped.C_89347655;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class RainSplashParticle extends C_36462708 {
    protected RainSplashParticle(World world, double d, double e, double f) {
        super(world, d, e, f, 0.0, 0.0, 0.0);
        this.velocityX *= 0.3F;
        this.velocityY = Math.random() * 0.2F + 0.1F;
        this.velocityZ *= 0.3F;
        this.setShape(0.01F, 0.01F);
        this.gravity = 0.06F;
        this.lifetime = (int)(8.0 / (Math.random() * 0.8 + 0.2));
    }

    @Override
    public C_47379217 m_14529142() {
        return C_47379217.f_61215766;
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        if (this.lifetime-- <= 0) {
            this.remove();
        } else {
            this.velocityY = this.velocityY - this.gravity;
            this.move(this.velocityX, this.velocityY, this.velocityZ);
            this.velocityX *= 0.98F;
            this.velocityY *= 0.98F;
            this.velocityZ *= 0.98F;
            if (this.onGround) {
                if (Math.random() < 0.5) {
                    this.remove();
                }

                this.velocityX *= 0.7F;
                this.velocityZ *= 0.7F;
            }

            BlockPos blockPos = new BlockPos(this.x, this.y, this.z);
            double d = Math.max(
                this.world
                    .getBlockState(blockPos)
                    .getCollisionShape(this.world, blockPos)
                    .getEndingCoord(Direction.Axis.Y, this.x - blockPos.getX(), this.z - blockPos.getZ()),
                this.world.getFluidState(blockPos).getHeight(this.world, blockPos)
            );
            if (d > 0.0 && this.y < blockPos.getY() + d) {
                this.remove();
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final C_89347655 f_02574106;

        public Factory(C_82176092 c_82176092) {
            this.f_02574106 = c_82176092.m_25969236(C_27478844.f_26394097);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            RainSplashParticle rainSplashParticle = new RainSplashParticle(world, d, e, f);
            rainSplashParticle.m_63049113(this.f_02574106);
            return rainSplashParticle;
        }
    }
}

