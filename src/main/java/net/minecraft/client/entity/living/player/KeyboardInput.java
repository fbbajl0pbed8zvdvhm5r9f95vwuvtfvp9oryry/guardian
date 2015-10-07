package net.minecraft.client.entity.living.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.options.GameOptions;

@Environment(EnvType.CLIENT)
public class KeyboardInput extends Input {
    private final GameOptions options;

    public KeyboardInput(GameOptions gameOptions) {
        this.options = gameOptions;
    }

    @Override
    public void tick() {
        this.movementSideways = 0.0F;
        this.movementForward = 0.0F;
        if (this.options.forwardKey.isPressed()) {
            this.movementForward++;
            this.forward = true;
        } else {
            this.forward = false;
        }

        if (this.options.backKey.isPressed()) {
            this.movementForward--;
            this.backward = true;
        } else {
            this.backward = false;
        }

        if (this.options.leftKey.isPressed()) {
            this.movementSideways++;
            this.left = true;
        } else {
            this.left = false;
        }

        if (this.options.rightKey.isPressed()) {
            this.movementSideways--;
            this.right = true;
        } else {
            this.right = false;
        }

        this.jumping = this.options.jumpKey.isPressed();
        this.sneaking = this.options.sneakKey.isPressed();
        if (this.sneaking) {
            this.movementSideways = (float)(this.movementSideways * 0.3);
            this.movementForward = (float)(this.movementForward * 0.3);
        }
    }
}

