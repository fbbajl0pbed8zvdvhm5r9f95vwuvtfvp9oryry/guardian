package net.minecraft.scoreboard;

import com.mojang.logging.LogUtils;
import java.util.Collection;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtString;
import net.minecraft.registry.RegistryOps;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.scoreboard.number.NumberFormat;
import net.minecraft.scoreboard.number.NumberFormatTypes;
import net.minecraft.text.Text;
import net.minecraft.text.TextCodecs;
import net.minecraft.util.Formatting;
import net.minecraft.world.PersistentState;
import org.slf4j.Logger;

public class ScoreboardState extends PersistentState {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final String SCOREBOARD_KEY = "scoreboard";
    private final Scoreboard scoreboard;

    public ScoreboardState(Scoreboard scoreboard) {
        this.scoreboard = scoreboard;
    }

    public ScoreboardState readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        this.readObjectivesNbt(nbt.getList("Objectives", NbtElement.COMPOUND_TYPE), registries);
        this.scoreboard.readNbt(nbt.getList("PlayerScores", NbtElement.COMPOUND_TYPE), registries);
        if (nbt.contains("DisplaySlots", NbtElement.COMPOUND_TYPE)) {
            this.readDisplaySlotsNbt(nbt.getCompound("DisplaySlots"));
        }

        if (nbt.contains("Teams", NbtElement.LIST_TYPE)) {
            this.readTeamsNbt(nbt.getList("Teams", NbtElement.COMPOUND_TYPE), registries);
        }

        return this;
    }

    private void readTeamsNbt(NbtList nbt, RegistryWrapper.WrapperLookup registries) {
        RegistryOps<NbtElement> registryOps = registries.getOps(NbtOps.INSTANCE);

        for (int i = 0; i < nbt.size(); i++) {
            NbtCompound nbtCompound = nbt.getCompound(i);
            String string = nbtCompound.getString("Name");
            Team team = this.scoreboard.addTeam(string);
            if (nbtCompound.contains("DisplayName")) {
                TextCodecs.CODEC.parse(registryOps, nbtCompound.get("DisplayName")).ifSuccess(team::setDisplayName);
            }

            if (nbtCompound.contains("TeamColor", NbtElement.STRING_TYPE)) {
                team.setColor(Formatting.byName(nbtCompound.getString("TeamColor")));
            }

            if (nbtCompound.contains("AllowFriendlyFire", NbtElement.NUMBER_TYPE)) {
                team.setFriendlyFireAllowed(nbtCompound.getBoolean("AllowFriendlyFire"));
            }

            if (nbtCompound.contains("SeeFriendlyInvisibles", NbtElement.NUMBER_TYPE)) {
                team.setShowFriendlyInvisibles(nbtCompound.getBoolean("SeeFriendlyInvisibles"));
            }

            if (nbtCompound.contains("MemberNamePrefix")) {
                TextCodecs.CODEC.parse(registryOps, nbtCompound.get("MemberNamePrefix")).ifSuccess(team::setPrefix);
            }

            if (nbtCompound.contains("MemberNameSuffix")) {
                TextCodecs.CODEC.parse(registryOps, nbtCompound.get("MemberNameSuffix")).ifSuccess(team::setSuffix);
            }

            if (nbtCompound.contains("NameTagVisibility", NbtElement.STRING_TYPE)) {
                AbstractTeam.VisibilityRule visibilityRule = AbstractTeam.VisibilityRule.getRule(nbtCompound.getString("NameTagVisibility"));
                if (visibilityRule != null) {
                    team.setNameTagVisibilityRule(visibilityRule);
                }
            }

            if (nbtCompound.contains("DeathMessageVisibility", NbtElement.STRING_TYPE)) {
                AbstractTeam.VisibilityRule visibilityRule2 = AbstractTeam.VisibilityRule.getRule(nbtCompound.getString("DeathMessageVisibility"));
                if (visibilityRule2 != null) {
                    team.setDeathMessageVisibilityRule(visibilityRule2);
                }
            }

            if (nbtCompound.contains("CollisionRule", NbtElement.STRING_TYPE)) {
                AbstractTeam.CollisionRule collisionRule = AbstractTeam.CollisionRule.getRule(nbtCompound.getString("CollisionRule"));
                if (collisionRule != null) {
                    team.setCollisionRule(collisionRule);
                }
            }

            this.readTeamPlayersNbt(team, nbtCompound.getList("Players", NbtElement.STRING_TYPE));
        }
    }

    private void readTeamPlayersNbt(Team team, NbtList nbt) {
        for (int i = 0; i < nbt.size(); i++) {
            this.scoreboard.addScoreHolderToTeam(nbt.getString(i), team);
        }
    }

    private void readDisplaySlotsNbt(NbtCompound nbt) {
        for (String string : nbt.getKeys()) {
            ScoreboardDisplaySlot scoreboardDisplaySlot = ScoreboardDisplaySlot.CODEC.byId(string);
            if (scoreboardDisplaySlot != null) {
                String string2 = nbt.getString(string);
                ScoreboardObjective scoreboardObjective = this.scoreboard.getNullableObjective(string2);
                this.scoreboard.setObjectiveSlot(scoreboardDisplaySlot, scoreboardObjective);
            }
        }
    }

    private void readObjectivesNbt(NbtList nbt, RegistryWrapper.WrapperLookup registries) {
        RegistryOps<NbtElement> registryOps = registries.getOps(NbtOps.INSTANCE);

        for (int i = 0; i < nbt.size(); i++) {
            NbtCompound nbtCompound = nbt.getCompound(i);
            String string = nbtCompound.getString("CriteriaName");
            ScoreboardCriterion scoreboardCriterion = ScoreboardCriterion.getOrCreateStatCriterion(string).orElseGet(() -> {
                LOGGER.warn("Unknown scoreboard criteria {}, replacing with {}", string, ScoreboardCriterion.DUMMY.getName());
                return ScoreboardCriterion.DUMMY;
            });
            String string2 = nbtCompound.getString("Name");
            Text text = TextCodecs.CODEC
                .parse(registryOps, nbtCompound.get("DisplayName"))
                .ifError(error -> LOGGER.warn("Malformed display name for scoreboard criteria '{}', ignoring: {}", string, error))
                .result()
                .orElse(null);
            if (text != null) {
                ScoreboardCriterion.RenderType renderType = ScoreboardCriterion.RenderType.getType(nbtCompound.getString("RenderType"));
                boolean bl = nbtCompound.getBoolean("display_auto_update");
                NumberFormat numberFormat = NumberFormatTypes.CODEC.parse(registryOps, nbtCompound.get("format")).result().orElse(null);
                this.scoreboard.addObjective(string2, scoreboardCriterion, text, renderType, bl, numberFormat);
            }
        }
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        nbt.put("Objectives", this.objectivesToNbt(registries));
        nbt.put("PlayerScores", this.scoreboard.toNbt(registries));
        nbt.put("Teams", this.teamsToNbt(registries));
        this.writeDisplaySlotsNbt(nbt);
        return nbt;
    }

    private NbtList teamsToNbt(RegistryWrapper.WrapperLookup registries) {
        NbtList nbtList = new NbtList();
        Collection<Team> collection = this.scoreboard.getTeams();
        RegistryOps<NbtElement> registryOps = registries.getOps(NbtOps.INSTANCE);

        for (Team team : collection) {
            NbtCompound nbtCompound = new NbtCompound();
            nbtCompound.putString("Name", team.getName());
            nbtCompound.put("DisplayName", TextCodecs.CODEC.encodeStart(registryOps, team.getDisplayName()).getOrThrow());
            if (team.getColor().getColorIndex() >= 0) {
                nbtCompound.putString("TeamColor", team.getColor().getName());
            }

            nbtCompound.putBoolean("AllowFriendlyFire", team.isFriendlyFireAllowed());
            nbtCompound.putBoolean("SeeFriendlyInvisibles", team.shouldShowFriendlyInvisibles());
            nbtCompound.put("MemberNamePrefix", TextCodecs.CODEC.encodeStart(registryOps, team.getPrefix()).getOrThrow());
            nbtCompound.put("MemberNameSuffix", TextCodecs.CODEC.encodeStart(registryOps, team.getSuffix()).getOrThrow());
            nbtCompound.putString("NameTagVisibility", team.getNameTagVisibilityRule().name);
            nbtCompound.putString("DeathMessageVisibility", team.getDeathMessageVisibilityRule().name);
            nbtCompound.putString("CollisionRule", team.getCollisionRule().name);
            NbtList nbtList2 = new NbtList();

            for (String string : team.getPlayerList()) {
                nbtList2.add(NbtString.of(string));
            }

            nbtCompound.put("Players", nbtList2);
            nbtList.add(nbtCompound);
        }

        return nbtList;
    }

    private void writeDisplaySlotsNbt(NbtCompound nbt) {
        NbtCompound nbtCompound = new NbtCompound();

        for (ScoreboardDisplaySlot scoreboardDisplaySlot : ScoreboardDisplaySlot.values()) {
            ScoreboardObjective scoreboardObjective = this.scoreboard.getObjectiveForSlot(scoreboardDisplaySlot);
            if (scoreboardObjective != null) {
                nbtCompound.putString(scoreboardDisplaySlot.asString(), scoreboardObjective.getName());
            }
        }

        if (!nbtCompound.isEmpty()) {
            nbt.put("DisplaySlots", nbtCompound);
        }
    }

    private NbtList objectivesToNbt(RegistryWrapper.WrapperLookup registries) {
        NbtList nbtList = new NbtList();
        Collection<ScoreboardObjective> collection = this.scoreboard.getObjectives();
        RegistryOps<NbtElement> registryOps = registries.getOps(NbtOps.INSTANCE);

        for (ScoreboardObjective scoreboardObjective : collection) {
            NbtCompound nbtCompound = new NbtCompound();
            nbtCompound.putString("Name", scoreboardObjective.getName());
            nbtCompound.putString("CriteriaName", scoreboardObjective.getCriterion().getName());
            nbtCompound.put("DisplayName", TextCodecs.CODEC.encodeStart(registryOps, scoreboardObjective.getDisplayName()).getOrThrow());
            nbtCompound.putString("RenderType", scoreboardObjective.getRenderType().getName());
            nbtCompound.putBoolean("display_auto_update", scoreboardObjective.shouldDisplayAutoUpdate());
            NumberFormat numberFormat = scoreboardObjective.getNumberFormat();
            if (numberFormat != null) {
                NumberFormatTypes.CODEC.encodeStart(registryOps, numberFormat).ifSuccess(format -> nbtCompound.put("format", format));
            }

            nbtList.add(nbtCompound);
        }

        return nbtList;
    }
}

