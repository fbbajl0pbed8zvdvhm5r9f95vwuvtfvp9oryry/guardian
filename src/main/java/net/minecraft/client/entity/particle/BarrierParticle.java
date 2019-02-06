package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.item.ItemLike;
import net.minecraft.unmapped.C_36462708;
import net.minecraft.unmapped.C_47379217;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class BarrierParticle extends C_36462708 {
    private BarrierParticle(World world, double d, double e, double f, ItemLike itemLike) {
        super(world, d, e, f);
        this.m_60095883(Minecraft.getInstance().getItemRenderer().getModelShaper().getParticleIcon(itemLike));
        this.gravity = 0.0F;
        this.lifetime = 80;
        this.hasPhysics = false;
    }

    @Override
    public C_47379217 m_14529142() {
        return C_47379217.f_94587091;
    }

    @Override
    public float m_30958363(float f) {
        return 0.5F;
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new BarrierParticle(world, d, e, f, Blocks.BARRIER.asItem());
        }
    }
}

