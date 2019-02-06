package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.tag.FluidTags;
import net.minecraft.unmapped.C_2206606;
import net.minecraft.unmapped.C_3465323;
import net.minecraft.unmapped.C_3535095;
import net.minecraft.unmapped.C_9201077;
import net.minecraft.unmapped.C_9875924;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class LiquidDripParticle extends C_3465323 {
    private final Fluid f_0084903;
    private int leakTime;
    private final C_9875924 f_3021454;
    private final C_9875924 f_0396835;
    private final C_9875924 f_3582419;

    private LiquidDripParticle(World world, double d, double e, double f, Fluid fluid, C_9875924 c_9875924, C_9875924 c_98759242, C_9875924 c_98759243) {
        super(world, d, e, f);
        this.f_3021454 = c_9875924;
        this.f_0396835 = c_98759242;
        this.f_3582419 = c_98759243;
        if (fluid.is(FluidTags.WATER)) {
            this.red = 0.0F;
            this.green = 0.0F;
            this.blue = 1.0F;
        } else {
            this.red = 1.0F;
            this.green = 0.0F;
            this.blue = 0.0F;
        }

        this.m_7161721(c_98759242.m_1473339(this.random));
        this.setShape(0.01F, 0.01F);
        this.gravity = 0.06F;
        this.f_0084903 = fluid;
        this.leakTime = 40;
        this.lifetime = (int)(64.0 / (Math.random() * 0.8 + 0.2));
        this.velocityX = 0.0;
        this.velocityY = 0.0;
        this.velocityZ = 0.0;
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
        if (this.lifetime-- <= 0) {
            this.remove();
        } else {
            if (this.f_0084903.is(FluidTags.WATER)) {
                this.red = 0.2F;
                this.green = 0.3F;
                this.blue = 1.0F;
            } else {
                this.red = 1.0F;
                this.green = 16.0F / (40 - this.leakTime + 16);
                this.blue = 4.0F / (40 - this.leakTime + 8);
            }

            this.velocityY = this.velocityY - this.gravity;
            if (this.leakTime-- > 0) {
                this.velocityX *= 0.02;
                this.velocityY *= 0.02;
                this.velocityZ *= 0.02;
                this.m_7161721(this.f_0396835.m_1473339(this.random));
            } else {
                this.m_7161721(this.f_3021454.m_1473339(this.random));
            }

            this.move(this.velocityX, this.velocityY, this.velocityZ);
            this.velocityX *= 0.98F;
            this.velocityY *= 0.98F;
            this.velocityZ *= 0.98F;
            if (this.onGround) {
                if (this.f_0084903.is(FluidTags.WATER)) {
                    this.remove();
                    this.world.addParticle(ParticleTypes.SPLASH, this.x, this.y, this.z, 0.0, 0.0, 0.0);
                } else {
                    this.m_7161721(this.f_3582419.m_1473339(this.random));
                }

                this.velocityX *= 0.7F;
                this.velocityZ *= 0.7F;
            }

            BlockPos blockPos = new BlockPos(this.x, this.y, this.z);
            FluidState fluidState = this.world.getFluidState(blockPos);
            if (fluidState.getFluid() == this.f_0084903 && this.y < blockPos.getY() + fluidState.getHeight(this.world, blockPos)) {
                this.remove();
            }
        }
    }

    @Environment(EnvType.CLIENT)
    abstract static class C_0800427 implements ParticleFactory<SimpleParticleType> {
        protected final C_9875924 f_4900743;
        protected final C_9875924 f_8193408;
        protected final C_9875924 f_1592257;

        public C_0800427(C_9201077 c_9201077) {
            this.f_4900743 = c_9201077.m_6444482(C_3535095.f_0810985);
            this.f_8193408 = c_9201077.m_6444482(C_3535095.f_2604038);
            this.f_1592257 = c_9201077.m_6444482(C_3535095.f_4510115);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class LavaFactory extends LiquidDripParticle.C_0800427 {
        public LavaFactory(C_9201077 c_9201077) {
            super(c_9201077);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new LiquidDripParticle(world, d, e, f, Fluids.LAVA, this.f_4900743, this.f_8193408, this.f_1592257);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class WaterFactory extends LiquidDripParticle.C_0800427 {
        public WaterFactory(C_9201077 c_9201077) {
            super(c_9201077);
        }

        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new LiquidDripParticle(world, d, e, f, Fluids.WATER, this.f_4900743, this.f_8193408, this.f_1592257);
        }
    }
}

