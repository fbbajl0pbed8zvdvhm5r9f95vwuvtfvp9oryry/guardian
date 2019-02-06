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
public class UnderwaterParticle extends C_36462708 {
    private UnderwaterParticle(World world, double d, double e, double f) {
        super(world, d, e - 0.125, f);
        this.red = 0.4F;
        this.green = 0.4F;
        this.blue = 0.7F;
        this.setShape(0.01F, 0.01F);
        this.f_76916121 = this.f_76916121 * (this.random.nextFloat() * 0.6F + 0.2F);
        this.lifetime = (int)(16.0 / (Math.random() * 0.8 + 0.2));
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
            this.move(this.velocityX, this.velocityY, this.velocityZ);
            if (!this.world.getFluidState(new BlockPos(this.x, this.y, this.z)).is(FluidTags.WATER)) {
                this.remove();
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final C_89347655 f_60845071;

        public Factory(C_82176092 c_82176092) {
            this.f_60845071 = c_82176092.m_49994395(C_27478844.f_25747752);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            UnderwaterParticle underwaterParticle = new UnderwaterParticle(world, d, e, f);
            underwaterParticle.m_63049113(this.f_60845071);
            return underwaterParticle;
        }
    }
}

