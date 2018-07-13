package net.minecraft.scoreboard;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion;
import net.minecraft.scoreboard.team.AbstractTeam;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.text.Formatting;
import net.minecraft.text.Text;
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
            this.scoreboard.scoresFromNbt(nbtCompound.getList("PlayerScores", 10));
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
            Text text = Text.Serializer.fromJson(nbtCompound.getString("DisplayName"));
            if (text != null) {
                team.setDisplayName(text);
            }

            if (nbtCompound.contains("TeamColor", 8)) {
                team.setColor(Formatting.byName(nbtCompound.getString("TeamColor")));
            }

            if (nbtCompound.contains("AllowFriendlyFire", 99)) {
                team.setShowFriendlyInvisibles(nbtCompound.getBoolean("AllowFriendlyFire"));
            }

            if (nbtCompound.contains("SeeFriendlyInvisibles", 99)) {
                team.setAllowFriendlyFire(nbtCompound.getBoolean("SeeFriendlyInvisibles"));
            }

            if (nbtCompound.contains("MemberNamePrefix", 8)) {
                Text text2 = Text.Serializer.fromJson(nbtCompound.getString("MemberNamePrefix"));
                if (text2 != null) {
                    team.setPrefix(text2);
                }
            }

            if (nbtCompound.contains("MemberNameSuffix", 8)) {
                Text text3 = Text.Serializer.fromJson(nbtCompound.getString("MemberNameSuffix"));
                if (text3 != null) {
                    team.setSuffix(text3);
                }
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
            this.scoreboard.addMemberToTeam(nbtList.getString(i), team);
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
            ScoreboardCriterion scoreboardCriterion = ScoreboardCriterion.byName(nbtCompound.getString("CriteriaName"));
            if (scoreboardCriterion != null) {
                String string = nbtCompound.getString("Name");
                if (string.length() > 16) {
                    string = string.substring(0, 16);
                }

                Text text = Text.Serializer.fromJson(nbtCompound.getString("DisplayName"));
                ScoreboardCriterion.RenderType renderType = ScoreboardCriterion.RenderType.byKey(nbtCompound.getString("RenderType"));
                this.scoreboard.createObjective(string, scoreboardCriterion, text, renderType);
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
            nbtCompound.put("PlayerScores", this.scoreboard.scoresToNbt());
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
            nbtCompound.putString("DisplayName", Text.Serializer.toJson(team.getDisplayName()));
            if (team.getColor().getId() >= 0) {
                nbtCompound.putString("TeamColor", team.getColor().getName());
            }

            nbtCompound.putBoolean("AllowFriendlyFire", team.allowFriendlyFire());
            nbtCompound.putBoolean("SeeFriendlyInvisibles", team.showFriendlyInvisibles());
            nbtCompound.putString("MemberNamePrefix", Text.Serializer.toJson(team.getPrefix()));
            nbtCompound.putString("MemberNameSuffix", Text.Serializer.toJson(team.getSuffix()));
            nbtCompound.putString("NameTagVisibility", team.getNameTagVisibility().key);
            nbtCompound.putString("DeathMessageVisibility", team.getDeathMessageVisibility().key);
            nbtCompound.putString("CollisionRule", team.getCollisionRule().key);
            NbtList nbtList2 = new NbtList();

            for (String string : team.getMembers()) {
                nbtList2.add(new NbtString(string));
            }

            nbtCompound.put("Players", nbtList2);
            nbtList.add(nbtCompound);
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
                nbtCompound.putString("DisplayName", Text.Serializer.toJson(scoreboardObjective.getDisplayName()));
                nbtCompound.putString("RenderType", scoreboardObjective.getRenderType().getKey());
                nbtList.add(nbtCompound);
            }
        }

        return nbtList;
    }
}

