package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.tag.FluidTags;
import net.minecraft.unmapped.C_36462708;
import net.minecraft.unmapped.C_47379217;
import net.minecraft.unmapped.C_89347655;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class LiquidDripParticle extends C_36462708 {
    private final Fluid f_38385369;

    private LiquidDripParticle(World world, double d, double e, double f, Fluid fluid) {
        super(world, d, e, f);
        this.setShape(0.01F, 0.01F);
        this.gravity = 0.06F;
        this.f_38385369 = fluid;
    }

    @Override
    public C_47379217 m_14529142() {
        return C_47379217.f_61215766;
    }

    @Override
    public int getLightColor(float f) {
        return this.f_38385369.is(FluidTags.LAVA) ? 240 : super.getLightColor(f);
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        this.m_78765573();
        if (!this.removed) {
            this.velocityY = this.velocityY - this.gravity;
            this.move(this.velocityX, this.velocityY, this.velocityZ);
            this.m_57668226();
            if (!this.removed) {
                this.velocityX *= 0.98F;
                this.velocityY *= 0.98F;
                this.velocityZ *= 0.98F;
                BlockPos blockPos = new BlockPos(this.x, this.y, this.z);
                FluidState fluidState = this.world.getFluidState(blockPos);
                if (fluidState.getFluid() == this.f_38385369 && this.y < blockPos.getY() + fluidState.getHeight(this.world, blockPos)) {
                    this.remove();
                }
            }
        }
    }

    protected void m_78765573() {
        if (this.lifetime-- <= 0) {
            this.remove();
        }
    }

    protected void m_57668226() {
    }

    @Environment(EnvType.CLIENT)
    static class C_24001142 extends LiquidDripParticle {
        private final ParticleOptions f_94375201;

        private C_24001142(World world, double d, double e, double f, Fluid fluid, ParticleOptions particleOptions) {
            super(world, d, e, f, fluid);
            this.f_94375201 = particleOptions;
            this.gravity *= 0.02F;
            this.lifetime = 40;
        }

        @Override
        protected void m_78765573() {
            if (this.lifetime-- <= 0) {
                this.remove();
                this.world.addParticle(this.f_94375201, this.x, this.y, this.z, this.velocityX, this.velocityY, this.velocityZ);
            }
        }

        @Override
        protected void m_57668226() {
            this.velocityX *= 0.02;
            this.velocityY *= 0.02;
            this.velocityZ *= 0.02;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_36038329 implements ParticleFactory<SimpleParticleType> {
        protected final C_89347655 f_03126877;

        public C_36038329(C_89347655 c_89347655) {
            this.f_03126877 = c_89347655;
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            LiquidDripParticle liquidDripParticle = new LiquidDripParticle.C_83979223(world, d, e, f, Fluids.LAVA);
            liquidDripParticle.setColor(1.0F, 0.2857143F, 0.083333336F);
            liquidDripParticle.m_63049113(this.f_03126877);
            return liquidDripParticle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_51324152 implements ParticleFactory<SimpleParticleType> {
        protected final C_89347655 f_50716912;

        public C_51324152(C_89347655 c_89347655) {
            this.f_50716912 = c_89347655;
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            LiquidDripParticle liquidDripParticle = new LiquidDripParticle.C_24001142(world, d, e, f, Fluids.WATER, ParticleTypes.FALLING_WATER);
            liquidDripParticle.setColor(0.2F, 0.3F, 1.0F);
            liquidDripParticle.m_63049113(this.f_50716912);
            return liquidDripParticle;
        }
    }

    @Environment(EnvType.CLIENT)
    static class C_83979223 extends LiquidDripParticle {
        private C_83979223(World world, double d, double e, double f, Fluid fluid) {
            super(world, d, e, f, fluid);
            this.lifetime = (int)(16.0 / (Math.random() * 0.8 + 0.2));
        }
    }

    @Environment(EnvType.CLIENT)
    static class C_87304871 extends LiquidDripParticle {
        private final ParticleOptions f_55281867;

        private C_87304871(World world, double d, double e, double f, Fluid fluid, ParticleOptions particleOptions) {
            super(world, d, e, f, fluid);
            this.f_55281867 = particleOptions;
            this.lifetime = (int)(64.0 / (Math.random() * 0.8 + 0.2));
        }

        @Override
        protected void m_57668226() {
            if (this.onGround) {
                this.remove();
                this.world.addParticle(this.f_55281867, this.x, this.y, this.z, 0.0, 0.0, 0.0);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_93765915 implements ParticleFactory<SimpleParticleType> {
        protected final C_89347655 f_65419523;

        public C_93765915(C_89347655 c_89347655) {
            this.f_65419523 = c_89347655;
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            LiquidDripParticle liquidDripParticle = new LiquidDripParticle.C_87304871(world, d, e, f, Fluids.LAVA, ParticleTypes.LANDING_LAVA);
            liquidDripParticle.setColor(1.0F, 0.2857143F, 0.083333336F);
            liquidDripParticle.m_63049113(this.f_65419523);
            return liquidDripParticle;
        }
    }

    @Environment(EnvType.CLIENT)
    static class C_94131951 extends LiquidDripParticle.C_24001142 {
        private C_94131951(World world, double d, double e, double f, Fluid fluid, ParticleOptions particleOptions) {
            super(world, d, e, f, fluid, particleOptions);
        }

        @Override
        protected void m_78765573() {
            this.red = 1.0F;
            this.green = 16.0F / (40 - this.lifetime + 16);
            this.blue = 4.0F / (40 - this.lifetime + 8);
            super.m_78765573();
        }
    }

    @Environment(EnvType.CLIENT)
    public static class LavaFactory implements ParticleFactory<SimpleParticleType> {
        protected final C_89347655 f_61592464;

        public LavaFactory(C_89347655 c_89347655) {
            this.f_61592464 = c_89347655;
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            LiquidDripParticle.C_94131951 c_94131951 = new LiquidDripParticle.C_94131951(world, d, e, f, Fluids.LAVA, ParticleTypes.FALLING_LAVA);
            c_94131951.m_63049113(this.f_61592464);
            return c_94131951;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class WaterFactory implements ParticleFactory<SimpleParticleType> {
        protected final C_89347655 f_48998424;

        public WaterFactory(C_89347655 c_89347655) {
            this.f_48998424 = c_89347655;
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            LiquidDripParticle liquidDripParticle = new LiquidDripParticle.C_87304871(world, d, e, f, Fluids.WATER, ParticleTypes.SPLASH);
            liquidDripParticle.setColor(0.2F, 0.3F, 1.0F);
            liquidDripParticle.m_63049113(this.f_48998424);
            return liquidDripParticle;
        }
    }
}

