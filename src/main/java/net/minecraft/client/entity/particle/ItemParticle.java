package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class ItemParticle extends Particle {
    protected ItemParticle(World world, double d, double e, double f, Item item) {
        this(world, d, e, f, item, 0);
    }

    protected ItemParticle(World world, double d, double e, double f, double g, double h, double i, Item item, int j) {
        this(world, d, e, f, item, j);
        this.velocityX *= 0.1F;
        this.velocityY *= 0.1F;
        this.velocityZ *= 0.1F;
        this.velocityX += g;
        this.velocityY += h;
        this.velocityZ += i;
    }

    protected ItemParticle(World world, double d, double e, double f, Item item, int i) {
        super(world, d, e, f, 0.0, 0.0, 0.0);
        this.setTexture(Minecraft.getInstance().getItemRenderer().getModelShaper().getParticleIcon(item, i));
        this.red = 1.0F;
        this.green = 1.0F;
        this.blue = 1.0F;
        this.gravity = Blocks.SNOW.gravity;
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

        float q = (float)(this.lastX + (this.x - this.lastX) * f - lerpCameraX);
        float r = (float)(this.lastY + (this.y - this.lastY) * f - lerpCameraY);
        float s = (float)(this.lastZ + (this.z - this.lastZ) * f - lerpCameraZ);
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
    public static class Factory implements ParticleFactory {
        @Override
        public Particle create(int i, World world, double d, double e, double f, double g, double h, double j, int... is) {
            int k = is.length > 1 ? is[1] : 0;
            return new ItemParticle(world, d, e, f, g, h, j, Item.byId(is[0]), k);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class SlimeBallFactory implements ParticleFactory {
        @Override
        public Particle create(int i, World world, double d, double e, double f, double g, double h, double j, int... is) {
            return new ItemParticle(world, d, e, f, Items.SLIME_BALL);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class SnowballFactory implements ParticleFactory {
        @Override
        public Particle create(int i, World world, double d, double e, double f, double g, double h, double j, int... is) {
            return new ItemParticle(world, d, e, f, Items.SNOWBALL);
        }
    }
}

