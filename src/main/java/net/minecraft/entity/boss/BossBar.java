package net.minecraft.entity.boss;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class BossBar {
    public static float percent;
    public static int framesToLive;
    public static String name;
    public static boolean darkenSky;

    public static void update(BossBarProvider var0, boolean var1) {
        percent = (float)var0.method_2904() / var0.method_2599();
        framesToLive = 100;
        name = var0.method_2518();
        darkenSky = var1;
    }
}

