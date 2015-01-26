package net.minecraft.client.twitch;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.stat.achievement.AchievementStat;

@Environment(EnvType.CLIENT)
public class AchievementMetadata extends StreamMetadata {
    public AchievementMetadata(AchievementStat achievementStat) {
        super("achievement");
        this.put("achievement_id", achievementStat.key);
        this.put("achievement_name", achievementStat.getDecoratedName().getString());
        this.put("achievement_description", achievementStat.getDescription());
        this.setDescription("Achievement '" + achievementStat.getDecoratedName().getString() + "' obtained!");
    }
}

