package net.minecraft.client.entity.living.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.options.GameOptions;

@Environment(EnvType.CLIENT)
public class KeyboardInput extends Input {
    private GameOptions options;

    public KeyboardInput(GameOptions var1) {
        this.options = var1;
    }

    @Override
    public void tick() {
        this.movementSideways = 0.0F;
        this.movementForward = 0.0F;
        if (this.options.forwardKey.pressed) {
            this.movementForward++;
        }

        if (this.options.backKey.pressed) {
            this.movementForward--;
        }

        if (this.options.leftKey.pressed) {
            this.movementSideways++;
        }

        if (this.options.rightKey.pressed) {
            this.movementSideways--;
        }

        this.jumping = this.options.jumpKey.pressed;
        this.sneaking = this.options.sneakKey.pressed;
        if (this.sneaking) {
            this.movementSideways = (float)(this.movementSideways * 0.3);
            this.movementForward = (float)(this.movementForward * 0.3);
        }
    }
}

