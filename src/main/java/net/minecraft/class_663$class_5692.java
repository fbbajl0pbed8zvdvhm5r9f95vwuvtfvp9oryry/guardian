package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.BlockLeakParticle;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
class class_663$class_5692 extends BlockLeakParticle.ContinuousFalling {
    private class_663$class_5692(ClientWorld clientWorld, double d, double e, double f, Fluid fluid, ParticleEffect particleEffect) {
        super(clientWorld, d, e, f, fluid, particleEffect);
    }

    @Override
    protected void updateVelocity() {
        if (this.onGround) {
            this.markDead();
            this.world.addParticle(this.nextParticle, this.x, this.y, this.z, 0.0, 0.0, 0.0);
            SoundEvent soundEvent = this.method_32791() == Fluids.LAVA
                ? SoundEvents.BLOCK_POINTED_DRIPSTONE_DRIP_LAVA
                : SoundEvents.BLOCK_POINTED_DRIPSTONE_DRIP_WATER;
            float f = MathHelper.method_32750(this.random, 0.3F, 1.0F);
            this.world.playSound(this.x, this.y, this.z, soundEvent, SoundCategory.BLOCKS, f, 1.0F, false);
        }
    }
}

