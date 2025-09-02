package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record class_11909(double x, double y, class_11910 buttonInfo) implements class_11907 {
    @Override
    public int method_74228() {
        return this.method_74245();
    }

    public int method_74245() {
        return this.buttonInfo().button();
    }

    @Override
    public int modifiers() {
        return this.buttonInfo().modifiers();
    }
}

