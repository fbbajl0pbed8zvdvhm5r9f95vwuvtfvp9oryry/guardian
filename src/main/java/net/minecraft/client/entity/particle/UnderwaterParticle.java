package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.tag.FluidTags;
import net.minecraft.unmapped.C_2206606;
import net.minecraft.unmapped.C_3465323;
import net.minecraft.unmapped.C_3535095;
import net.minecraft.unmapped.C_9201077;
import net.minecraft.unmapped.C_9875924;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class UnderwaterParticle extends C_3465323 {
    private UnderwaterParticle(World world, double d, double e, double f) {
        super(world, d, e - 0.125, f);
        this.red = 0.4F;
        this.green = 0.4F;
        this.blue = 0.7F;
        this.setShape(0.01F, 0.01F);
        this.f_2472743 = this.f_2472743 * (this.random.nextFloat() * 0.6F + 0.2F);
        this.lifetime = (int)(16.0 / (Math.random() * 0.8 + 0.2));
    }

    @Override
    public C_2206606 m_7185001() {
        return C_2206606.f_2208636;
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        if (this.lifetime-- <= 0) {
            this.remove();
        } else {
            this.move(this.velocityX, this.velocityY, this.velocityZ);
            if (!this.world.getFluidState(new BlockPos(this.x, this.y, this.z)).is(FluidTags.WATER)) {
                this.remove();
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final C_9875924 f_3600747;

        public Factory(C_9201077 c_9201077) {
            this.f_3600747 = c_9201077.m_6444482(C_3535095.f_6401604);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            UnderwaterParticle underwaterParticle = new UnderwaterParticle(world, d, e, f);
            underwaterParticle.m_2412347(this.f_3600747);
            return underwaterParticle;
        }
    }
}

