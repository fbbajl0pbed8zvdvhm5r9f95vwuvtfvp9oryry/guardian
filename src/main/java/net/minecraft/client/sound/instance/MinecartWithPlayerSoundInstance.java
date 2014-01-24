package net.minecraft.client.sound.instance;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class MinecartWithPlayerSoundInstance extends AbstractTickableSoundInstance {
    private final PlayerEntity player;
    private final MinecartEntity minecart;

    public MinecartWithPlayerSoundInstance(PlayerEntity var1, MinecartEntity var2) {
        super(new Identifier("minecraft:minecart.inside"));
        this.player = var1;
        this.minecart = var2;
        this.attenuation = SoundInstance__Attenuation.NONE;
        this.looping = true;
        this.period = 0;
    }

    @Override
    public void tick() {
        if (!this.minecart.removed && this.player.isRiding() && this.player.vehicle == this.minecart) {
            float var1 = MathHelper.sqrt(this.minecart.velocityX * this.minecart.velocityX + this.minecart.velocityZ * this.minecart.velocityZ);
            if (var1 >= 0.01) {
                this.volume = 0.0F + MathHelper.clamp(var1, 0.0F, 1.0F) * 0.75F;
            } else {
                this.volume = 0.0F;
            }
        } else {
            this.done = true;
        }
    }
}

