package net.minecraft.client.gui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.mob.monster.boss.Boss;

@Environment(EnvType.CLIENT)
public final class BossBar {
    public static float health;
    public static int timer;
    public static String name;
    public static boolean modifiesSkyColor;

    public static void update(Boss boss, boolean bl) {
        health = boss.getHealth() / boss.getMaxHealth();
        timer = 100;
        name = boss.getDisplayName().getFormattedString();
        modifiesSkyColor = bl;
    }
}

