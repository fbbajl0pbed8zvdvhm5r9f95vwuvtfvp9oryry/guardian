package net.minecraft.client.twitch;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.LivingEntity;

@Environment(EnvType.CLIENT)
public class PlayerDeathMetadata extends StreamMetadata {
    public PlayerDeathMetadata(LivingEntity livingEntity, LivingEntity livingEntity2) {
        super("player_death");
        if (livingEntity != null) {
            this.put("player", livingEntity.getName());
        }

        if (livingEntity2 != null) {
            this.put("killer", livingEntity2.getName());
        }
    }
}

