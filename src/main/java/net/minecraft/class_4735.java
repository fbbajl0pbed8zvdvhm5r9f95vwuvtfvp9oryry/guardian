package net.minecraft;

import com.google.common.base.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.scoreboard.ScoreboardPlayerScore;

@Environment(EnvType.CLIENT)
class class_4735 implements Predicate {
    class_4735(InGameHud var1) {
        this.field_10351 = var1;
    }

    public boolean apply(ScoreboardPlayerScore var1) {
        return var1.getPlayerName() != null && !var1.getPlayerName().startsWith("#");
    }
}

