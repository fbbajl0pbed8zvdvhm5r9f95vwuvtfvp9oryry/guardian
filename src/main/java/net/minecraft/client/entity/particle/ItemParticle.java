package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.particle.ItemParticleOptions;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.unmapped.C_36462708;
import net.minecraft.unmapped.C_47379217;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class ItemParticle extends C_36462708 {
    private final float f_69712332;
    private final float f_29433887;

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
    public C_47379217 m_14529142() {
        return C_47379217.f_94587091;
    }

    protected ItemParticle(World world, double d, double e, double f, ItemStack itemStack) {
        super(world, d, e, f, 0.0, 0.0, 0.0);
        this.m_60095883(Minecraft.getInstance().getItemRenderer().getInHandModel(itemStack, world, null).getParticleIcon());
        this.gravity = 1.0F;
        this.f_76916121 /= 2.0F;
        this.f_69712332 = this.random.nextFloat() * 3.0F;
        this.f_29433887 = this.random.nextFloat() * 3.0F;
    }

    @Override
    protected float m_88347102() {
        return this.f_08967018.getU((this.f_69712332 + 1.0F) / 4.0F * 16.0F);
    }

    @Override
    protected float m_09923853() {
        return this.f_08967018.getU(this.f_69712332 / 4.0F * 16.0F);
    }

    @Override
    protected float m_08353743() {
        return this.f_08967018.getV(this.f_29433887 / 4.0F * 16.0F);
    }

    @Override
    protected float m_87273612() {
        return this.f_08967018.getV((this.f_29433887 + 1.0F) / 4.0F * 16.0F);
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

