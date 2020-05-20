package net.minecraft.server;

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
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JsonOps;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.StringReader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.CriterionProgress;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.network.protocol.game.ClientboundSelectAdvancementsTabPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAdvancementsPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.GameRules;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PlayerAdvancements {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = (new GsonBuilder()).registerTypeAdapter(AdvancementProgress.class, new AdvancementProgress.Serializer()).registerTypeAdapter(ResourceLocation.class, new ResourceLocation.Serializer()).setPrettyPrinting().create();
    private static final TypeToken<Map<ResourceLocation, AdvancementProgress>> TYPE_TOKEN = new TypeToken<Map<ResourceLocation, AdvancementProgress>>() {
    };
    private final MinecraftServer server;
    private final File file;
    private final Map<Advancement, AdvancementProgress> advancements = Maps.newLinkedHashMap();
    private final Set<Advancement> visible = Sets.newLinkedHashSet();
    private final Set<Advancement> visibilityChanged = Sets.newLinkedHashSet();
    private final Set<Advancement> progressChanged = Sets.newLinkedHashSet();
    private ServerPlayer player;
    @Nullable
    private Advancement lastSelectedTab;
    private boolean isFirstPacket = true;

    public PlayerAdvancements(MinecraftServer minecraftServer, File file, ServerPlayer serverPlayer) {
        this.server = minecraftServer;
        this.file = file;
        this.player = serverPlayer;
        this.load();
    }

    public void setPlayer(ServerPlayer serverPlayer) {
        this.player = serverPlayer;
    }

    public void stopListening() {
        Iterator var1 = CriteriaTriggers.all().iterator();

        while(var1.hasNext()) {
            CriterionTrigger<?> criterionTrigger = (CriterionTrigger)var1.next();
            criterionTrigger.removePlayerListeners(this);
        }

    }

    public void reload() {
        this.stopListening();
        this.advancements.clear();
        this.visible.clear();
        this.visibilityChanged.clear();
        this.progressChanged.clear();
        this.isFirstPacket = true;
        this.lastSelectedTab = null;
        this.load();
    }

    private void registerListeners() {
        Iterator var1 = this.server.getAdvancements().getAllAdvancements().iterator();

        while(var1.hasNext()) {
            Advancement advancement = (Advancement)var1.next();
            this.registerListeners(advancement);
        }

    }

    private void ensureAllVisible() {
        List<Advancement> list = Lists.newArrayList();
        Iterator var2 = this.advancements.entrySet().iterator();

        while(var2.hasNext()) {
            Map.Entry<Advancement, AdvancementProgress> entry = (Map.Entry)var2.next();
            if (((AdvancementProgress)entry.getValue()).isDone()) {
                list.add(entry.getKey());
                this.progressChanged.add(entry.getKey());
            }
        }

        var2 = list.iterator();

        while(var2.hasNext()) {
            Advancement advancement = (Advancement)var2.next();
            this.ensureVisibility(advancement);
        }

    }

    private void checkForAutomaticTriggers() {
        Iterator var1 = this.server.getAdvancements().getAllAdvancements().iterator();

        while(var1.hasNext()) {
            Advancement advancement = (Advancement)var1.next();
            if (advancement.getCriteria().isEmpty()) {
                this.award(advancement, "");
                advancement.getRewards().grant(this.player);
            }
        }

    }

    private void load() {
        if (this.file.isFile()) {
            try {
                JsonReader jsonReader = new JsonReader(new StringReader(Files.toString(this.file, StandardCharsets.UTF_8)));
                Throwable var2 = null;

                try {
                    jsonReader.setLenient(false);
                    Dynamic<JsonElement> dynamic = new Dynamic(JsonOps.INSTANCE, Streams.parse(jsonReader));
                    if (!dynamic.get("DataVersion").asNumber().result().isPresent()) {
                        dynamic = dynamic.set("DataVersion", dynamic.createInt(1343));
                    }

                    dynamic = this.server.getFixerUpper().update(DataFixTypes.ADVANCEMENTS.getType(), dynamic, dynamic.get("DataVersion").asInt(0), SharedConstants.getCurrentVersion().getWorldVersion());
                    dynamic = dynamic.remove("DataVersion");
                    Map<ResourceLocation, AdvancementProgress> map = (Map)GSON.getAdapter(TYPE_TOKEN).fromJsonTree((JsonElement)dynamic.getValue());
                    if (map == null) {
                        throw new JsonParseException("Found null for advancements");
                    }

                    Stream<Map.Entry<ResourceLocation, AdvancementProgress>> stream = map.entrySet().stream().sorted(Comparator.comparing(Map.Entry::getValue));
                    Iterator var6 = ((List)stream.collect(Collectors.toList())).iterator();

                    while(var6.hasNext()) {
                        Map.Entry<ResourceLocation, AdvancementProgress> entry = (Map.Entry)var6.next();
                        Advancement advancement = this.server.getAdvancements().getAdvancement((ResourceLocation)entry.getKey());
                        if (advancement == null) {
                            LOGGER.warn((String)"Ignored advancement '{}' in progress file {} - it doesn't exist anymore?", (Object)entry.getKey(), (Object)this.file);
                        } else {
                            this.startProgress(advancement, (AdvancementProgress)entry.getValue());
                        }
                    }
                } catch (Throwable var18) {
                    var2 = var18;
                    throw var18;
                } finally {
                    if (jsonReader != null) {
                        if (var2 != null) {
                            try {
                                jsonReader.close();
                            } catch (Throwable var17) {
                                var2.addSuppressed(var17);
                            }
                        } else {
                            jsonReader.close();
                        }
                    }

                }
            } catch (JsonParseException var20) {
                LOGGER.error((String)"Couldn't parse player advancements in {}", (Object)this.file, (Object)var20);
            } catch (IOException var21) {
                LOGGER.error((String)"Couldn't access player advancements in {}", (Object)this.file, (Object)var21);
            }
        }

        this.checkForAutomaticTriggers();
        this.ensureAllVisible();
        this.registerListeners();
    }

    public void save() {
        Map<ResourceLocation, AdvancementProgress> map = Maps.newHashMap();
        Iterator var2 = this.advancements.entrySet().iterator();

        while(var2.hasNext()) {
            Map.Entry<Advancement, AdvancementProgress> entry = (Map.Entry)var2.next();
            AdvancementProgress advancementProgress = (AdvancementProgress)entry.getValue();
            if (advancementProgress.hasProgress()) {
                map.put(((Advancement)entry.getKey()).getId(), advancementProgress);
            }
        }

        if (this.file.getParentFile() != null) {
            this.file.getParentFile().mkdirs();
        }

        JsonElement jsonElement = GSON.toJsonTree(map);
        jsonElement.getAsJsonObject().addProperty("DataVersion", (Number)SharedConstants.getCurrentVersion().getWorldVersion());

        try {
            OutputStream outputStream = new FileOutputStream(this.file);
            Throwable var38 = null;

            try {
                Writer writer = new OutputStreamWriter(outputStream, Charsets.UTF_8.newEncoder());
                Throwable var6 = null;

                try {
                    GSON.toJson((JsonElement)jsonElement, (Appendable)writer);
                } catch (Throwable var31) {
                    var6 = var31;
                    throw var31;
                } finally {
                    if (writer != null) {
                        if (var6 != null) {
                            try {
                                writer.close();
                            } catch (Throwable var30) {
                                var6.addSuppressed(var30);
                            }
                        } else {
                            writer.close();
                        }
                    }

                }
            } catch (Throwable var33) {
                var38 = var33;
                throw var33;
            } finally {
                if (outputStream != null) {
                    if (var38 != null) {
                        try {
                            outputStream.close();
                        } catch (Throwable var29) {
                            var38.addSuppressed(var29);
                        }
                    } else {
                        outputStream.close();
                    }
                }

            }
        } catch (IOException var35) {
            LOGGER.error((String)"Couldn't save player advancements to {}", (Object)this.file, (Object)var35);
        }

    }

    public boolean award(Advancement advancement, String string) {
        boolean bl = false;
        AdvancementProgress advancementProgress = this.getOrStartProgress(advancement);
        boolean bl2 = advancementProgress.isDone();
        if (advancementProgress.grantProgress(string)) {
            this.unregisterListeners(advancement);
            this.progressChanged.add(advancement);
            bl = true;
            if (!bl2 && advancementProgress.isDone()) {
                advancement.getRewards().grant(this.player);
                if (advancement.getDisplay() != null && advancement.getDisplay().shouldAnnounceChat() && this.player.level.getGameRules().getBoolean(GameRules.RULE_ANNOUNCE_ADVANCEMENTS)) {
                    this.server.getPlayerList().broadcastMessage(new TranslatableComponent("chat.type.advancement." + advancement.getDisplay().getFrame().getName(), new Object[]{this.player.getDisplayName(), advancement.getChatComponent()}), ChatType.SYSTEM, Util.NIL_UUID);
                }
            }
        }

        if (advancementProgress.isDone()) {
            this.ensureVisibility(advancement);
        }

        return bl;
    }

    public boolean revoke(Advancement advancement, String string) {
        boolean bl = false;
        AdvancementProgress advancementProgress = this.getOrStartProgress(advancement);
        if (advancementProgress.revokeProgress(string)) {
            this.registerListeners(advancement);
            this.progressChanged.add(advancement);
            bl = true;
        }

        if (!advancementProgress.hasProgress()) {
            this.ensureVisibility(advancement);
        }

        return bl;
    }

    private void registerListeners(Advancement advancement) {
        AdvancementProgress advancementProgress = this.getOrStartProgress(advancement);
        if (!advancementProgress.isDone()) {
            Iterator var3 = advancement.getCriteria().entrySet().iterator();

            while(var3.hasNext()) {
                Map.Entry<String, Criterion> entry = (Map.Entry)var3.next();
                CriterionProgress criterionProgress = advancementProgress.getCriterion((String)entry.getKey());
                if (criterionProgress != null && !criterionProgress.isDone()) {
                    CriterionTriggerInstance criterionTriggerInstance = ((Criterion)entry.getValue()).getTrigger();
                    if (criterionTriggerInstance != null) {
                        CriterionTrigger<CriterionTriggerInstance> criterionTrigger = CriteriaTriggers.getCriterion(criterionTriggerInstance.getCriterion());
                        if (criterionTrigger != null) {
                            criterionTrigger.addPlayerListener(this, new CriterionTrigger.Listener(criterionTriggerInstance, advancement, (String)entry.getKey()));
                        }
                    }
                }
            }

        }
    }

    private void unregisterListeners(Advancement advancement) {
        AdvancementProgress advancementProgress = this.getOrStartProgress(advancement);
        Iterator var3 = advancement.getCriteria().entrySet().iterator();

        while(true) {
            Map.Entry entry;
            CriterionProgress criterionProgress;
            do {
                do {
                    if (!var3.hasNext()) {
                        return;
                    }

                    entry = (Map.Entry)var3.next();
                    criterionProgress = advancementProgress.getCriterion((String)entry.getKey());
                } while(criterionProgress == null);
            } while(!criterionProgress.isDone() && !advancementProgress.isDone());

            CriterionTriggerInstance criterionTriggerInstance = ((Criterion)entry.getValue()).getTrigger();
            if (criterionTriggerInstance != null) {
                CriterionTrigger<CriterionTriggerInstance> criterionTrigger = CriteriaTriggers.getCriterion(criterionTriggerInstance.getCriterion());
                if (criterionTrigger != null) {
                    criterionTrigger.removePlayerListener(this, new CriterionTrigger.Listener(criterionTriggerInstance, advancement, (String)entry.getKey()));
                }
            }
        }
    }

    public void flushDirty(ServerPlayer serverPlayer) {
        if (this.isFirstPacket || !this.visibilityChanged.isEmpty() || !this.progressChanged.isEmpty()) {
            Map<ResourceLocation, AdvancementProgress> map = Maps.newHashMap();
            Set<Advancement> set = Sets.newLinkedHashSet();
            Set<ResourceLocation> set2 = Sets.newLinkedHashSet();
            Iterator var5 = this.progressChanged.iterator();

            Advancement advancement2;
            while(var5.hasNext()) {
                advancement2 = (Advancement)var5.next();
                if (this.visible.contains(advancement2)) {
                    map.put(advancement2.getId(), this.advancements.get(advancement2));
                }
            }

            var5 = this.visibilityChanged.iterator();

            while(var5.hasNext()) {
                advancement2 = (Advancement)var5.next();
                if (this.visible.contains(advancement2)) {
                    set.add(advancement2);
                } else {
                    set2.add(advancement2.getId());
                }
            }

            if (this.isFirstPacket || !map.isEmpty() || !set.isEmpty() || !set2.isEmpty()) {
                serverPlayer.connection.send(new ClientboundUpdateAdvancementsPacket(this.isFirstPacket, set, set2, map));
                this.visibilityChanged.clear();
                this.progressChanged.clear();
            }
        }

        this.isFirstPacket = false;
    }

    public void setSelectedTab(@Nullable Advancement advancement) {
        Advancement advancement2 = this.lastSelectedTab;
        if (advancement != null && advancement.getParent() == null && advancement.getDisplay() != null) {
            this.lastSelectedTab = advancement;
        } else {
            this.lastSelectedTab = null;
        }

        if (advancement2 != this.lastSelectedTab) {
            this.player.connection.send(new ClientboundSelectAdvancementsTabPacket(this.lastSelectedTab == null ? null : this.lastSelectedTab.getId()));
        }

    }

    public AdvancementProgress getOrStartProgress(Advancement advancement) {
        AdvancementProgress advancementProgress = (AdvancementProgress)this.advancements.get(advancement);
        if (advancementProgress == null) {
            advancementProgress = new AdvancementProgress();
            this.startProgress(advancement, advancementProgress);
        }

        return advancementProgress;
    }

    private void startProgress(Advancement advancement, AdvancementProgress advancementProgress) {
        advancementProgress.update(advancement.getCriteria(), advancement.getRequirements());
        this.advancements.put(advancement, advancementProgress);
    }

    private void ensureVisibility(Advancement advancement) {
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
            this.ensureVisibility(advancement.getParent());
        }

        Iterator var4 = advancement.getChildren().iterator();

        while(var4.hasNext()) {
            Advancement advancement2 = (Advancement)var4.next();
            this.ensureVisibility(advancement2);
        }

    }

    private boolean shouldBeVisible(Advancement advancement) {
        for(int i = 0; advancement != null && i <= 2; ++i) {
            if (i == 0 && this.hasCompletedChildrenOrSelf(advancement)) {
                return true;
            }

            if (advancement.getDisplay() == null) {
                return false;
            }

            AdvancementProgress advancementProgress = this.getOrStartProgress(advancement);
            if (advancementProgress.isDone()) {
                return true;
            }

            if (advancement.getDisplay().isHidden()) {
                return false;
            }

            advancement = advancement.getParent();
        }

        return false;
    }

    private boolean hasCompletedChildrenOrSelf(Advancement advancement) {
        AdvancementProgress advancementProgress = this.getOrStartProgress(advancement);
        if (advancementProgress.isDone()) {
            return true;
        } else {
            Iterator var3 = advancement.getChildren().iterator();

            Advancement advancement2;
            do {
                if (!var3.hasNext()) {
                    return false;
                }

                advancement2 = (Advancement)var3.next();
            } while(!this.hasCompletedChildrenOrSelf(advancement2));

            return true;
        }
    }
}

