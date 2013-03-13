package net.minecraft.scoreboard;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public interface ScoreboardCriterion {
    Map OBJECTIVES = new HashMap();
    ScoreboardCriterion DUMMY = new GenericScoreboardCriteria("dummy");
    ScoreboardCriterion DEATH_COUNT = new GenericScoreboardCriteria("deathCount");
    ScoreboardCriterion PLAYERS_KILLED = new GenericScoreboardCriteria("playerKillCount");
    ScoreboardCriterion TOTAL_KILLED = new GenericScoreboardCriteria("totalKillCount");
    ScoreboardCriterion HEALTH = new HealthScoreboardCriteria("health");

    String getName();

    int method_4918(List players);

    boolean isReadOnly();
}

