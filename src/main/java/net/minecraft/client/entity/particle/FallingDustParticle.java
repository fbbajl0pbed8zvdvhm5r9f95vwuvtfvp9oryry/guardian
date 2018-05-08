package net.minecraft.client.entity.particle;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.entity.particle.BlockParticleOptions;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class FallingDustParticle extends Particle {
    private final float baseScale;
    private final float rotation;

    protected FallingDustParticle(World world, double d, double e, double f, float g, float h, float i) {
        super(world, d, e, f, 0.0, 0.0, 0.0);
        this.velocityX = 0.0;
        this.velocityY = 0.0;
        this.velocityZ = 0.0;
        this.red = g;
        this.green = h;
        this.blue = i;
        float j = 0.9F;
        this.size *= 0.75F;
        this.size *= 0.9F;
        this.baseScale = this.size;
        this.lifetime = (int)(32.0 / (Math.random() * 0.8 + 0.2));
        this.lifetime = (int)(this.lifetime * 0.9F);
        this.lifetime = Math.max(this.lifetime, 1);
        this.rotation = ((float)Math.random() - 0.5F) * 0.1F;
        this.roll = (float)Math.random() * (float) (Math.PI * 2);
    }

    @Override
    public void render(BufferBuilder bufferBuilder, Entity entity, float f, float g, float h, float i, float j, float k) {
        float l = (this.age + f) / this.lifetime * 32.0F;
        l = MathHelper.clamp(l, 0.0F, 1.0F);
        this.size = this.baseScale * l;
        super.render(bufferBuilder, entity, f, g, h, i, j, k);
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        }

        this.lastRoll = this.roll;
        this.roll = this.roll + (float) Math.PI * this.rotation * 2.0F;
        if (this.onGround) {
            this.lastRoll = this.roll = 0.0F;
        }

        this.setTextureCoordinates(7 - this.age * 8 / this.lifetime);
        this.move(this.velocityX, this.velocityY, this.velocityZ);
        this.velocityY -= 0.003F;
        this.velocityY = Math.max(this.velocityY, -0.14F);
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<BlockParticleOptions> {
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
            return new FallingDustParticle(world, d, e, f, k, l, m);
        }
    }
}

