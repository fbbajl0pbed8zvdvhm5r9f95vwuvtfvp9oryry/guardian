package net.minecraft.scoreboard;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion;
import net.minecraft.scoreboard.team.AbstractTeam;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.text.Formatting;
import net.minecraft.world.saveddata.SavedData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SavedScoreboardData extends SavedData {
    private static final Logger LOGGER = LogManager.getLogger();
    private Scoreboard scoreboard;
    private NbtCompound nbt;

    public SavedScoreboardData() {
        this("scoreboard");
    }

    public SavedScoreboardData(String string) {
        super(string);
    }

    public void setScoreboard(Scoreboard scoreboard) {
        this.scoreboard = scoreboard;
        if (this.nbt != null) {
            this.readNbt(this.nbt);
        }
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        if (this.scoreboard == null) {
            this.nbt = nbtCompound;
        } else {
            this.readObjectivesFromNbt(nbtCompound.getList("Objectives", 10));
            this.readScoresFromNbt(nbtCompound.getList("PlayerScores", 10));
            if (nbtCompound.contains("DisplaySlots", 10)) {
                this.readDisplaySlotsFromNbt(nbtCompound.getCompound("DisplaySlots"));
            }

            if (nbtCompound.contains("Teams", 9)) {
                this.readTeamsFromNbt(nbtCompound.getList("Teams", 10));
            }
        }
    }

    protected void readTeamsFromNbt(NbtList nbtList) {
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
                team.setColor(Formatting.byName(nbtCompound.getString("TeamColor")));
            }

            team.setPrefix(nbtCompound.getString("Prefix"));
            team.setSuffix(nbtCompound.getString("Suffix"));
            if (nbtCompound.contains("AllowFriendlyFire", 99)) {
                team.setAllowFriendlyFire(nbtCompound.getBoolean("AllowFriendlyFire"));
            }

            if (nbtCompound.contains("SeeFriendlyInvisibles", 99)) {
                team.setShowFriendlyInvisibles(nbtCompound.getBoolean("SeeFriendlyInvisibles"));
            }

            if (nbtCompound.contains("NameTagVisibility", 8)) {
                AbstractTeam.Visibility visibility = AbstractTeam.Visibility.byKey(nbtCompound.getString("NameTagVisibility"));
                if (visibility != null) {
                    team.setNameTagVisibility(visibility);
                }
            }

            if (nbtCompound.contains("DeathMessageVisibility", 8)) {
                AbstractTeam.Visibility visibility2 = AbstractTeam.Visibility.byKey(nbtCompound.getString("DeathMessageVisibility"));
                if (visibility2 != null) {
                    team.setDeathMessageVisibility(visibility2);
                }
            }

            if (nbtCompound.contains("CollisionRule", 8)) {
                AbstractTeam.CollisionRule collisionRule = AbstractTeam.CollisionRule.byKey(nbtCompound.getString("CollisionRule"));
                if (collisionRule != null) {
                    team.setCollisionRule(collisionRule);
                }
            }

            this.readTeamMembersFromNbt(team, nbtCompound.getList("Players", 8));
        }
    }

    protected void readTeamMembersFromNbt(Team team, NbtList nbtList) {
        for (int i = 0; i < nbtList.size(); i++) {
            this.scoreboard.addMemberToTeam(nbtList.getString(i), team.getName());
        }
    }

    protected void readDisplaySlotsFromNbt(NbtCompound nbtCompound) {
        for (int i = 0; i < 19; i++) {
            if (nbtCompound.contains("slot_" + i, 8)) {
                String string = nbtCompound.getString("slot_" + i);
                ScoreboardObjective scoreboardObjective = this.scoreboard.getObjective(string);
                this.scoreboard.setDisplayObjective(i, scoreboardObjective);
            }
        }
    }

    protected void readObjectivesFromNbt(NbtList nbtList) {
        for (int i = 0; i < nbtList.size(); i++) {
            NbtCompound nbtCompound = nbtList.getCompound(i);
            ScoreboardCriterion scoreboardCriterion = ScoreboardCriterion.BY_NAME.get(nbtCompound.getString("CriteriaName"));
            if (scoreboardCriterion != null) {
                String string = nbtCompound.getString("Name");
                if (string.length() > 16) {
                    string = string.substring(0, 16);
                }

                ScoreboardObjective scoreboardObjective = this.scoreboard.createObjective(string, scoreboardCriterion);
                scoreboardObjective.setDisplayName(nbtCompound.getString("DisplayName"));
                scoreboardObjective.setRenderType(ScoreboardCriterion.RenderType.byKey(nbtCompound.getString("RenderType")));
            }
        }
    }

    protected void readScoresFromNbt(NbtList nbtList) {
        for (int i = 0; i < nbtList.size(); i++) {
            NbtCompound nbtCompound = nbtList.getCompound(i);
            ScoreboardObjective scoreboardObjective = this.scoreboard.getObjective(nbtCompound.getString("Objective"));
            String string = nbtCompound.getString("Name");
            if (string.length() > 40) {
                string = string.substring(0, 40);
            }

            ScoreboardScore scoreboardScore = this.scoreboard.getScore(string, scoreboardObjective);
            scoreboardScore.set(nbtCompound.getInt("Score"));
            if (nbtCompound.contains("Locked")) {
                scoreboardScore.setLocked(nbtCompound.getBoolean("Locked"));
            }
        }
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        if (this.scoreboard == null) {
            LOGGER.warn("Tried to save scoreboard without having a scoreboard...");
            return nbtCompound;
        } else {
            nbtCompound.put("Objectives", this.objectivesToNbt());
            nbtCompound.put("PlayerScores", this.scoresToNbt());
            nbtCompound.put("Teams", this.teamsToNbt());
            this.writeDisplaySlots(nbtCompound);
            return nbtCompound;
        }
    }

    protected NbtList teamsToNbt() {
        NbtList nbtList = new NbtList();

        for (Team team : this.scoreboard.getTeams()) {
            NbtCompound nbtCompound = new NbtCompound();
            nbtCompound.putString("Name", team.getName());
            nbtCompound.putString("DisplayName", team.getDisplayName());
            if (team.getColor().getId() >= 0) {
                nbtCompound.putString("TeamColor", team.getColor().getName());
            }

            nbtCompound.putString("Prefix", team.getPrefix());
            nbtCompound.putString("Suffix", team.getSuffix());
            nbtCompound.putBoolean("AllowFriendlyFire", team.allowFriendlyFire());
            nbtCompound.putBoolean("SeeFriendlyInvisibles", team.showFriendlyInvisibles());
            nbtCompound.putString("NameTagVisibility", team.getNameTagVisibility().key);
            nbtCompound.putString("DeathMessageVisibility", team.getDeathMessageVisibility().key);
            nbtCompound.putString("CollisionRule", team.getCollisionRule().key);
            NbtList nbtList2 = new NbtList();

            for (String string : team.getMembers()) {
                nbtList2.addElement(new NbtString(string));
            }

            nbtCompound.put("Players", nbtList2);
            nbtList.addElement(nbtCompound);
        }

        return nbtList;
    }

    protected void writeDisplaySlots(NbtCompound nbtCompound) {
        NbtCompound nbtCompound2 = new NbtCompound();
        boolean bl = false;

        for (int i = 0; i < 19; i++) {
            ScoreboardObjective scoreboardObjective = this.scoreboard.getDisplayObjective(i);
            if (scoreboardObjective != null) {
                nbtCompound2.putString("slot_" + i, scoreboardObjective.getName());
                bl = true;
            }
        }

        if (bl) {
            nbtCompound.put("DisplaySlots", nbtCompound2);
        }
    }

    protected NbtList objectivesToNbt() {
        NbtList nbtList = new NbtList();

        for (ScoreboardObjective scoreboardObjective : this.scoreboard.getObjectives()) {
            if (scoreboardObjective.getCriterion() != null) {
                NbtCompound nbtCompound = new NbtCompound();
                nbtCompound.putString("Name", scoreboardObjective.getName());
                nbtCompound.putString("CriteriaName", scoreboardObjective.getCriterion().getName());
                nbtCompound.putString("DisplayName", scoreboardObjective.getDisplayName());
                nbtCompound.putString("RenderType", scoreboardObjective.getRenderType().getKey());
                nbtList.addElement(nbtCompound);
            }
        }

        return nbtList;
    }

    protected NbtList scoresToNbt() {
        NbtList nbtList = new NbtList();

        for (ScoreboardScore scoreboardScore : this.scoreboard.getScores()) {
            if (scoreboardScore.getObjective() != null) {
                NbtCompound nbtCompound = new NbtCompound();
                nbtCompound.putString("Name", scoreboardScore.getOwner());
                nbtCompound.putString("Objective", scoreboardScore.getObjective().getName());
                nbtCompound.putInt("Score", scoreboardScore.get());
                nbtCompound.putBoolean("Locked", scoreboardScore.isLocked());
                nbtList.addElement(nbtCompound);
            }
        }

        return nbtList;
    }
}

