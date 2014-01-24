package net.minecraft.client.twitch;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.LivingEntity;

@Environment(EnvType.CLIENT)
public class PlayerDeathMetadata extends StreamMetadata {
    public PlayerDeathMetadata(LivingEntity var1, LivingEntity var2) {
        super("player_death");
        if (var1 != null) {
            this.put("player", var1.getName());
        }

        if (var2 != null) {
            this.put("killer", var2.getName());
        }
    }
}

