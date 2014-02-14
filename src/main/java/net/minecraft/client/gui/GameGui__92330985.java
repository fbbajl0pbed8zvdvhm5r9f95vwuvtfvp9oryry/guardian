package net.minecraft.client.gui;

import com.google.common.base.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.scoreboard.ScoreboardScore;

@Environment(EnvType.CLIENT)
class GameGui__92330985 implements Predicate {
    GameGui__92330985(GameGui var1) {
        this.f_48034972 = var1;
    }

    public boolean apply(ScoreboardScore var1) {
        return var1.getOwner() != null && !var1.getOwner().startsWith("#");
    }
}

