package net.minecraft.client.particle;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;

@Environment(EnvType.CLIENT)
public class BlockDustParticle extends BillboardParticle {
    private final BlockPos blockPos;
    private final float sampleU;
    private final float sampleV;

    public BlockDustParticle(ClientWorld world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, BlockState state) {
        this(world, x, y, z, velocityX, velocityY, velocityZ, state, BlockPos.ofFloored(x, y, z));
    }

    public BlockDustParticle(
        ClientWorld world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, BlockState state, BlockPos blockPos
    ) {
        super(world, x, y, z, velocityX, velocityY, velocityZ, MinecraftClient.getInstance().getBlockRenderManager().getModels().getModelParticleSprite(state));
        this.blockPos = blockPos;
        this.gravityStrength = 1.0F;
        this.field_62633 = 0.6F;
        this.field_62634 = 0.6F;
        this.field_62635 = 0.6F;
        if (!state.isOf(Blocks.GRASS_BLOCK)) {
            int i = MinecraftClient.getInstance().getBlockColors().getColor(state, world, blockPos, 0);
            this.field_62633 *= (i >> 16 & 0xFF) / 255.0F;
            this.field_62634 *= (i >> 8 & 0xFF) / 255.0F;
            this.field_62635 *= (i & 0xFF) / 255.0F;
        }

        this.scale /= 2.0F;
        this.sampleU = this.random.nextFloat() * 3.0F;
        this.sampleV = this.random.nextFloat() * 3.0F;
    }

    @Override
    public BillboardParticle.class_11941 method_74255() {
        return BillboardParticle.class_11941.TERRAIN;
    }

    @Override
    protected float getMinU() {
        return this.field_62632.getFrameU((this.sampleU + 1.0F) / 4.0F);
    }

    @Override
    protected float getMaxU() {
        return this.field_62632.getFrameU(this.sampleU / 4.0F);
    }

    @Override
    protected float getMinV() {
        return this.field_62632.getFrameV(this.sampleV / 4.0F);
    }

    @Override
    protected float getMaxV() {
        return this.field_62632.getFrameV((this.sampleV + 1.0F) / 4.0F);
    }

    @Override
    public int getBrightness(float tint) {
        int i = super.getBrightness(tint);
        return i == 0 && this.world.isChunkLoaded(this.blockPos) ? WorldRenderer.getLightmapCoordinates(this.world, this.blockPos) : i;
    }

    @Nullable
    static BlockDustParticle create(
        BlockStateParticleEffect parameters, ClientWorld world, double x, double y, double z, double velocityX, double velocityY, double velocityZ
    ) {
        BlockState blockState = parameters.getBlockState();
        return !blockState.isAir() && !blockState.isOf(Blocks.MOVING_PISTON) && blockState.hasBlockBreakParticles()
            ? new BlockDustParticle(world, x, y, z, velocityX, velocityY, velocityZ, blockState)
            : null;
    }

    @Environment(EnvType.CLIENT)
    public static class CrumbleFactory implements ParticleFactory<BlockStateParticleEffect> {
        @Nullable
        public Particle createParticle(
            BlockStateParticleEffect blockStateParticleEffect,
            ClientWorld clientWorld,
            double d,
            double e,
            double f,
            double g,
            double h,
            double i,
            Random random
        ) {
            Particle particle = BlockDustParticle.create(blockStateParticleEffect, clientWorld, d, e, f, g, h, i);
            if (particle != null) {
                particle.setVelocity(0.0, 0.0, 0.0);
                particle.setMaxAge(random.nextInt(10) + 1);
            }

            return particle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class DustPillarFactory implements ParticleFactory<BlockStateParticleEffect> {
        @Nullable
        public Particle createParticle(
            BlockStateParticleEffect blockStateParticleEffect,
            ClientWorld clientWorld,
            double d,
            double e,
            double f,
            double g,
            double h,
            double i,
            Random random
        ) {
            Particle particle = BlockDustParticle.create(blockStateParticleEffect, clientWorld, d, e, f, g, h, i);
            if (particle != null) {
                particle.setVelocity(random.nextGaussian() / 30.0, h + random.nextGaussian() / 2.0, random.nextGaussian() / 30.0);
                particle.setMaxAge(random.nextInt(20) + 20);
            }

            return particle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<BlockStateParticleEffect> {
        @Nullable
        public Particle createParticle(
            BlockStateParticleEffect blockStateParticleEffect,
            ClientWorld clientWorld,
            double d,
            double e,
            double f,
            double g,
            double h,
            double i,
            Random random
        ) {
            return BlockDustParticle.create(blockStateParticleEffect, clientWorld, d, e, f, g, h, i);
        }
    }
}

