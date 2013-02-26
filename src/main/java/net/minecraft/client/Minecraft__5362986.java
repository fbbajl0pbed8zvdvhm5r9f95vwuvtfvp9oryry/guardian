package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.options.GameOptions;
import net.minecraft.stat.achievement.AchievementStatFormatter;

@Environment(EnvType.CLIENT)
public class Minecraft__5362986 implements AchievementStatFormatter {
    public Minecraft__5362986(Minecraft var1) {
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

