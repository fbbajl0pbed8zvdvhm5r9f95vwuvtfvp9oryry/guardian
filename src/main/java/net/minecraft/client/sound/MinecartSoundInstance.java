package net.minecraft.client.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_1901;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class MinecartSoundInstance extends MovingSoundInstance {
    private final PlayerEntity player;
    private final AbstractMinecartEntity minecart;

    public MinecartSoundInstance(PlayerEntity var1, AbstractMinecartEntity var2) {
        super(new Identifier("minecraft:minecart.inside"));
        this.player = var1;
        this.minecart = var2;
        this.field_8143 = class_1901.NONE;
        this.repeat = true;
        this.repeatDelay = 0;
    }

    @Override
    public void tick() {
        if (!this.minecart.removed && this.player.hasVehicle() && this.player.vehicle == this.minecart) {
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

