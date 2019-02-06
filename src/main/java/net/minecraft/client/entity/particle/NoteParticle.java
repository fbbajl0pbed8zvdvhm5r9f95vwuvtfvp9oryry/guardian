package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.unmapped.C_2206606;
import net.minecraft.unmapped.C_3465323;
import net.minecraft.unmapped.C_3535095;
import net.minecraft.unmapped.C_9201077;
import net.minecraft.unmapped.C_9875924;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class NoteParticle extends C_3465323 {
    private NoteParticle(World world, double d, double e, double f, double g) {
        super(world, d, e, f, 0.0, 0.0, 0.0);
        this.velocityX *= 0.01F;
        this.velocityY *= 0.01F;
        this.velocityZ *= 0.01F;
        this.velocityY += 0.2;
        this.red = MathHelper.sin(((float)g + 0.0F) * (float) (Math.PI * 2)) * 0.65F + 0.35F;
        this.green = MathHelper.sin(((float)g + 0.33333334F) * (float) (Math.PI * 2)) * 0.65F + 0.35F;
        this.blue = MathHelper.sin(((float)g + 0.6666667F) * (float) (Math.PI * 2)) * 0.65F + 0.35F;
        this.f_2472743 *= 1.5F;
        this.lifetime = 6;
    }

    @Override
    public C_2206606 m_7185001() {
        return C_2206606.f_2208636;
    }

    @Override
    public float m_9721070(float f) {
        return this.f_2472743 * MathHelper.clamp((this.age + f) / this.lifetime * 32.0F, 0.0F, 1.0F);
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            this.move(this.velocityX, this.velocityY, this.velocityZ);
            if (this.y == this.lastY) {
                this.velocityX *= 1.1;
                this.velocityZ *= 1.1;
            }

            this.velocityX *= 0.66F;
            this.velocityY *= 0.66F;
            this.velocityZ *= 0.66F;
            if (this.onGround) {
                this.velocityX *= 0.7F;
                this.velocityZ *= 0.7F;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final C_9875924 f_4411435;

        public Factory(C_9201077 c_9201077) {
            this.f_4411435 = c_9201077.m_6444482(C_3535095.f_0784049);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            NoteParticle noteParticle = new NoteParticle(world, d, e, f, g);
            noteParticle.m_2412347(this.f_4411435);
            return noteParticle;
        }
    }
}

