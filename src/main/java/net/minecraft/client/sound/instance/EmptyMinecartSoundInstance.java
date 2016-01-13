package net.minecraft.client.sound.instance;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class EmptyMinecartSoundInstance extends AbstractTickableSoundInstance {
    private final MinecartEntity minecart;
    private float pitch = 0.0F;

    public EmptyMinecartSoundInstance(MinecartEntity minecartEntity) {
        super(SoundEvents.ENTITY_MINECART_RIDING, SoundCategory.ANIMALS);
        this.minecart = minecartEntity;
        this.looping = true;
        this.period = 0;
    }

    @Override
    public void tick() {
        if (this.minecart.removed) {
            this.done = true;
        } else {
            this.x = (float)this.minecart.x;
            this.y = (float)this.minecart.y;
            this.z = (float)this.minecart.z;
            float f = MathHelper.sqrt(this.minecart.velocityX * this.minecart.velocityX + this.minecart.velocityZ * this.minecart.velocityZ);
            if (f >= 0.01) {
                this.pitch = MathHelper.clamp(this.pitch + 0.0025F, 0.0F, 1.0F);
                this.volume = 0.0F + MathHelper.clamp(f, 0.0F, 0.5F) * 0.7F;
            } else {
                this.pitch = 0.0F;
                this.volume = 0.0F;
            }
        }
    }
}

