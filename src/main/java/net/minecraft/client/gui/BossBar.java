package net.minecraft.client.gui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.mob.monster.boss.Boss;

@Environment(EnvType.CLIENT)
public final class BossBar {
    public static float health;
    public static int timer;
    public static String name;

    public static void update(Boss var0) {
        health = (float)var0.getDisplayHealth() / var0.getMaxHealth();
        timer = 100;
        name = var0.getDisplayName();
    }
}

