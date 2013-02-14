package net.minecraft.client.Minecraft$net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.options.GameOptions;
import net.minecraft.stat.achievement.AchievementStatFormatter;

@Environment(EnvType.CLIENT)
class Minecraft__8 implements AchievementStatFormatter {
    Minecraft__8(Minecraft var1) {
        this.f_4737537 = var1;
    }

    @Override
    public String format(String var1) {
        try {
            return String.format(var1, GameOptions.getKeyName(this.f_4737537.options.inventoryKey.keyCode));
        } catch (Exception var3) {
            return "Error: " + var3.getLocalizedMessage();
        }
    }
}

