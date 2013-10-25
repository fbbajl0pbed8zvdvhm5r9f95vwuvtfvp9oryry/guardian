package net.minecraft.entity.boss;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public interface BossBarProvider {
    float getMaxHealth();

    float getHealth();

    Text getName();
}

