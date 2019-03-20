package net.minecraft.client.sound.instance;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class MinecartWithPlayerSoundInstance extends AbstractTickableSoundInstance {
    private final PlayerEntity player;
    private final MinecartEntity minecart;

    public MinecartWithPlayerSoundInstance(PlayerEntity playerEntity, MinecartEntity minecartEntity) {
        super(SoundEvents.ENTITY_MINECART_INSIDE, SoundCategory.ANIMALS);
        this.player = playerEntity;
        this.minecart = minecartEntity;
        this.attenuation = SoundInstance.Attenuation.NONE;
        this.looping = true;
        this.period = 0;
        this.pitch = 0.0F;
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public void m_65302345() {
        if (!this.minecart.removed && this.player.isRiding() && this.player.getMount() == this.minecart) {
            float f = MathHelper.sqrt(Entity.m_23572928(this.minecart.m_94091929()));
            if (f >= 0.01) {
                this.pitch = 0.0F + MathHelper.clamp(f, 0.0F, 1.0F) * 0.75F;
            } else {
                this.pitch = 0.0F;
            }
        } else {
            this.done = true;
        }
    }
}

