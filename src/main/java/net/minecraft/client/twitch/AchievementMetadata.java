package net.minecraft.client.twitch;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.Achievement;

@Environment(EnvType.CLIENT)
public class AchievementMetadata extends StreamMetadata {
    public AchievementMetadata(Achievement var1) {
        super("achievement");
        this.put("achievement_id", var1.name);
        this.put("achievement_name", var1.getText().asUnformattedString());
        this.put("achievement_description", var1.getDescription());
        this.setDescription("Achievement '" + var1.getText().asUnformattedString() + "' obtained!");
    }
}

