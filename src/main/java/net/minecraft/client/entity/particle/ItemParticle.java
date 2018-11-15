package net.minecraft.client.entity.particle;

import com.mojang.blaze3d.vertex.BufferBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.particle.ItemParticleOptions;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class ItemParticle extends Particle {
    protected ItemParticle(World world, double d, double e, double f, double g, double h, double i, ItemStack itemStack) {
        this(world, d, e, f, itemStack);
        this.velocityX *= 0.1F;
        this.velocityY *= 0.1F;
        this.velocityZ *= 0.1F;
        this.velocityX += g;
        this.velocityY += h;
        this.velocityZ += i;
    }

    protected ItemParticle(World world, double d, double e, double f, ItemStack itemStack) {
        super(world, d, e, f, 0.0, 0.0, 0.0);
        this.setTexture(Minecraft.getInstance().getItemRenderer().getInHandModel(itemStack, world, null).getParticleIcon());
        this.red = 1.0F;
        this.green = 1.0F;
        this.blue = 1.0F;
        this.gravity = 1.0F;
        this.size /= 2.0F;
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

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<ItemParticleOptions> {
        public Particle create(ItemParticleOptions itemParticleOptions, World world, double d, double e, double f, double g, double h, double i) {
            return new ItemParticle(world, d, e, f, g, h, i, itemParticleOptions.getItem());
        }
    }

    @Environment(EnvType.CLIENT)
    public static class SlimeBallFactory implements ParticleFactory<SimpleParticleType> {
        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new ItemParticle(world, d, e, f, new ItemStack(Items.SLIME_BALL));
        }
    }

    @Environment(EnvType.CLIENT)
    public static class SnowballFactory implements ParticleFactory<SimpleParticleType> {
        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new ItemParticle(world, d, e, f, new ItemStack(Items.SNOWBALL));
        }
    }
}

