package net.minecraft.client.twitch;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.LivingEntity;

@Environment(EnvType.CLIENT)
public class PlayerCombatMetadata extends StreamMetadata {
    public PlayerCombatMetadata(LivingEntity var1, LivingEntity var2) {
        super("player_combat");
        this.put("player", var1.getName());
        if (var2 != null) {
            this.put("primary_opponent", var2.getName());
        }

        if (var2 != null) {
            this.setDescription("Combat between " + var1.getName() + " and " + var2.getName());
        } else {
            this.setDescription("Combat between " + var1.getName() + " and others");
        }
    }
}

