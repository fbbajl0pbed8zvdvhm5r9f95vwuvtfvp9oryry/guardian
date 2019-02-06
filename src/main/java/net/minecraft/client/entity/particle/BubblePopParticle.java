package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.unmapped.C_27478844;
import net.minecraft.unmapped.C_36462708;
import net.minecraft.unmapped.C_47379217;
import net.minecraft.unmapped.C_82176092;
import net.minecraft.unmapped.C_89347655;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class BubblePopParticle extends C_36462708 {
    private final C_89347655 f_16399968;

    private BubblePopParticle(World world, double d, double e, double f, double g, double h, double i, C_89347655 c_89347655) {
        super(world, d, e, f);
        this.f_16399968 = c_89347655;
        this.lifetime = 4;
        this.gravity = 0.008F;
        this.velocityX = g;
        this.velocityY = h;
        this.velocityZ = i;
        this.m_74392424(c_89347655);
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            this.velocityY = this.velocityY - this.gravity;
            this.move(this.velocityX, this.velocityY, this.velocityZ);
            this.m_74392424(this.f_16399968);
        }
    }

    @Override
    public C_47379217 m_14529142() {
        return C_47379217.f_61215766;
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final C_89347655 f_44882669;

        public Factory(C_82176092 c_82176092) {
            this.f_44882669 = c_82176092.m_25969236(C_27478844.f_94832429);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new BubblePopParticle(world, d, e, f, g, h, i, this.f_44882669);
        }
    }
}

