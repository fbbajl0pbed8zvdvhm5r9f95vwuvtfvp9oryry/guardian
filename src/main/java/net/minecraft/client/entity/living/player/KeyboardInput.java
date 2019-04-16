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
    public void tick(boolean bl, boolean bl2) {
        this.forward = this.options.forwardKey.isPressed();
        this.backward = this.options.backKey.isPressed();
        this.left = this.options.leftKey.isPressed();
        this.right = this.options.rightKey.isPressed();
        this.movementForward = this.forward == this.backward ? 0.0F : (this.forward ? 1 : -1);
        this.movementSideways = this.left == this.right ? 0.0F : (this.left ? 1 : -1);
        this.jumping = this.options.jumpKey.isPressed();
        this.sneaking = this.options.sneakKey.isPressed();
        if (!bl2 && (this.sneaking || bl)) {
            this.movementSideways = (float)(this.movementSideways * 0.3);
            this.movementForward = (float)(this.movementForward * 0.3);
        }
    }
}

