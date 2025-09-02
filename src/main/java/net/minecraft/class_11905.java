package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.StringHelper;

@Environment(EnvType.CLIENT)
public record class_11905(int codepoint, int modifiers) {
    public String method_74226() {
        return Character.toString(this.codepoint);
    }

    public boolean method_74227() {
        return StringHelper.isValidChar(this.codepoint);
    }
}

