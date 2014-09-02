package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.stat.StatFormatter;

@Environment(EnvType.CLIENT)
class class_4716 implements StatFormatter {
    class_4716(MinecraftClient var1) {
        this.field_913 = var1;
    }

    @Override
    public String format(String var1) {
        try {
            return String.format(var1, GameOptions.getFormattedNameForKeyCode(this.field_913.options.inventoryKey.getCode()));
        } catch (Exception var3) {
            return "Error: " + var3.getLocalizedMessage();
        }
    }
}

