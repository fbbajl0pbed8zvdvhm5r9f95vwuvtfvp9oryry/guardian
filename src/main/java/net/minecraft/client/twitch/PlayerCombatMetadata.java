package net.minecraft.client.twitch;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.LivingEntity;

@Environment(EnvType.CLIENT)
public class PlayerCombatMetadata extends StreamMetadata {
    public PlayerCombatMetadata(LivingEntity livingEntity, LivingEntity livingEntity2) {
        super("player_combat");
        this.put("player", livingEntity.getName());
        if (livingEntity2 != null) {
            this.put("primary_opponent", livingEntity2.getName());
        }

        if (livingEntity2 != null) {
            this.setDescription("Combat between " + livingEntity.getName() + " and " + livingEntity2.getName());
        } else {
            this.setDescription("Combat between " + livingEntity.getName() + " and others");
        }
    }
}

