package net.minecraft.client.entity.particle;

import com.mojang.blaze3d.vertex.BufferBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.item.ItemLike;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class BarrierParticle extends Particle {
    protected BarrierParticle(World world, double d, double e, double f, ItemLike itemLike) {
        super(world, d, e, f, 0.0, 0.0, 0.0);
        this.setTexture(Minecraft.getInstance().getItemRenderer().getModelShaper().getParticleIcon(itemLike));
        this.red = 1.0F;
        this.green = 1.0F;
        this.blue = 1.0F;
        this.velocityX = 0.0;
        this.velocityY = 0.0;
        this.velocityZ = 0.0;
        this.gravity = 0.0F;
        this.lifetime = 80;
        this.hasPhysics = false;
    }

    @Override
    public int getAtlasType() {
        return 1;
    }

    @Override
    public void render(BufferBuilder bufferBuilder, Entity entity, float f, float g, float h, float i, float j, float k) {
        float l = this.sprite.getUMin();
        float m = this.sprite.getUMax();
        float n = this.sprite.getVMin();
        float o = this.sprite.getVMax();
        float p = 0.5F;
        float q = (float)(MathHelper.m_23874002(f, this.lastX, this.x) - lerpCameraX);
        float r = (float)(MathHelper.m_23874002(f, this.lastY, this.y) - lerpCameraY);
        float s = (float)(MathHelper.m_23874002(f, this.lastZ, this.z) - lerpCameraZ);
        int t = this.getLightColor(f);
        int u = t >> 16 & 65535;
        int v = t & 65535;
        bufferBuilder.vertex(q - g * 0.5F - j * 0.5F, r - h * 0.5F, s - i * 0.5F - k * 0.5F)
            .texture(m, o)
            .color(this.red, this.green, this.blue, 1.0F)
            .texture(u, v)
            .nextVertex();
        bufferBuilder.vertex(q - g * 0.5F + j * 0.5F, r + h * 0.5F, s - i * 0.5F + k * 0.5F)
            .texture(m, n)
            .color(this.red, this.green, this.blue, 1.0F)
            .texture(u, v)
            .nextVertex();
        bufferBuilder.vertex(q + g * 0.5F + j * 0.5F, r + h * 0.5F, s + i * 0.5F + k * 0.5F)
            .texture(l, n)
            .color(this.red, this.green, this.blue, 1.0F)
            .texture(u, v)
            .nextVertex();
        bufferBuilder.vertex(q + g * 0.5F - j * 0.5F, r - h * 0.5F, s + i * 0.5F - k * 0.5F)
            .texture(l, o)
            .color(this.red, this.green, this.blue, 1.0F)
            .texture(u, v)
            .nextVertex();
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new BarrierParticle(world, d, e, f, Blocks.BARRIER.asItem());
        }
    }
}

