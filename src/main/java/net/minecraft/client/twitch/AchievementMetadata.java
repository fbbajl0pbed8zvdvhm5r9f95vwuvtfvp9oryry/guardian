package net.minecraft.client.twitch;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.stat.achievement.AchievementStat;

@Environment(EnvType.CLIENT)
public class AchievementMetadata extends StreamMetadata {
    public AchievementMetadata(AchievementStat var1) {
        super("achievement");
        this.put("achievement_id", var1.key);
        this.put("achievement_name", var1.getDecoratedName().getString());
        this.put("achievement_description", var1.getDescription());
        this.setDescription("Achievement '" + var1.getDecoratedName().getString() + "' obtained!");
    }
}

