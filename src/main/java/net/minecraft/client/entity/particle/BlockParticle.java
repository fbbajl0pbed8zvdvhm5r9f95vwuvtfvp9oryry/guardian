package net.minecraft.client.entity.particle;

import com.mojang.blaze3d.vertex.BufferBuilder;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.particle.BlockParticleOptions;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class BlockParticle extends Particle {
    private final BlockState state;
    private BlockPos pos;

    protected BlockParticle(World world, double d, double e, double f, double g, double h, double i, BlockState blockState) {
        super(world, d, e, f, g, h, i);
        this.state = blockState;
        this.setTexture(Minecraft.getInstance().getBlockRenderDispatcher().getModelShaper().getParticleIcon(blockState));
        this.gravity = 1.0F;
        this.red = 0.6F;
        this.green = 0.6F;
        this.blue = 0.6F;
        this.size /= 2.0F;
    }

    public BlockParticle init(BlockPos blockPos) {
        this.pos = blockPos;
        if (this.state.getBlock() == Blocks.GRASS_BLOCK) {
            return this;
        }

        this.setRgb(blockPos);
        return this;
    }

    public BlockParticle updateColor() {
        this.pos = new BlockPos(this.x, this.y, this.z);
        Block block = this.state.getBlock();
        if (block == Blocks.GRASS_BLOCK) {
            return this;
        }

        this.setRgb(this.pos);
        return this;
    }

    protected void setRgb(@Nullable BlockPos blockPos) {
        int i = Minecraft.getInstance().getBlockColors().get(this.state, this.world, blockPos, 0);
        this.red *= (i >> 16 & 0xFF) / 255.0F;
        this.green *= (i >> 8 & 0xFF) / 255.0F;
        this.blue *= (i & 0xFF) / 255.0F;
    }

    @Override
    public int getAtlasType() {
        return 1;
    }

    @Override
    public void render(BufferBuilder bufferBuilder, Entity entity, float f, float g, float h, float i, float j, float k) {
        float l = (this.spriteRow + this.offsetU / 4.0F) / 16.0F;
        float m = l + 0.015609375F;
        float n = (this.spriteColumn + this.offsetV / 4.0F) / 16.0F;
        float o = n + 0.015609375F;
        float p = 0.1F * this.size;
        if (this.sprite != null) {
            l = this.sprite.getU(this.offsetU / 4.0F * 16.0F);
            m = this.sprite.getU((this.offsetU + 1.0F) / 4.0F * 16.0F);
            n = this.sprite.getV(this.offsetV / 4.0F * 16.0F);
            o = this.sprite.getV((this.offsetV + 1.0F) / 4.0F * 16.0F);
        }

        float q = (float)(MathHelper.m_23874002(f, this.lastX, this.x) - lerpCameraX);
        float r = (float)(MathHelper.m_23874002(f, this.lastY, this.y) - lerpCameraY);
        float s = (float)(MathHelper.m_23874002(f, this.lastZ, this.z) - lerpCameraZ);
        int t = this.getLightColor(f);
        int u = t >> 16 & 65535;
        int v = t & 65535;
        bufferBuilder.vertex(q - g * p - j * p, r - h * p, s - i * p - k * p)
            .texture(l, o)
            .color(this.red, this.green, this.blue, 1.0F)
            .texture(u, v)
            .nextVertex();
        bufferBuilder.vertex(q - g * p + j * p, r + h * p, s - i * p + k * p)
            .texture(l, n)
            .color(this.red, this.green, this.blue, 1.0F)
            .texture(u, v)
            .nextVertex();
        bufferBuilder.vertex(q + g * p + j * p, r + h * p, s + i * p + k * p)
            .texture(m, n)
            .color(this.red, this.green, this.blue, 1.0F)
            .texture(u, v)
            .nextVertex();
        bufferBuilder.vertex(q + g * p - j * p, r - h * p, s + i * p - k * p)
            .texture(m, o)
            .color(this.red, this.green, this.blue, 1.0F)
            .texture(u, v)
            .nextVertex();
    }

    @Override
    public int getLightColor(float f) {
        int i = super.getLightColor(f);
        int j = 0;
        if (this.world.isChunkLoaded(this.pos)) {
            j = this.world.getLightColor(this.pos, 0);
        }

        return i == 0 ? j : i;
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<BlockParticleOptions> {
        public Particle create(BlockParticleOptions blockParticleOptions, World world, double d, double e, double f, double g, double h, double i) {
            BlockState blockState = blockParticleOptions.getBlockState();
            return !blockState.isAir() && blockState.getBlock() != Blocks.MOVING_BLOCK
                ? new BlockParticle(world, d, e, f, g, h, i, blockState).updateColor()
                : null;
        }
    }
}

