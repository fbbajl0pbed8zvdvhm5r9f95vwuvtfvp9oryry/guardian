package net.minecraft.entity.boss;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface BossBarProvider {
    float getMaxHealth();

    float getHealth();

    String method_2518();
}

