package net.minecraft.scoreboard;

import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import net.minecraft.class_2292;
import net.minecraft.util.Formatting;

public interface ScoreboardCriterion {
    Map OBJECTIVES = Maps.newHashMap();
    ScoreboardCriterion DUMMY = new GenericScoreboardCriteria("dummy");
    ScoreboardCriterion TRIGGER = new GenericScoreboardCriteria("trigger");
    ScoreboardCriterion DEATH_COUNT = new GenericScoreboardCriteria("deathCount");
    ScoreboardCriterion PLAYERS_KILLED = new GenericScoreboardCriteria("playerKillCount");
    ScoreboardCriterion TOTAL_KILLED = new GenericScoreboardCriteria("totalKillCount");
    ScoreboardCriterion HEALTH = new HealthScoreboardCriteria("health");
    ScoreboardCriterion[] TEAM_KILLS = new ScoreboardCriterion[]{
        new TeamScoreboardCriteria("teamkill.", Formatting.BLACK),
        new TeamScoreboardCriteria("teamkill.", Formatting.DARK_BLUE),
        new TeamScoreboardCriteria("teamkill.", Formatting.DARK_GREEN),
        new TeamScoreboardCriteria("teamkill.", Formatting.DARK_AQUA),
        new TeamScoreboardCriteria("teamkill.", Formatting.DARK_RED),
        new TeamScoreboardCriteria("teamkill.", Formatting.DARK_PURPLE),
        new TeamScoreboardCriteria("teamkill.", Formatting.GOLD),
        new TeamScoreboardCriteria("teamkill.", Formatting.GRAY),
        new TeamScoreboardCriteria("teamkill.", Formatting.DARK_GRAY),
        new TeamScoreboardCriteria("teamkill.", Formatting.BLUE),
        new TeamScoreboardCriteria("teamkill.", Formatting.GREEN),
        new TeamScoreboardCriteria("teamkill.", Formatting.AQUA),
        new TeamScoreboardCriteria("teamkill.", Formatting.RED),
        new TeamScoreboardCriteria("teamkill.", Formatting.LIGHT_PURPLE),
        new TeamScoreboardCriteria("teamkill.", Formatting.YELLOW),
        new TeamScoreboardCriteria("teamkill.", Formatting.WHITE)
    };
    ScoreboardCriterion[] KILLED_BY_TEAM = new ScoreboardCriterion[]{
        new TeamScoreboardCriteria("killedByTeam.", Formatting.BLACK),
        new TeamScoreboardCriteria("killedByTeam.", Formatting.DARK_BLUE),
        new TeamScoreboardCriteria("killedByTeam.", Formatting.DARK_GREEN),
        new TeamScoreboardCriteria("killedByTeam.", Formatting.DARK_AQUA),
        new TeamScoreboardCriteria("killedByTeam.", Formatting.DARK_RED),
        new TeamScoreboardCriteria("killedByTeam.", Formatting.DARK_PURPLE),
        new TeamScoreboardCriteria("killedByTeam.", Formatting.GOLD),
        new TeamScoreboardCriteria("killedByTeam.", Formatting.GRAY),
        new TeamScoreboardCriteria("killedByTeam.", Formatting.DARK_GRAY),
        new TeamScoreboardCriteria("killedByTeam.", Formatting.BLUE),
        new TeamScoreboardCriteria("killedByTeam.", Formatting.GREEN),
        new TeamScoreboardCriteria("killedByTeam.", Formatting.AQUA),
        new TeamScoreboardCriteria("killedByTeam.", Formatting.RED),
        new TeamScoreboardCriteria("killedByTeam.", Formatting.LIGHT_PURPLE),
        new TeamScoreboardCriteria("killedByTeam.", Formatting.YELLOW),
        new TeamScoreboardCriteria("killedByTeam.", Formatting.WHITE)
    };

    String getName();

    int method_4918(List players);

    boolean isReadOnly();

    class_2292 method_9367();
}

