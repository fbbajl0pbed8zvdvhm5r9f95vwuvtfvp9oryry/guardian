package net.minecraft.client.entity.living.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Input {
    public float movementSideways = 0.0F;
    public float movementForward = 0.0F;
    public boolean jumping = false;
    public boolean sneaking = false;

    public void tick() {
    }
}

