package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.tag.FluidTags;
import net.minecraft.unmapped.C_27478844;
import net.minecraft.unmapped.C_36462708;
import net.minecraft.unmapped.C_47379217;
import net.minecraft.unmapped.C_82176092;
import net.minecraft.unmapped.C_89347655;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class BubbleColumnParticle extends C_36462708 {
    private BubbleColumnParticle(World world, double d, double e, double f, double g, double h, double i) {
        super(world, d, e, f);
        this.setShape(0.02F, 0.02F);
        this.f_76916121 = this.f_76916121 * (this.random.nextFloat() * 0.6F + 0.2F);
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
    public C_47379217 m_14529142() {
        return C_47379217.f_61215766;
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final C_89347655 f_43413145;

        public Factory(C_82176092 c_82176092) {
            this.f_43413145 = c_82176092.m_49994395(C_27478844.f_18295686);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            BubbleColumnParticle bubbleColumnParticle = new BubbleColumnParticle(world, d, e, f, g, h, i);
            bubbleColumnParticle.m_63049113(this.f_43413145);
            return bubbleColumnParticle;
        }
    }
}

