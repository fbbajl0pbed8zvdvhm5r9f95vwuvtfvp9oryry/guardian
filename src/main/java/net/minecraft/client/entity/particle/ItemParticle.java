package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.particle.ItemParticleOptions;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.unmapped.C_2206606;
import net.minecraft.unmapped.C_3465323;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class ItemParticle extends C_3465323 {
    private final float f_9123767;
    private final float f_7777179;

    private ItemParticle(World world, double d, double e, double f, double g, double h, double i, ItemStack itemStack) {
        this(world, d, e, f, itemStack);
        this.velocityX *= 0.1F;
        this.velocityY *= 0.1F;
        this.velocityZ *= 0.1F;
        this.velocityX += g;
        this.velocityY += h;
        this.velocityZ += i;
    }

    @Override
    public C_2206606 m_7185001() {
        return C_2206606.f_7709489;
    }

    protected ItemParticle(World world, double d, double e, double f, ItemStack itemStack) {
        super(world, d, e, f, 0.0, 0.0, 0.0);
        this.m_7161721(Minecraft.getInstance().getItemRenderer().getInHandModel(itemStack, world, null).getParticleIcon());
        this.gravity = 1.0F;
        this.f_2472743 /= 2.0F;
        this.f_9123767 = this.random.nextFloat() * 3.0F;
        this.f_7777179 = this.random.nextFloat() * 3.0F;
    }

    @Override
    protected float m_0783457() {
        return this.f_6871557.getU((this.f_9123767 + 1.0F) / 4.0F * 16.0F);
    }

    @Override
    protected float m_9318665() {
        return this.f_6871557.getU(this.f_9123767 / 4.0F * 16.0F);
    }

    @Override
    protected float m_9900573() {
        return this.f_6871557.getV(this.f_7777179 / 4.0F * 16.0F);
    }

    @Override
    protected float m_8079442() {
        return this.f_6871557.getV((this.f_7777179 + 1.0F) / 4.0F * 16.0F);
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

