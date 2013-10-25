package net.minecraft.client.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class MinecartMovingSoundInstance extends MovingSoundInstance {
    private final AbstractMinecartEntity minecart;
    private float field_8146 = 0.0F;

    public MinecartMovingSoundInstance(AbstractMinecartEntity var1) {
        super(new Identifier("minecraft:minecart.base"));
        this.minecart = var1;
        this.repeat = true;
        this.repeatDelay = 0;
    }

    @Override
    public void tick() {
        if (this.minecart.removed) {
            this.done = true;
        } else {
            this.x = (float)this.minecart.x;
            this.y = (float)this.minecart.y;
            this.z = (float)this.minecart.z;
            float var1 = MathHelper.sqrt(this.minecart.velocityX * this.minecart.velocityX + this.minecart.velocityZ * this.minecart.velocityZ);
            if (var1 >= 0.01) {
                this.field_8146 = MathHelper.clamp(this.field_8146 + 0.0025F, 0.0F, 1.0F);
                this.volume = 0.0F + MathHelper.clamp(var1, 0.0F, 0.5F) * 0.7F;
            } else {
                this.field_8146 = 0.0F;
                this.volume = 0.0F;
            }
        }
    }
}

