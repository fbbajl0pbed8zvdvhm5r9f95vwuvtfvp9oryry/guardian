package net.minecraft.world.scores;

import com.mojang.logging.LogUtils;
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
import org.slf4j.Logger;

public class ScoreboardSaveData extends SavedData {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final String FILE_ID = "scoreboard";
    private final Scoreboard scoreboard;

    public ScoreboardSaveData(Scoreboard scoreboard) {
        this.scoreboard = scoreboard;
    }

    public ScoreboardSaveData load(CompoundTag compoundTag) {
        this.loadObjectives(compoundTag.getList("Objectives", 10));
        this.scoreboard.loadPlayerScores(compoundTag.getList("PlayerScores", 10));
        if (compoundTag.contains("DisplaySlots", 10)) {
            this.loadDisplaySlots(compoundTag.getCompound("DisplaySlots"));
        }

        if (compoundTag.contains("Teams", 9)) {
            this.loadTeams(compoundTag.getList("Teams", 10));
        }

        return this;
    }

    private void loadTeams(ListTag listTag) {
        for(int i = 0; i < listTag.size(); ++i) {
            CompoundTag compoundTag = listTag.getCompound(i);
            String string = compoundTag.getString("Name");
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

    private void loadTeamPlayers(PlayerTeam playerTeam, ListTag listTag) {
        for(int i = 0; i < listTag.size(); ++i) {
            this.scoreboard.addPlayerToTeam(listTag.getString(i), playerTeam);
        }

    }

    private void loadDisplaySlots(CompoundTag compoundTag) {
        Iterator var2 = compoundTag.getAllKeys().iterator();

        while(var2.hasNext()) {
            String string = (String)var2.next();
            DisplaySlot displaySlot = (DisplaySlot)DisplaySlot.CODEC.byName(string);
            if (displaySlot != null) {
                String string2 = compoundTag.getString(string);
                Objective objective = this.scoreboard.getObjective(string2);
                this.scoreboard.setDisplayObjective(displaySlot, objective);
            }
        }

    }

    private void loadObjectives(ListTag listTag) {
        for(int i = 0; i < listTag.size(); ++i) {
            CompoundTag compoundTag = listTag.getCompound(i);
            String string = compoundTag.getString("CriteriaName");
            ObjectiveCriteria objectiveCriteria = (ObjectiveCriteria)ObjectiveCriteria.byName(string).orElseGet(() -> {
                LOGGER.warn((String)"Unknown scoreboard criteria {}, replacing with {}", (Object)string, (Object)ObjectiveCriteria.DUMMY.getName());
                return ObjectiveCriteria.DUMMY;
            });
            String string2 = compoundTag.getString("Name");
            Component component = Component.Serializer.fromJson(compoundTag.getString("DisplayName"));
            ObjectiveCriteria.RenderType renderType = ObjectiveCriteria.RenderType.byId(compoundTag.getString("RenderType"));
            this.scoreboard.addObjective(string2, objectiveCriteria, component, renderType);
        }

    }

    public CompoundTag save(CompoundTag compoundTag) {
        compoundTag.put("Objectives", this.saveObjectives());
        compoundTag.put("PlayerScores", this.scoreboard.savePlayerScores());
        compoundTag.put("Teams", this.saveTeams());
        this.saveDisplaySlots(compoundTag);
        return compoundTag;
    }

    private ListTag saveTeams() {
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

    private void saveDisplaySlots(CompoundTag compoundTag) {
        CompoundTag compoundTag2 = new CompoundTag();
        DisplaySlot[] var3 = DisplaySlot.values();
        int var4 = var3.length;

        for(int var5 = 0; var5 < var4; ++var5) {
            DisplaySlot displaySlot = var3[var5];
            Objective objective = this.scoreboard.getDisplayObjective(displaySlot);
            if (objective != null) {
                compoundTag2.putString(displaySlot.getSerializedName(), objective.getName());
            }
        }

        if (!compoundTag2.isEmpty()) {
            compoundTag.put("DisplaySlots", compoundTag2);
        }

    }

    private ListTag saveObjectives() {
        ListTag listTag = new ListTag();
        Collection<Objective> collection = this.scoreboard.getObjectives();
        Iterator var3 = collection.iterator();

        while(var3.hasNext()) {
            Objective objective = (Objective)var3.next();
            CompoundTag compoundTag = new CompoundTag();
            compoundTag.putString("Name", objective.getName());
            compoundTag.putString("CriteriaName", objective.getCriteria().getName());
            compoundTag.putString("DisplayName", Component.Serializer.toJson(objective.getDisplayName()));
            compoundTag.putString("RenderType", objective.getRenderType().getId());
            listTag.add(compoundTag);
        }

        return listTag;
    }
}

