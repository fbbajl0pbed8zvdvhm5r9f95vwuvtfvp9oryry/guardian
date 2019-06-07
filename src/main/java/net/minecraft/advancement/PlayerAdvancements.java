package net.minecraft.advancement;

import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.common.io.Files;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.internal.Streams;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.JsonOps;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.StringReader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.advancement.criterion.Criterion;
import net.minecraft.advancement.criterion.CriterionProgress;
import net.minecraft.advancement.criterion.CriterionTrigger;
import net.minecraft.advancement.criterion.CriterionTriggerInstance;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.network.packet.s2c.play.SelectAdvancementsTabS2CPacket;
import net.minecraft.network.packet.s2c.play.UpdateAdvancementsS2CPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_49339849;
import net.minecraft.world.GameRules;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PlayerAdvancements {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new GsonBuilder()
        .registerTypeAdapter(AdvancementProgress.class, new AdvancementProgress.Serializer())
        .registerTypeAdapter(Identifier.class, new Identifier.Serializer())
        .setPrettyPrinting()
        .create();
    private static final TypeToken<Map<Identifier, AdvancementProgress>> TYPE_TOKEN = new TypeToken<Map<Identifier, AdvancementProgress>>() {};
    private final MinecraftServer server;
    private final File file;
    private final Map<Advancement, AdvancementProgress> advancements = Maps.newLinkedHashMap();
    private final Set<Advancement> visible = Sets.newLinkedHashSet();
    private final Set<Advancement> visibilityChanged = Sets.newLinkedHashSet();
    private final Set<Advancement> progressChanged = Sets.newLinkedHashSet();
    private ServerPlayerEntity player;
    @Nullable
    private Advancement lastSelectedTab;
    private boolean dirty = true;

    public PlayerAdvancements(MinecraftServer minecraftServer, File file, ServerPlayerEntity serverPlayerEntity) {
        this.server = minecraftServer;
        this.file = file;
        this.player = serverPlayerEntity;
        this.load();
    }

    public void setPlayer(ServerPlayerEntity serverPlayerEntity) {
        this.player = serverPlayerEntity;
    }

    public void stopListening() {
        for (CriterionTrigger<?> criterionTrigger : CriterionTriggers.getAll()) {
            criterionTrigger.clearListeners(this);
        }
    }

    public void reload() {
        this.stopListening();
        this.advancements.clear();
        this.visible.clear();
        this.visibilityChanged.clear();
        this.progressChanged.clear();
        this.dirty = true;
        this.lastSelectedTab = null;
        this.load();
    }

    private void startListening() {
        for (Advancement advancement : this.server.getAdvancements().getAll()) {
            this.startListening(advancement);
        }
    }

    private void ensureVisibility() {
        List<Advancement> list = Lists.newArrayList();

        for (Entry<Advancement, AdvancementProgress> entry : this.advancements.entrySet()) {
            if (entry.getValue().isComplete()) {
                list.add(entry.getKey());
                this.progressChanged.add(entry.getKey());
            }
        }

        for (Advancement advancement : list) {
            this.ensureVisible(advancement);
        }
    }

    private void grantFreeAdvancements() {
        for (Advancement advancement : this.server.getAdvancements().getAll()) {
            if (advancement.getCriteria().isEmpty()) {
                this.award(advancement, "");
                advancement.getRewards().grant(this.player);
            }
        }
    }

    private void load() {
        if (this.file.isFile()) {
            try (JsonReader jsonReader = new JsonReader(new StringReader(Files.toString(this.file, StandardCharsets.UTF_8)))) {
                jsonReader.setLenient(false);
                Dynamic<JsonElement> dynamic = new Dynamic<>(JsonOps.INSTANCE, Streams.parse(jsonReader));
                if (!dynamic.get("DataVersion").asNumber().isPresent()) {
                    dynamic = dynamic.set("DataVersion", dynamic.createInt(1343));
                }

                dynamic = this.server
                    .getDataFixerUpper()
                    .update(C_49339849.ADVANCEMENTS.m_80683953(), dynamic, dynamic.get("DataVersion").asInt(0), SharedConstants.m_66841122().getWorldVersion());
                dynamic = dynamic.remove("DataVersion");
                Map<Identifier, AdvancementProgress> map = GSON.getAdapter(TYPE_TOKEN).fromJsonTree(dynamic.getValue());
                if (map == null) {
                    throw new JsonParseException("Found null for advancements");
                }

                Stream<Entry<Identifier, AdvancementProgress>> stream = map.entrySet().stream().sorted(Comparator.comparing(Entry::getValue));

                for (Entry<Identifier, AdvancementProgress> entry : stream.collect(Collectors.toList())) {
                    Advancement advancement = this.server.getAdvancements().get(entry.getKey());
                    if (advancement == null) {
                        LOGGER.warn("Ignored advancement '{}' in progress file {} - it doesn't exist anymore?", entry.getKey(), this.file);
                    } else {
                        this.startProgress(advancement, entry.getValue());
                    }
                }
            } catch (JsonParseException jsonParseException) {
                LOGGER.error("Couldn't parse player advancements in {}", this.file, jsonParseException);
            } catch (IOException iOException) {
                LOGGER.error("Couldn't access player advancements in {}", this.file, iOException);
            }
        }

        this.grantFreeAdvancements();
        this.ensureVisibility();
        this.startListening();
    }

    public void save() {
        Map<Identifier, AdvancementProgress> map = Maps.newHashMap();

        for (Entry<Advancement, AdvancementProgress> entry : this.advancements.entrySet()) {
            AdvancementProgress advancementProgress = entry.getValue();
            if (advancementProgress.hasProgress()) {
                map.put(entry.getKey().getId(), advancementProgress);
            }
        }

        if (this.file.getParentFile() != null) {
            this.file.getParentFile().mkdirs();
        }

        JsonElement jsonElement = GSON.toJsonTree(map);
        jsonElement.getAsJsonObject().addProperty("DataVersion", SharedConstants.m_66841122().getWorldVersion());

        try (
            OutputStream outputStream = new FileOutputStream(this.file);
            Writer writer = new OutputStreamWriter(outputStream, Charsets.UTF_8.newEncoder());
        ) {
            GSON.toJson(jsonElement, writer);
        } catch (IOException iOException) {
            LOGGER.error("Couldn't save player advancements to {}", this.file, iOException);
        }
    }

    public boolean award(Advancement advancement, String string) {
        boolean bl = false;
        AdvancementProgress advancementProgress = this.getProgress(advancement);
        boolean bl2 = advancementProgress.isComplete();
        if (advancementProgress.add(string)) {
            this.stopListening(advancement);
            this.progressChanged.add(advancement);
            bl = true;
            if (!bl2 && advancementProgress.isComplete()) {
                advancement.getRewards().grant(this.player);
                if (advancement.getInfo() != null
                    && advancement.getInfo().showInChat()
                    && this.player.world.getGameRules().getBoolean(GameRules.ANNOUNCE_ADVANCEMENTS)) {
                    this.server
                        .getPlayerManager()
                        .sendSystemMessage(
                            new TranslatableText(
                                "chat.type.advancement." + advancement.getInfo().getFrameType().getKey(),
                                this.player.getDisplayName(),
                                advancement.getDisplayName()
                            )
                        );
                }
            }
        }

        if (advancementProgress.isComplete()) {
            this.ensureVisible(advancement);
        }

        return bl;
    }

    public boolean revoke(Advancement advancement, String string) {
        boolean bl = false;
        AdvancementProgress advancementProgress = this.getProgress(advancement);
        if (advancementProgress.remove(string)) {
            this.startListening(advancement);
            this.progressChanged.add(advancement);
            bl = true;
        }

        if (!advancementProgress.hasProgress()) {
            this.ensureVisible(advancement);
        }

        return bl;
    }

    private void startListening(Advancement advancement) {
        AdvancementProgress advancementProgress = this.getProgress(advancement);
        if (!advancementProgress.isComplete()) {
            for (Entry<String, Criterion> entry : advancement.getCriteria().entrySet()) {
                CriterionProgress criterionProgress = advancementProgress.getCriterion(entry.getKey());
                if (criterionProgress != null && !criterionProgress.isComplete()) {
                    CriterionTriggerInstance criterionTriggerInstance = entry.getValue().getTrigger();
                    if (criterionTriggerInstance != null) {
                        CriterionTrigger<CriterionTriggerInstance> criterionTrigger = CriterionTriggers.get(criterionTriggerInstance.getId());
                        if (criterionTrigger != null) {
                            criterionTrigger.addListener(this, new CriterionTrigger.Listener<>(criterionTriggerInstance, advancement, entry.getKey()));
                        }
                    }
                }
            }
        }
    }

    private void stopListening(Advancement advancement) {
        AdvancementProgress advancementProgress = this.getProgress(advancement);

        for (Entry<String, Criterion> entry : advancement.getCriteria().entrySet()) {
            CriterionProgress criterionProgress = advancementProgress.getCriterion(entry.getKey());
            if (criterionProgress != null && (criterionProgress.isComplete() || advancementProgress.isComplete())) {
                CriterionTriggerInstance criterionTriggerInstance = entry.getValue().getTrigger();
                if (criterionTriggerInstance != null) {
                    CriterionTrigger<CriterionTriggerInstance> criterionTrigger = CriterionTriggers.get(criterionTriggerInstance.getId());
                    if (criterionTrigger != null) {
                        criterionTrigger.removeListener(this, new CriterionTrigger.Listener<>(criterionTriggerInstance, advancement, entry.getKey()));
                    }
                }
            }
        }
    }

    public void tick(ServerPlayerEntity serverPlayerEntity) {
        if (this.dirty || !this.visibilityChanged.isEmpty() || !this.progressChanged.isEmpty()) {
            Map<Identifier, AdvancementProgress> map = Maps.newHashMap();
            Set<Advancement> set = Sets.newLinkedHashSet();
            Set<Identifier> set2 = Sets.newLinkedHashSet();

            for (Advancement advancement : this.progressChanged) {
                if (this.visible.contains(advancement)) {
                    map.put(advancement.getId(), this.advancements.get(advancement));
                }
            }

            for (Advancement advancement2 : this.visibilityChanged) {
                if (this.visible.contains(advancement2)) {
                    set.add(advancement2);
                } else {
                    set2.add(advancement2.getId());
                }
            }

            if (this.dirty || !map.isEmpty() || !set.isEmpty() || !set2.isEmpty()) {
                serverPlayerEntity.networkHandler.sendPacket(new UpdateAdvancementsS2CPacket(this.dirty, set, set2, map));
                this.visibilityChanged.clear();
                this.progressChanged.clear();
            }
        }

        this.dirty = false;
    }

    public void setSelectedTab(@Nullable Advancement advancement) {
        Advancement advancement2 = this.lastSelectedTab;
        if (advancement != null && advancement.getParent() == null && advancement.getInfo() != null) {
            this.lastSelectedTab = advancement;
        } else {
            this.lastSelectedTab = null;
        }

        if (advancement2 != this.lastSelectedTab) {
            this.player.networkHandler.sendPacket(new SelectAdvancementsTabS2CPacket(this.lastSelectedTab == null ? null : this.lastSelectedTab.getId()));
        }
    }

    public AdvancementProgress getProgress(Advancement advancement) {
        AdvancementProgress advancementProgress = this.advancements.get(advancement);
        if (advancementProgress == null) {
            advancementProgress = new AdvancementProgress();
            this.startProgress(advancement, advancementProgress);
        }

        return advancementProgress;
    }

    private void startProgress(Advancement advancement, AdvancementProgress advancementProgress) {
        advancementProgress.set(advancement.getCriteria(), advancement.getRequirements());
        this.advancements.put(advancement, advancementProgress);
    }

    private void ensureVisible(Advancement advancement) {
        boolean bl = this.shouldBeVisible(advancement);
        boolean bl2 = this.visible.contains(advancement);
        if (bl && !bl2) {
            this.visible.add(advancement);
            this.visibilityChanged.add(advancement);
            if (this.advancements.containsKey(advancement)) {
                this.progressChanged.add(advancement);
            }
        } else if (!bl && bl2) {
            this.visible.remove(advancement);
            this.visibilityChanged.add(advancement);
        }

        if (bl != bl2 && advancement.getParent() != null) {
            this.ensureVisible(advancement.getParent());
        }

        for (Advancement advancement2 : advancement.getChildren()) {
            this.ensureVisible(advancement2);
        }
    }

    private boolean shouldBeVisible(Advancement advancement) {
        for (int i = 0; advancement != null && i <= 2; i++) {
            if (i == 0 && this.isCompleteOrHasCompleteChildren(advancement)) {
                return true;
            }

            if (advancement.getInfo() == null) {
                return false;
            }

            AdvancementProgress advancementProgress = this.getProgress(advancement);
            if (advancementProgress.isComplete()) {
                return true;
            }

            if (advancement.getInfo().isHidden()) {
                return false;
            }

            advancement = advancement.getParent();
        }

        return false;
    }

    private boolean isCompleteOrHasCompleteChildren(Advancement advancement) {
        AdvancementProgress advancementProgress = this.getProgress(advancement);
        if (advancementProgress.isComplete()) {
            return true;
        }

        for (Advancement advancement2 : advancement.getChildren()) {
            if (this.isCompleteOrHasCompleteChildren(advancement2)) {
                return true;
            }
        }

        return false;
    }
}

