package net.minecraft.client;

import java.awt.Component;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.option.GameOptions;
import org.lwjgl.input.Mouse;

@Environment(EnvType.CLIENT)
public class MouseInput {
    private final Component origin;
    private final GameOptions field_5046;
    public int x;
    public int y;

    public MouseInput(Component var1, GameOptions var2) {
        this.origin = var1;
        this.field_5046 = var2;
    }

    public void lockMouse() {
        Mouse.setGrabbed(true);
        this.x = 0;
        this.y = 0;
    }

    public void grabMouse() {
        int var1 = this.origin.getWidth();
        int var2 = this.origin.getHeight();
        if (this.origin.getParent() != null) {
            var1 = this.origin.getParent().getWidth();
            var2 = this.origin.getParent().getHeight();
        }

        Mouse.setCursorPosition(var1 / 2, var2 / 2);
        Mouse.setGrabbed(false);
    }

    public void updateMouse() {
        this.x = Mouse.getDX();
        this.y = Mouse.getDY();
    }
}

