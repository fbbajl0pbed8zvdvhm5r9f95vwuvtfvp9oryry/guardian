package net.minecraft.client.entity.particle;

import com.google.common.collect.Lists;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.particle.BlockParticleOptions;
import net.minecraft.unmapped.C_2206606;
import net.minecraft.unmapped.C_3465323;
import net.minecraft.unmapped.C_3535095;
import net.minecraft.unmapped.C_9201077;
import net.minecraft.unmapped.C_9875924;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class FallingDustParticle extends C_3465323 {
    private final float rotation;
    private final C_9875924 f_4376627;

    private FallingDustParticle(World world, double d, double e, double f, float g, float h, float i, C_9875924 c_9875924) {
        super(world, d, e, f);
        this.f_4376627 = c_9875924;
        this.red = g;
        this.green = h;
        this.blue = i;
        float j = 0.9F;
        this.f_2472743 *= 0.67499995F;
        int k = (int)(32.0 / (Math.random() * 0.8 + 0.2));
        this.lifetime = (int)Math.max(k * 0.9F, 1.0F);
        this.m_2443314(c_9875924);
        this.rotation = ((float)Math.random() - 0.5F) * 0.1F;
        this.roll = (float)Math.random() * (float) (Math.PI * 2);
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
            this.m_2443314(this.f_4376627);
            this.lastRoll = this.roll;
            this.roll = this.roll + (float) Math.PI * this.rotation * 2.0F;
            if (this.onGround) {
                this.lastRoll = this.roll = 0.0F;
            }

            this.move(this.velocityX, this.velocityY, this.velocityZ);
            this.velocityY -= 0.003F;
            this.velocityY = Math.max(this.velocityY, -0.14F);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<BlockParticleOptions> {
        private final C_9875924 f_7208318;

        public Factory(C_9201077 c_9201077) {
            this.f_7208318 = c_9201077.register(Lists.reverse(C_3535095.f_7857434));
        }

        @Nullable
        public Particle create(BlockParticleOptions blockParticleOptions, World world, double d, double e, double f, double g, double h, double i) {
            BlockState blockState = blockParticleOptions.getBlockState();
            if (!blockState.isAir() && blockState.getRenderType() == RenderType.INVISIBLE) {
                return null;
            }

            int j = Minecraft.getInstance().getBlockColors().get(blockState, world, new BlockPos(d, e, f));
            if (blockState.getBlock() instanceof FallingBlock) {
                j = ((FallingBlock)blockState.getBlock()).getParticleColor(blockState);
            }

            float k = (j >> 16 & 0xFF) / 255.0F;
            float l = (j >> 8 & 0xFF) / 255.0F;
            float m = (j & 0xFF) / 255.0F;
            return new FallingDustParticle(world, d, e, f, k, l, m, this.f_7208318);
        }
    }
}

