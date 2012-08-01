package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.options.GameOptions;
import net.minecraft.stat.achievement.AchievementStatFormatter;

@Environment(EnvType.CLIENT)
public class Minecraft__59268710 implements AchievementStatFormatter {
    public Minecraft__59268710(Minecraft var1) {
        this.f_98000419 = var1;
    }

    @Override
    public String format(String var1) {
        try {
            return String.format(var1, GameOptions.getKeyName(this.f_98000419.options.inventoryKey.keyCode));
        } catch (Exception var3) {
            return "Error: " + var3.getLocalizedMessage();
        }
    }
}

