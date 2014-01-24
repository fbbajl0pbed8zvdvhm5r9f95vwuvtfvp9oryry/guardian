package net.minecraft.entity.living.mob.monster.boss;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public interface Boss {
    float getMaxHealth();

    float getHealth();

    Text getDisplayName();
}

