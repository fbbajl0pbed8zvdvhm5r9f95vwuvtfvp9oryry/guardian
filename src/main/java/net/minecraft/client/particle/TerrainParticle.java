package net.minecraft.client.particle;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

@Environment(EnvType.CLIENT)
public class TerrainParticle extends TextureSheetParticle {
    private final BlockState blockState;
    private BlockPos pos;
    private final float uo;
    private final float vo;

    public TerrainParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, BlockState state) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed);
        this.blockState = state;
        this.setSprite(Minecraft.getInstance().getBlockRenderer().getBlockModelShaper().getParticleIcon(state));
        this.gravity = 1.0F;
        this.rCol = 0.6F;
        this.gCol = 0.6F;
        this.bCol = 0.6F;
        this.quadSize /= 2.0F;
        this.uo = this.random.nextFloat() * 3.0F;
        this.vo = this.random.nextFloat() * 3.0F;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.TERRAIN_SHEET;
    }

    public TerrainParticle init(BlockPos blockPos) {
        this.pos = blockPos;
        if (this.blockState.is(Blocks.GRASS_BLOCK)) {
            return this;
        }

        this.multiplyColor(blockPos);
        return this;
    }

    public TerrainParticle init() {
        this.pos = new BlockPos(this.x, this.y, this.z);
        if (this.blockState.is(Blocks.GRASS_BLOCK)) {
            return this;
        }

        this.multiplyColor(this.pos);
        return this;
    }

    protected void multiplyColor(@Nullable BlockPos blockPos) {
        int i = Minecraft.getInstance().getBlockColors().getColor(this.blockState, this.level, blockPos, 0);
        this.rCol *= (i >> 16 & 0xFF) / 255.0F;
        this.gCol *= (i >> 8 & 0xFF) / 255.0F;
        this.bCol *= (i & 0xFF) / 255.0F;
    }

    @Override
    protected float getU0() {
        return this.sprite.getU((this.uo + 1.0F) / 4.0F * 16.0F);
    }

    @Override
    protected float getU1() {
        return this.sprite.getU(this.uo / 4.0F * 16.0F);
    }

    @Override
    protected float getV0() {
        return this.sprite.getV(this.vo / 4.0F * 16.0F);
    }

    @Override
    protected float getV1() {
        return this.sprite.getV((this.vo + 1.0F) / 4.0F * 16.0F);
    }

    @Override
    public int getLightColor(float partialTick) {
        int i = super.getLightColor(partialTick);
        int j = 0;
        if (this.level.hasChunkAt(this.pos)) {
            j = LevelRenderer.getLightColor(this.level, this.pos);
        }

        return i == 0 ? j : i;
    }

    @Environment(EnvType.CLIENT)
    public static class Provider implements ParticleProvider<BlockParticleOption> {
        public Particle createParticle(BlockParticleOption type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            BlockState blockState = type.getState();
            return !blockState.isAir() && !blockState.is(Blocks.MOVING_PISTON)
                ? new TerrainParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, blockState).init()
                : null;
        }
    }
}

