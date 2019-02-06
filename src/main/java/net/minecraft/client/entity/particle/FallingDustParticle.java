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
import net.minecraft.unmapped.C_27478844;
import net.minecraft.unmapped.C_36462708;
import net.minecraft.unmapped.C_47379217;
import net.minecraft.unmapped.C_82176092;
import net.minecraft.unmapped.C_89347655;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class FallingDustParticle extends C_36462708 {
    private final float rotation;
    private final C_89347655 f_77129475;

    private FallingDustParticle(World world, double d, double e, double f, float g, float h, float i, C_89347655 c_89347655) {
        super(world, d, e, f);
        this.f_77129475 = c_89347655;
        this.red = g;
        this.green = h;
        this.blue = i;
        float j = 0.9F;
        this.f_76916121 *= 0.67499995F;
        int k = (int)(32.0 / (Math.random() * 0.8 + 0.2));
        this.lifetime = (int)Math.max(k * 0.9F, 1.0F);
        this.m_74392424(c_89347655);
        this.rotation = ((float)Math.random() - 0.5F) * 0.1F;
        this.roll = (float)Math.random() * (float) (Math.PI * 2);
    }

    @Override
    public C_47379217 m_14529142() {
        return C_47379217.f_61215766;
    }

    @Override
    public float m_30958363(float f) {
        return this.f_76916121 * MathHelper.clamp((this.age + f) / this.lifetime * 32.0F, 0.0F, 1.0F);
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            this.m_74392424(this.f_77129475);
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
        private final C_89347655 f_15830347;

        public Factory(C_82176092 c_82176092) {
            this.f_15830347 = c_82176092.m_25969236(Lists.reverse(C_27478844.f_43546992));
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
            return new FallingDustParticle(world, d, e, f, k, l, m, this.f_15830347);
        }
    }
}

