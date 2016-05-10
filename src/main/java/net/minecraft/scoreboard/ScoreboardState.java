package net.minecraft.scoreboard;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.util.Formatting;
import net.minecraft.world.PersistentState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ScoreboardState extends PersistentState {
    private static final Logger LOGGER = LogManager.getLogger();
    private Scoreboard scoreboard;
    private NbtCompound nbt;

    public ScoreboardState() {
        this("scoreboard");
    }

    public ScoreboardState(String string) {
        super(string);
    }

    public void setScoreboard(Scoreboard scoreboard) {
        this.scoreboard = scoreboard;
        if (this.nbt != null) {
            this.fromNbt(this.nbt);
        }
    }

    @Override
    public void fromNbt(NbtCompound nbt) {
        if (this.scoreboard == null) {
            this.nbt = nbt;
        } else {
            this.method_4912(nbt.getList("Objectives", 10));
            this.method_4914(nbt.getList("PlayerScores", 10));
            if (nbt.contains("DisplaySlots", 10)) {
                this.deserializeDisplaySlots(nbt.getCompound("DisplaySlots"));
            }

            if (nbt.contains("Teams", 9)) {
                this.deserializeTeams(nbt.getList("Teams", 10));
            }
        }
    }

    protected void deserializeTeams(NbtList nbtList) {
        for (int i = 0; i < nbtList.size(); i++) {
            NbtCompound nbtCompound = nbtList.getCompound(i);
            String string = nbtCompound.getString("Name");
            if (string.length() > 16) {
                string = string.substring(0, 16);
            }

            Team team = this.scoreboard.addTeam(string);
            String string2 = nbtCompound.getString("DisplayName");
            if (string2.length() > 32) {
                string2 = string2.substring(0, 32);
            }

            team.setDisplayName(string2);
            if (nbtCompound.contains("TeamColor", 8)) {
                team.setFormatting(Formatting.byName(nbtCompound.getString("TeamColor")));
            }

            team.setPrefix(nbtCompound.getString("Prefix"));
            team.setSuffix(nbtCompound.getString("Suffix"));
            if (nbtCompound.contains("AllowFriendlyFire", 99)) {
                team.setFriendlyFireAllowed(nbtCompound.getBoolean("AllowFriendlyFire"));
            }

            if (nbtCompound.contains("SeeFriendlyInvisibles", 99)) {
                team.setShowFriendlyInvisibles(nbtCompound.getBoolean("SeeFriendlyInvisibles"));
            }

            if (nbtCompound.contains("NameTagVisibility", 8)) {
                AbstractTeam.VisibilityRule visibilityRule = AbstractTeam.VisibilityRule.getRuleByName(nbtCompound.getString("NameTagVisibility"));
                if (visibilityRule != null) {
                    team.method_12128(visibilityRule);
                }
            }

            if (nbtCompound.contains("DeathMessageVisibility", 8)) {
                AbstractTeam.VisibilityRule visibilityRule2 = AbstractTeam.VisibilityRule.getRuleByName(nbtCompound.getString("DeathMessageVisibility"));
                if (visibilityRule2 != null) {
                    team.setDeathMessageVisibilityRule(visibilityRule2);
                }
            }

            if (nbtCompound.contains("CollisionRule", 8)) {
                AbstractTeam.CollisionRule collisionRule = AbstractTeam.CollisionRule.method_12132(nbtCompound.getString("CollisionRule"));
                if (collisionRule != null) {
                    team.method_9353(collisionRule);
                }
            }

            this.deserializeTeamPlayers(team, nbtCompound.getList("Players", 8));
        }
    }

    protected void deserializeTeamPlayers(Team team, NbtList nbtList) {
        for (int i = 0; i < nbtList.size(); i++) {
            this.scoreboard.addPlayerToTeam(nbtList.getString(i), team.getName());
        }
    }

    protected void deserializeDisplaySlots(NbtCompound nbtCompound) {
        for (int i = 0; i < 19; i++) {
            if (nbtCompound.contains("slot_" + i, 8)) {
                String string = nbtCompound.getString("slot_" + i);
                ScoreboardObjective scoreboardObjective = this.scoreboard.getNullableObjective(string);
                this.scoreboard.setObjectiveSlot(i, scoreboardObjective);
            }
        }
    }

    protected void method_4912(NbtList nbtList) {
        for (int i = 0; i < nbtList.size(); i++) {
            NbtCompound nbtCompound = nbtList.getCompound(i);
            ScoreboardCriterion scoreboardCriterion = ScoreboardCriterion.OBJECTIVES.get(nbtCompound.getString("CriteriaName"));
            if (scoreboardCriterion != null) {
                String string = nbtCompound.getString("Name");
                if (string.length() > 16) {
                    string = string.substring(0, 16);
                }

                ScoreboardObjective scoreboardObjective = this.scoreboard.method_4884(string, scoreboardCriterion);
                scoreboardObjective.setDisplayName(nbtCompound.getString("DisplayName"));
                scoreboardObjective.setRenderType(ScoreboardCriterion.RenderType.getByName(nbtCompound.getString("RenderType")));
            }
        }
    }

    protected void method_4914(NbtList nbtList) {
        for (int i = 0; i < nbtList.size(); i++) {
            NbtCompound nbtCompound = nbtList.getCompound(i);
            ScoreboardObjective scoreboardObjective = this.scoreboard.getNullableObjective(nbtCompound.getString("Objective"));
            String string = nbtCompound.getString("Name");
            if (string.length() > 40) {
                string = string.substring(0, 40);
            }

            ScoreboardPlayerScore scoreboardPlayerScore = this.scoreboard.getPlayerScore(string, scoreboardObjective);
            scoreboardPlayerScore.setScore(nbtCompound.getInt("Score"));
            if (nbtCompound.contains("Locked")) {
                scoreboardPlayerScore.setLocked(nbtCompound.getBoolean("Locked"));
            }
        }
    }

    @Override
    public NbtCompound toNbt(NbtCompound nbt) {
        if (this.scoreboard == null) {
            LOGGER.warn("Tried to save scoreboard without having a scoreboard...");
            return nbt;
        } else {
            nbt.put("Objectives", this.serializeObjectives());
            nbt.put("PlayerScores", this.method_4916());
            nbt.put("Teams", this.serializeTeams());
            this.serializeSlots(nbt);
            return nbt;
        }
    }

    protected NbtList serializeTeams() {
        NbtList nbtList = new NbtList();

        for (Team team : this.scoreboard.getTeams()) {
            NbtCompound nbtCompound = new NbtCompound();
            nbtCompound.putString("Name", team.getName());
            nbtCompound.putString("DisplayName", team.getDisplayName());
            if (team.method_12130().getColorIndex() >= 0) {
                nbtCompound.putString("TeamColor", team.method_12130().getName());
            }

            nbtCompound.putString("Prefix", team.getPrefix());
            nbtCompound.putString("Suffix", team.getSuffix());
            nbtCompound.putBoolean("AllowFriendlyFire", team.isFriendlyFireAllowed());
            nbtCompound.putBoolean("SeeFriendlyInvisibles", team.shouldShowFriendlyInvisibles());
            nbtCompound.putString("NameTagVisibility", team.getNameTagVisibilityRule().name);
            nbtCompound.putString("DeathMessageVisibility", team.getDeathMessageVisibilityRule().name);
            nbtCompound.putString("CollisionRule", team.method_12129().name);
            NbtList nbtList2 = new NbtList();

            for (String string : team.getPlayerList()) {
                nbtList2.add(new NbtString(string));
            }

            nbtCompound.put("Players", nbtList2);
            nbtList.add(nbtCompound);
        }

        return nbtList;
    }

    protected void serializeSlots(NbtCompound nbtCompound) {
        NbtCompound nbtCompound2 = new NbtCompound();
        boolean bl = false;

        for (int i = 0; i < 19; i++) {
            ScoreboardObjective scoreboardObjective = this.scoreboard.getObjectiveForSlot(i);
            if (scoreboardObjective != null) {
                nbtCompound2.putString("slot_" + i, scoreboardObjective.getName());
                bl = true;
            }
        }

        if (bl) {
            nbtCompound.put("DisplaySlots", nbtCompound2);
        }
    }

    protected NbtList serializeObjectives() {
        NbtList nbtList = new NbtList();

        for (ScoreboardObjective scoreboardObjective : this.scoreboard.getObjectives()) {
            if (scoreboardObjective.getCriterion() != null) {
                NbtCompound nbtCompound = new NbtCompound();
                nbtCompound.putString("Name", scoreboardObjective.getName());
                nbtCompound.putString("CriteriaName", scoreboardObjective.getCriterion().getName());
                nbtCompound.putString("DisplayName", scoreboardObjective.getDisplayName());
                nbtCompound.putString("RenderType", scoreboardObjective.getRenderType().getName());
                nbtList.add(nbtCompound);
            }
        }

        return nbtList;
    }

    protected NbtList method_4916() {
        NbtList nbtList = new NbtList();

        for (ScoreboardPlayerScore scoreboardPlayerScore : this.scoreboard.method_4897()) {
            if (scoreboardPlayerScore.getObjective() != null) {
                NbtCompound nbtCompound = new NbtCompound();
                nbtCompound.putString("Name", scoreboardPlayerScore.getPlayerName());
                nbtCompound.putString("Objective", scoreboardPlayerScore.getObjective().getName());
                nbtCompound.putInt("Score", scoreboardPlayerScore.getScore());
                nbtCompound.putBoolean("Locked", scoreboardPlayerScore.isLocked());
                nbtList.add(nbtCompound);
            }
        }

        return nbtList;
    }
}

