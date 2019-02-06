package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.item.ItemLike;
import net.minecraft.unmapped.C_2206606;
import net.minecraft.unmapped.C_3465323;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class BarrierParticle extends C_3465323 {
    private BarrierParticle(World world, double d, double e, double f, ItemLike itemLike) {
        super(world, d, e, f);
        this.m_7161721(Minecraft.getInstance().getItemRenderer().getModelShaper().getParticleIcon(itemLike));
        this.gravity = 0.0F;
        this.lifetime = 80;
        this.hasPhysics = false;
    }

    @Override
    public C_2206606 m_7185001() {
        return C_2206606.f_7709489;
    }

    @Override
    public float m_9721070(float f) {
        return 0.5F;
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new BarrierParticle(world, d, e, f, Blocks.BARRIER.asItem());
        }
    }
}

