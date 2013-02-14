package net.minecraft.scoreboard.criterion;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.entity.mob.player.PlayerEntity;

public interface ScoreboardCriterion {
    Map<String, ScoreboardCriterion> BY_NAME = new HashMap<>();
    ScoreboardCriterion DUMMY = new GenericCriterion("dummy");
    ScoreboardCriterion DEATH_COUNT = new GenericCriterion("deathCount");
    ScoreboardCriterion PLAYER_KILL_COUNT = new GenericCriterion("playerKillCount");
    ScoreboardCriterion TOTAL_KILL_COUNT = new GenericCriterion("totalKillCount");
    ScoreboardCriterion HEALTH = new HealthCriterion("health");

    String getName();

    int countScore(List<PlayerEntity> list);

    boolean isReadOnly();
}

