package net.minecraft.entity.living.mob.monster.boss;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface Boss {
    float getMaxHealth();

    float getHealth();

    String getDisplayName();
}

