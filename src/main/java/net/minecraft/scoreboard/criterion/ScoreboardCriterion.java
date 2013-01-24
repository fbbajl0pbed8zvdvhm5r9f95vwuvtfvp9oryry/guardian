package net.minecraft.scoreboard.criterion;

import java.util.HashMap;
import java.util.Map;

public interface ScoreboardCriterion {
    Map BY_NAME = new HashMap();
    ScoreboardCriterion DUMMY = new GenericCriterion("dummy");
    ScoreboardCriterion DEATH_COUNT = new GenericCriterion("deathCount");
    ScoreboardCriterion PLAYER_KILL_COUNT = new GenericCriterion("playerKillCount");
    ScoreboardCriterion TOTAL_KILL_COUNT = new GenericCriterion("totalKillCount");

    String getName();
}

