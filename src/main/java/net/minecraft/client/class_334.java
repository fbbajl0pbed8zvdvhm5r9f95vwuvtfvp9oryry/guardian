package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.option.GameOptions;
import net.minecraft.stat.StatFormatter;

@Environment(EnvType.CLIENT)
class class_334 implements StatFormatter {
    class_334(MinecraftClient var1) {
        this.field_917 = var1;
    }

    @Override
    public String format(String var1) {
        try {
            return String.format(var1, GameOptions.getFormattedNameForKeyCode(this.field_917.options.inventoryKey.getCode()));
        } catch (Exception var3) {
            return "Error: " + var3.getLocalizedMessage();
        }
    }
}

