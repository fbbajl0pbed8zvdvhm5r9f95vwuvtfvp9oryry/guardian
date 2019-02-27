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
import net.minecraft.unmapped.C_2206606;
import net.minecraft.unmapped.C_3465323;
import net.minecraft.unmapped.C_9875924;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class LiquidDripParticle extends C_3465323 {
    private final Fluid f_0084903;

    private LiquidDripParticle(World world, double d, double e, double f, Fluid fluid) {
        super(world, d, e, f);
        this.setShape(0.01F, 0.01F);
        this.gravity = 0.06F;
        this.f_0084903 = fluid;
    }

    @Override
    public C_2206606 m_7185001() {
        return C_2206606.f_2208636;
    }

    @Override
    public int getLightColor(float f) {
        return this.f_0084903.is(FluidTags.LAVA) ? 240 : super.getLightColor(f);
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        this.m_1956928();
        if (!this.removed) {
            this.velocityY = this.velocityY - this.gravity;
            this.move(this.velocityX, this.velocityY, this.velocityZ);
            this.m_3485851();
            if (!this.removed) {
                this.velocityX *= 0.98F;
                this.velocityY *= 0.98F;
                this.velocityZ *= 0.98F;
                BlockPos blockPos = new BlockPos(this.x, this.y, this.z);
                FluidState fluidState = this.world.getFluidState(blockPos);
                if (fluidState.getFluid() == this.f_0084903 && this.y < blockPos.getY() + fluidState.getHeight(this.world, blockPos)) {
                    this.remove();
                }
            }
        }
    }

    protected void m_1956928() {
        if (this.lifetime-- <= 0) {
            this.remove();
        }
    }

    protected void m_3485851() {
    }

    @Environment(EnvType.CLIENT)
    static class C_0216276 extends LiquidDripParticle {
        private C_0216276(World world, double d, double e, double f, Fluid fluid) {
            super(world, d, e, f, fluid);
            this.lifetime = (int)(16.0 / (Math.random() * 0.8 + 0.2));
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_1962217 implements ParticleFactory<SimpleParticleType> {
        protected final C_9875924 f_7097811;

        public C_1962217(C_9875924 c_9875924) {
            this.f_7097811 = c_9875924;
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            LiquidDripParticle liquidDripParticle = new LiquidDripParticle.C_7457228(world, d, e, f, Fluids.LAVA, ParticleTypes.f_1413568);
            liquidDripParticle.setColor(1.0F, 0.2857143F, 0.083333336F);
            liquidDripParticle.m_2412347(this.f_7097811);
            return liquidDripParticle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_2260961 implements ParticleFactory<SimpleParticleType> {
        protected final C_9875924 f_0664854;

        public C_2260961(C_9875924 c_9875924) {
            this.f_0664854 = c_9875924;
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            LiquidDripParticle liquidDripParticle = new LiquidDripParticle.C_9454373(world, d, e, f, Fluids.WATER, ParticleTypes.f_8162066);
            liquidDripParticle.setColor(0.2F, 0.3F, 1.0F);
            liquidDripParticle.m_2412347(this.f_0664854);
            return liquidDripParticle;
        }
    }

    @Environment(EnvType.CLIENT)
    static class C_7457228 extends LiquidDripParticle {
        private final ParticleOptions f_1644646;

        private C_7457228(World world, double d, double e, double f, Fluid fluid, ParticleOptions particleOptions) {
            super(world, d, e, f, fluid);
            this.f_1644646 = particleOptions;
            this.lifetime = (int)(64.0 / (Math.random() * 0.8 + 0.2));
        }

        @Override
        protected void m_3485851() {
            if (this.onGround) {
                this.remove();
                this.world.addParticle(this.f_1644646, this.x, this.y, this.z, 0.0, 0.0, 0.0);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    static class C_8036291 extends LiquidDripParticle.C_9454373 {
        private C_8036291(World world, double d, double e, double f, Fluid fluid, ParticleOptions particleOptions) {
            super(world, d, e, f, fluid, particleOptions);
        }

        @Override
        protected void m_1956928() {
            this.red = 1.0F;
            this.green = 16.0F / (40 - this.lifetime + 16);
            this.blue = 4.0F / (40 - this.lifetime + 8);
            super.m_1956928();
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_8789889 implements ParticleFactory<SimpleParticleType> {
        protected final C_9875924 f_7829515;

        public C_8789889(C_9875924 c_9875924) {
            this.f_7829515 = c_9875924;
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            LiquidDripParticle liquidDripParticle = new LiquidDripParticle.C_0216276(world, d, e, f, Fluids.LAVA);
            liquidDripParticle.setColor(1.0F, 0.2857143F, 0.083333336F);
            liquidDripParticle.m_2412347(this.f_7829515);
            return liquidDripParticle;
        }
    }

    @Environment(EnvType.CLIENT)
    static class C_9454373 extends LiquidDripParticle {
        private final ParticleOptions f_1204089;

        private C_9454373(World world, double d, double e, double f, Fluid fluid, ParticleOptions particleOptions) {
            super(world, d, e, f, fluid);
            this.f_1204089 = particleOptions;
            this.gravity *= 0.02F;
            this.lifetime = 40;
        }

        @Override
        protected void m_1956928() {
            if (this.lifetime-- <= 0) {
                this.remove();
                this.world.addParticle(this.f_1204089, this.x, this.y, this.z, this.velocityX, this.velocityY, this.velocityZ);
            }
        }

        @Override
        protected void m_3485851() {
            this.velocityX *= 0.02;
            this.velocityY *= 0.02;
            this.velocityZ *= 0.02;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class LavaFactory implements ParticleFactory<SimpleParticleType> {
        protected final C_9875924 f_1885953;

        public LavaFactory(C_9875924 c_9875924) {
            this.f_1885953 = c_9875924;
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            LiquidDripParticle.C_8036291 c_8036291 = new LiquidDripParticle.C_8036291(world, d, e, f, Fluids.LAVA, ParticleTypes.f_6625501);
            c_8036291.m_2412347(this.f_1885953);
            return c_8036291;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class WaterFactory implements ParticleFactory<SimpleParticleType> {
        protected final C_9875924 f_0251402;

        public WaterFactory(C_9875924 c_9875924) {
            this.f_0251402 = c_9875924;
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            LiquidDripParticle liquidDripParticle = new LiquidDripParticle.C_7457228(world, d, e, f, Fluids.WATER, ParticleTypes.SPLASH);
            liquidDripParticle.setColor(0.2F, 0.3F, 1.0F);
            liquidDripParticle.m_2412347(this.f_0251402);
            return liquidDripParticle;
        }
    }
}

