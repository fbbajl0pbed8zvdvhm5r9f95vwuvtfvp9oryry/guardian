package net.minecraft.client.twitch;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;

@Environment(EnvType.CLIENT)
public class CombatMetadata extends StreamMetadata {
    public CombatMetadata(LivingEntity var1, LivingEntity var2) {
        super("player_combat");
        this.put("player", var1.getTranslationKey());
        if (var2 != null) {
            this.put("primary_opponent", var2.getTranslationKey());
        }

        if (var2 != null) {
            this.setDescription("Combat between " + var1.getTranslationKey() + " and " + var2.getTranslationKey());
        } else {
            this.setDescription("Combat between " + var1.getTranslationKey() + " and others");
        }
    }
}

