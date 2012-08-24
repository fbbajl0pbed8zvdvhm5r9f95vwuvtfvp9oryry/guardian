package net.minecraft.entity.mob.monster.boss;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface Boss {
    int getMaxHealth();

    int getDisplayHealth();

    String getDisplayName();
}

