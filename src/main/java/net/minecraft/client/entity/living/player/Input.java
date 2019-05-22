package net.minecraft.client.entity.living.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec2f;

@Environment(EnvType.CLIENT)
public class Input {
    public float movementSideways;
    public float movementForward;
    public boolean forward;
    public boolean backward;
    public boolean left;
    public boolean right;
    public boolean jumping;
    public boolean sneaking;

    public void tick(boolean bl, boolean bl2) {
    }

    public Vec2f getMovement() {
        return new Vec2f(this.movementSideways, this.movementForward);
    }

    public boolean m_49149051() {
        return this.movementForward > 1.0E-5F;
    }
}

