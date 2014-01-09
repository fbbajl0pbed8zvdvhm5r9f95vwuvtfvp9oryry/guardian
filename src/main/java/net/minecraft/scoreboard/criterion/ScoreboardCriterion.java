package net.minecraft.scoreboard.criterion;

import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;

public interface ScoreboardCriterion {
    Map BY_NAME = Maps.newHashMap();
    ScoreboardCriterion DUMMY = new GenericCriterion("dummy");
    ScoreboardCriterion DEATH_COUNT = new GenericCriterion("deathCount");
    ScoreboardCriterion PLAYER_KILL_COUNT = new GenericCriterion("playerKillCount");
    ScoreboardCriterion TOTAL_KILL_COUNT = new GenericCriterion("totalKillCount");
    ScoreboardCriterion HEALTH = new HealthCriterion("health");

    String getName();

    int countScore(List list);

    boolean isReadOnly();
}

