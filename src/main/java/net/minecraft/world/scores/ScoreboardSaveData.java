package net.minecraft.world.scores;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ScoreboardSaveData extends SavedData {
    private static final Logger LOGGER = LogManager.getLogger();
    private Scoreboard scoreboard;
    private CompoundTag delayLoad;

    public ScoreboardSaveData() {
        super("scoreboard");
    }

    public void setScoreboard(Scoreboard scoreboard) {
        this.scoreboard = scoreboard;
        if (this.delayLoad != null) {
            this.load(this.delayLoad);
        }
    }

    @Override
    public void load(CompoundTag compoundTag) {
        if (this.scoreboard == null) {
            this.delayLoad = compoundTag;
        } else {
            this.loadObjectives(compoundTag.getList("Objectives", 10));
            this.scoreboard.loadPlayerScores(compoundTag.getList("PlayerScores", 10));
            if (compoundTag.contains("DisplaySlots", 10)) {
                this.loadDisplaySlots(compoundTag.getCompound("DisplaySlots"));
            }

            if (compoundTag.contains("Teams", 9)) {
                this.loadTeams(compoundTag.getList("Teams", 10));
            }
        }
    }

    protected void loadTeams(ListTag tagList) {
        for (int i = 0; i < tagList.size(); i++) {
            CompoundTag compoundTag = tagList.getCompound(i);
            String string = compoundTag.getString("Name");
            if (string.length() > 16) {
                string = string.substring(0, 16);
            }

            PlayerTeam playerTeam = this.scoreboard.addPlayerTeam(string);
            Component component = Component.Serializer.fromJson(compoundTag.getString("DisplayName"));
            if (component != null) {
                playerTeam.setDisplayName(component);
            }

            if (compoundTag.contains("TeamColor", 8)) {
                playerTeam.setColor(ChatFormatting.getByName(compoundTag.getString("TeamColor")));
            }

            if (compoundTag.contains("AllowFriendlyFire", 99)) {
                playerTeam.setAllowFriendlyFire(compoundTag.getBoolean("AllowFriendlyFire"));
            }

            if (compoundTag.contains("SeeFriendlyInvisibles", 99)) {
                playerTeam.setSeeFriendlyInvisibles(compoundTag.getBoolean("SeeFriendlyInvisibles"));
            }

            if (compoundTag.contains("MemberNamePrefix", 8)) {
                Component component2 = Component.Serializer.fromJson(compoundTag.getString("MemberNamePrefix"));
                if (component2 != null) {
                    playerTeam.setPlayerPrefix(component2);
                }
            }

            if (compoundTag.contains("MemberNameSuffix", 8)) {
                Component component3 = Component.Serializer.fromJson(compoundTag.getString("MemberNameSuffix"));
                if (component3 != null) {
                    playerTeam.setPlayerSuffix(component3);
                }
            }

            if (compoundTag.contains("NameTagVisibility", 8)) {
                Team.Visibility visibility = Team.Visibility.byName(compoundTag.getString("NameTagVisibility"));
                if (visibility != null) {
                    playerTeam.setNameTagVisibility(visibility);
                }
            }

            if (compoundTag.contains("DeathMessageVisibility", 8)) {
                Team.Visibility visibility2 = Team.Visibility.byName(compoundTag.getString("DeathMessageVisibility"));
                if (visibility2 != null) {
                    playerTeam.setDeathMessageVisibility(visibility2);
                }
            }

            if (compoundTag.contains("CollisionRule", 8)) {
                Team.CollisionRule collisionRule = Team.CollisionRule.byName(compoundTag.getString("CollisionRule"));
                if (collisionRule != null) {
                    playerTeam.setCollisionRule(collisionRule);
                }
            }

            this.loadTeamPlayers(playerTeam, compoundTag.getList("Players", 8));
        }
    }

    protected void loadTeamPlayers(PlayerTeam playerTeam, ListTag tagList) {
        for (int i = 0; i < tagList.size(); i++) {
            this.scoreboard.addPlayerToTeam(tagList.getString(i), playerTeam);
        }
    }

    protected void loadDisplaySlots(CompoundTag compound) {
        for (int i = 0; i < 19; i++) {
            if (compound.contains("slot_" + i, 8)) {
                String string = compound.getString("slot_" + i);
                Objective objective = this.scoreboard.getObjective(string);
                this.scoreboard.setDisplayObjective(i, objective);
            }
        }
    }

    protected void loadObjectives(ListTag nbt) {
        for (int i = 0; i < nbt.size(); i++) {
            CompoundTag compoundTag = nbt.getCompound(i);
            ObjectiveCriteria.byName(compoundTag.getString("CriteriaName")).ifPresent(objectiveCriteria -> {
                String string = compoundTag.getString("Name");
                if (string.length() > 16) {
                    string = string.substring(0, 16);
                }

                Component component = Component.Serializer.fromJson(compoundTag.getString("DisplayName"));
                ObjectiveCriteria.RenderType renderType = ObjectiveCriteria.RenderType.byId(compoundTag.getString("RenderType"));
                this.scoreboard.addObjective(string, objectiveCriteria, component, renderType);
            });
        }
    }

    /**
     * Used to save the {@code SavedData} to a {@code CompoundTag}
     * 
     * @param compound the {@code CompoundTag} to save the {@code SavedData} to
     */
    @Override
    public CompoundTag save(CompoundTag compound) {
        if (this.scoreboard == null) {
            LOGGER.warn("Tried to save scoreboard without having a scoreboard...");
            return compound;
        } else {
            compound.put("Objectives", this.saveObjectives());
            compound.put("PlayerScores", this.scoreboard.savePlayerScores());
            compound.put("Teams", this.saveTeams());
            this.saveDisplaySlots(compound);
            return compound;
        }
    }

    protected ListTag saveTeams() {
        ListTag listTag = new ListTag();

        for (PlayerTeam playerTeam : this.scoreboard.getPlayerTeams()) {
            CompoundTag compoundTag = new CompoundTag();
            compoundTag.putString("Name", playerTeam.getName());
            compoundTag.putString("DisplayName", Component.Serializer.toJson(playerTeam.getDisplayName()));
            if (playerTeam.getColor().getId() >= 0) {
                compoundTag.putString("TeamColor", playerTeam.getColor().getName());
            }

            compoundTag.putBoolean("AllowFriendlyFire", playerTeam.isAllowFriendlyFire());
            compoundTag.putBoolean("SeeFriendlyInvisibles", playerTeam.canSeeFriendlyInvisibles());
            compoundTag.putString("MemberNamePrefix", Component.Serializer.toJson(playerTeam.getPlayerPrefix()));
            compoundTag.putString("MemberNameSuffix", Component.Serializer.toJson(playerTeam.getPlayerSuffix()));
            compoundTag.putString("NameTagVisibility", playerTeam.getNameTagVisibility().name);
            compoundTag.putString("DeathMessageVisibility", playerTeam.getDeathMessageVisibility().name);
            compoundTag.putString("CollisionRule", playerTeam.getCollisionRule().name);
            ListTag listTag2 = new ListTag();

            for (String string : playerTeam.getPlayers()) {
                listTag2.add(StringTag.valueOf(string));
            }

            compoundTag.put("Players", listTag2);
            listTag.add(compoundTag);
        }

        return listTag;
    }

    protected void saveDisplaySlots(CompoundTag compound) {
        CompoundTag compoundTag = new CompoundTag();
        boolean bl = false;

        for (int i = 0; i < 19; i++) {
            Objective objective = this.scoreboard.getDisplayObjective(i);
            if (objective != null) {
                compoundTag.putString("slot_" + i, objective.getName());
                bl = true;
            }
        }

        if (bl) {
            compound.put("DisplaySlots", compoundTag);
        }
    }

    protected ListTag saveObjectives() {
        ListTag listTag = new ListTag();

        for (Objective objective : this.scoreboard.getObjectives()) {
            if (objective.getCriteria() != null) {
                CompoundTag compoundTag = new CompoundTag();
                compoundTag.putString("Name", objective.getName());
                compoundTag.putString("CriteriaName", objective.getCriteria().getName());
                compoundTag.putString("DisplayName", Component.Serializer.toJson(objective.getDisplayName()));
                compoundTag.putString("RenderType", objective.getRenderType().getId());
                listTag.add(compoundTag);
            }
        }

        return listTag;
    }
}

