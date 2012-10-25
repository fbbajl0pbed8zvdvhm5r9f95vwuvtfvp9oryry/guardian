package net.minecraft.entity.boss;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface BossBarProvider {
    int method_2599();

    int method_2904();

    String method_2518();
}

