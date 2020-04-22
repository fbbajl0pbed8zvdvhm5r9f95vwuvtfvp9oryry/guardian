package net.minecraft.world.scores;

import java.util.Collection;
import java.util.Iterator;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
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

    protected void loadTeams(ListTag listTag) {
        for(int i = 0; i < listTag.size(); ++i) {
            CompoundTag compoundTag = listTag.getCompound(i);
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

            MutableComponent component3;
            if (compoundTag.contains("MemberNamePrefix", 8)) {
                component3 = Component.Serializer.fromJson(compoundTag.getString("MemberNamePrefix"));
                if (component3 != null) {
                    playerTeam.setPlayerPrefix(component3);
                }
            }

            if (compoundTag.contains("MemberNameSuffix", 8)) {
                component3 = Component.Serializer.fromJson(compoundTag.getString("MemberNameSuffix"));
                if (component3 != null) {
                    playerTeam.setPlayerSuffix(component3);
                }
            }

            Team.Visibility visibility2;
            if (compoundTag.contains("NameTagVisibility", 8)) {
                visibility2 = Team.Visibility.byName(compoundTag.getString("NameTagVisibility"));
                if (visibility2 != null) {
                    playerTeam.setNameTagVisibility(visibility2);
                }
            }

            if (compoundTag.contains("DeathMessageVisibility", 8)) {
                visibility2 = Team.Visibility.byName(compoundTag.getString("DeathMessageVisibility"));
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

    protected void loadTeamPlayers(PlayerTeam playerTeam, ListTag listTag) {
        for(int i = 0; i < listTag.size(); ++i) {
            this.scoreboard.addPlayerToTeam(listTag.getString(i), playerTeam);
        }

    }

    protected void loadDisplaySlots(CompoundTag compoundTag) {
        for(int i = 0; i < 19; ++i) {
            if (compoundTag.contains("slot_" + i, 8)) {
                String string = compoundTag.getString("slot_" + i);
                Objective objective = this.scoreboard.getObjective(string);
                this.scoreboard.setDisplayObjective(i, objective);
            }
        }

    }

    protected void loadObjectives(ListTag listTag) {
        for(int i = 0; i < listTag.size(); ++i) {
            CompoundTag compoundTag = listTag.getCompound(i);
            ObjectiveCriteria.byName(compoundTag.getString("CriteriaName")).ifPresent((objectiveCriteria) -> {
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

    public CompoundTag save(CompoundTag compoundTag) {
        if (this.scoreboard == null) {
            LOGGER.warn("Tried to save scoreboard without having a scoreboard...");
            return compoundTag;
        } else {
            compoundTag.put("Objectives", this.saveObjectives());
            compoundTag.put("PlayerScores", this.scoreboard.savePlayerScores());
            compoundTag.put("Teams", this.saveTeams());
            this.saveDisplaySlots(compoundTag);
            return compoundTag;
        }
    }

    protected ListTag saveTeams() {
        ListTag listTag = new ListTag();
        Collection<PlayerTeam> collection = this.scoreboard.getPlayerTeams();
        Iterator var3 = collection.iterator();

        while(var3.hasNext()) {
            PlayerTeam playerTeam = (PlayerTeam)var3.next();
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
            Iterator var7 = playerTeam.getPlayers().iterator();

            while(var7.hasNext()) {
                String string = (String)var7.next();
                listTag2.add(StringTag.valueOf(string));
            }

            compoundTag.put("Players", listTag2);
            listTag.add(compoundTag);
        }

        return listTag;
    }

    protected void saveDisplaySlots(CompoundTag compoundTag) {
        CompoundTag compoundTag2 = new CompoundTag();
        boolean bl = false;

        for(int i = 0; i < 19; ++i) {
            Objective objective = this.scoreboard.getDisplayObjective(i);
            if (objective != null) {
                compoundTag2.putString("slot_" + i, objective.getName());
                bl = true;
            }
        }

        if (bl) {
            compoundTag.put("DisplaySlots", compoundTag2);
        }

    }

    protected ListTag saveObjectives() {
        ListTag listTag = new ListTag();
        Collection<Objective> collection = this.scoreboard.getObjectives();
        Iterator var3 = collection.iterator();

        while(var3.hasNext()) {
            Objective objective = (Objective)var3.next();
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

