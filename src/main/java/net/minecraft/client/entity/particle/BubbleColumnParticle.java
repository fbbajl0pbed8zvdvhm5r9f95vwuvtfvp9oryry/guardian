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
public class BubbleColumnParticle extends C_3465323 {
    private BubbleColumnParticle(World world, double d, double e, double f, double g, double h, double i) {
        super(world, d, e, f);
        this.setShape(0.02F, 0.02F);
        this.f_2472743 = this.f_2472743 * (this.random.nextFloat() * 0.6F + 0.2F);
        this.velocityX = g * 0.2F + (Math.random() * 2.0 - 1.0) * 0.02F;
        this.velocityY = h * 0.2F + (Math.random() * 2.0 - 1.0) * 0.02F;
        this.velocityZ = i * 0.2F + (Math.random() * 2.0 - 1.0) * 0.02F;
        this.lifetime = (int)(40.0 / (Math.random() * 0.8 + 0.2));
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        this.velocityY += 0.005;
        if (this.lifetime-- <= 0) {
            this.remove();
        } else {
            this.move(this.velocityX, this.velocityY, this.velocityZ);
            this.velocityX *= 0.85F;
            this.velocityY *= 0.85F;
            this.velocityZ *= 0.85F;
            if (!this.world.getFluidState(new BlockPos(this.x, this.y, this.z)).is(FluidTags.WATER)) {
                this.remove();
            }
        }
    }

    @Override
    public C_2206606 m_7185001() {
        return C_2206606.f_2208636;
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final C_9875924 f_0896557;

        public Factory(C_9201077 c_9201077) {
            this.f_0896557 = c_9201077.m_6444482(C_3535095.f_8010853);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            BubbleColumnParticle bubbleColumnParticle = new BubbleColumnParticle(world, d, e, f, g, h, i);
            bubbleColumnParticle.m_2412347(this.f_0896557);
            return bubbleColumnParticle;
        }
    }
}

