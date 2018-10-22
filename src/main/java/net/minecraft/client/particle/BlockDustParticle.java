package net.minecraft.client.particle;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4337;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class BlockDustParticle extends Particle {
    private final BlockState state;
    private BlockPos pos;

    protected BlockDustParticle(World world, double d, double e, double f, double g, double h, double i, BlockState blockState) {
        super(world, d, e, f, g, h, i);
        this.state = blockState;
        this.setTexture(MinecraftClient.getInstance().getBlockRenderManager().getModels().getParticleSprite(blockState));
        this.gravityStrength = 1.0F;
        this.red = 0.6F;
        this.green = 0.6F;
        this.blue = 0.6F;
        this.scale /= 2.0F;
    }

    public BlockDustParticle method_12260(BlockPos blockPos) {
        this.pos = blockPos;
        if (this.state.getBlock() == Blocks.GRASS_BLOCK) {
            return this;
        }

        this.method_12261(blockPos);
        return this;
    }

    public BlockDustParticle method_12262() {
        this.pos = new BlockPos(this.field_13428, this.field_13429, this.field_13430);
        Block block = this.state.getBlock();
        if (block == Blocks.GRASS_BLOCK) {
            return this;
        }

        this.method_12261(this.pos);
        return this;
    }

    protected void method_12261(@Nullable BlockPos blockPos) {
        int i = MinecraftClient.getInstance().method_12144().method_18332(this.state, this.field_13424, blockPos, 0);
        this.red *= (i >> 16 & 0xFF) / 255.0F;
        this.green *= (i >> 8 & 0xFF) / 255.0F;
        this.blue *= (i & 0xFF) / 255.0F;
    }

    @Override
    public int getLayer() {
        return 1;
    }

    @Override
    public void draw(BufferBuilder builder, Entity entity, float tickDelta, float g, float h, float i, float j, float k) {
        float f = (this.field_5935 + this.field_1725 / 4.0F) / 16.0F;
        float l = f + 0.015609375F;
        float m = (this.field_5936 + this.field_1726 / 4.0F) / 16.0F;
        float n = m + 0.015609375F;
        float o = 0.1F * this.scale;
        if (this.sprite != null) {
            f = this.sprite.getFrameU(this.field_1725 / 4.0F * 16.0F);
            l = this.sprite.getFrameU((this.field_1725 + 1.0F) / 4.0F * 16.0F);
            m = this.sprite.getFrameV(this.field_1726 / 4.0F * 16.0F);
            n = this.sprite.getFrameV((this.field_1726 + 1.0F) / 4.0F * 16.0F);
        }

        float p = (float)(this.field_13425 + (this.field_13428 - this.field_13425) * tickDelta - field_1722);
        float q = (float)(this.field_13426 + (this.field_13429 - this.field_13426) * tickDelta - field_1723);
        float r = (float)(this.field_13427 + (this.field_13430 - this.field_13427) * tickDelta - field_1724);
        int s = this.method_12243(tickDelta);
        int t = s >> 16 & 65535;
        int u = s & 65535;
        builder.vertex(p - g * o - j * o, q - h * o, r - i * o - k * o).texture(f, n).color(this.red, this.green, this.blue, 1.0F).texture2(t, u).next();
        builder.vertex(p - g * o + j * o, q + h * o, r - i * o + k * o).texture(f, m).color(this.red, this.green, this.blue, 1.0F).texture2(t, u).next();
        builder.vertex(p + g * o + j * o, q + h * o, r + i * o + k * o).texture(l, m).color(this.red, this.green, this.blue, 1.0F).texture2(t, u).next();
        builder.vertex(p + g * o - j * o, q - h * o, r + i * o - k * o).texture(l, n).color(this.red, this.green, this.blue, 1.0F).texture2(t, u).next();
    }

    @Override
    public int method_12243(float f) {
        int i = super.method_12243(f);
        int j = 0;
        if (this.field_13424.method_16359(this.pos)) {
            j = this.field_13424.method_8578(this.pos, 0);
        }

        return i == 0 ? j : i;
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<class_4337> {
        public Particle method_19036(class_4337 particleEffect, World world, double d, double e, double f, double g, double h, double i) {
            BlockState blockState = particleEffect.method_19966();
            return !blockState.isAir() && blockState.getBlock() != Blocks.MOVING_PISTON
                ? new BlockDustParticle(world, d, e, f, g, h, i, blockState).method_12262()
                : null;
        }
    }
}

