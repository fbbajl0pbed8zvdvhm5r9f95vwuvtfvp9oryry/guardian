package net.minecraft.server;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonIOException;
import com.google.gson.JsonParseException;
import com.google.gson.internal.Streams;
import com.google.gson.stream.JsonReader;
import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.FileUtil;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundUpdatePlayerUnlocksPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.server.players.PlayerUnlock;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.datafix.DataFixTypes;
import org.slf4j.Logger;

public class ServerPlayerUnlocks {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final PlayerList playerList;
    private final Path playerSavePath;
    private final Map<Holder<PlayerUnlock>, Boolean> obtained = new LinkedHashMap<>();
    private final Map<Holder<PlayerUnlock>, PlayerUnlock.UnlockVisibility> visibility = new LinkedHashMap<>();
    private final Map<Holder<PlayerUnlock>, Boolean> isActiveExclusive = new LinkedHashMap<>();
    private final Set<Holder<PlayerUnlock>> obtainedChanged = new HashSet<>();
    private final Set<Holder<PlayerUnlock>> updatedNodes = new HashSet<>();
    private final Set<Holder<PlayerUnlock>> activeExclusiveChanged = new HashSet<>();
    private ServerPlayer player;
    private boolean isFirstPacket = true;
    private final Codec<ServerPlayerUnlocks.Data> codec;

    public ServerPlayerUnlocks(DataFixer dataFixer, PlayerList playerList, Path path, ServerPlayer serverPlayer) {
        this.playerList = playerList;
        this.playerSavePath = path;
        this.player = serverPlayer;
        int i = 1343;
        this.codec = DataFixTypes.ADVANCEMENTS.wrapCodec(ServerPlayerUnlocks.Data.CODEC, dataFixer, 1343);
        this.load();
    }

    public void setPlayer(ServerPlayer serverPlayer) {
        this.player = serverPlayer;
    }

    public void reload() {
        this.obtained.clear();
        this.visibility.clear();
        this.isActiveExclusive.clear();
        this.activeExclusiveChanged.clear();
        this.updatedNodes.clear();
        this.isFirstPacket = true;
        this.load();
    }

    private void load() {
        if (Files.isRegularFile(this.playerSavePath)) {
            try (JsonReader jsonReader = new JsonReader(Files.newBufferedReader(this.playerSavePath, StandardCharsets.UTF_8))) {
                jsonReader.setLenient(false);
                JsonElement jsonElement = Streams.parse(jsonReader);
                ServerPlayerUnlocks.Data data = this.codec.parse(JsonOps.INSTANCE, jsonElement).getOrThrow(JsonParseException::new);
                this.obtained.putAll(data.obtained);
                this.visibility.putAll(data.visibility);
                this.isActiveExclusive.putAll(data.isActiveExclusive);
            } catch (IOException | JsonIOException exception) {
                LOGGER.error("Couldn't access player advancements in {}", this.playerSavePath, exception);
            } catch (JsonParseException jsonParseException) {
                LOGGER.error("Couldn't parse player advancements in {}", this.playerSavePath, jsonParseException);
            }
        }

        for (Holder<PlayerUnlock> holder : BuiltInRegistries.PLAYER_UNLOCK.listElements().toList()) {
            this.isActiveExclusive.computeIfAbsent(holder, holderx -> false);
            if (this.obtained.computeIfAbsent(holder, holderx -> false) && (holder.value().exclusiveKey().isEmpty() || this.isActiveExclusive(holder))) {
                this.activate(holder);
            }

            this.visibility.computeIfAbsent(holder, holderx -> ((PlayerUnlock)holderx.value()).defaultVisibility());
            this.updatedNodes.add(holder);
        }
    }

    public void save() {
        JsonElement jsonElement = this.codec
            .encodeStart(JsonOps.INSTANCE, new ServerPlayerUnlocks.Data(this.obtained, this.visibility, this.isActiveExclusive))
            .getOrThrow();

        try {
            FileUtil.createDirectoriesSafe(this.playerSavePath.getParent());

            try (Writer writer = Files.newBufferedWriter(this.playerSavePath, StandardCharsets.UTF_8)) {
                GSON.toJson(jsonElement, GSON.newJsonWriter(writer));
            }
        } catch (IOException | JsonIOException exception) {
            LOGGER.error("Couldn't save player advancements to {}", this.playerSavePath, exception);
        }
    }

    public Set<Holder<PlayerUnlock>> getActiveUnlocks() {
        Set<Holder<PlayerUnlock>> set = new HashSet<>();
        this.obtained.forEach((holder, boolean_) -> {
            if (boolean_) {
                set.add((Holder<PlayerUnlock>)holder);
            }
        });
        this.obtained.forEach((holder, boolean_) -> {
            if (boolean_) {
                if (!holder.value().disables().isEmpty()) {
                    holder.value().disables().forEach(set::remove);
                }

                if (!holder.value().exclusiveKey().isEmpty() && !this.isActiveExclusive.getOrDefault(holder, false)) {
                    set.remove(holder);
                }
            }
        });
        return set;
    }

    public boolean isUnlocked(Holder<PlayerUnlock> holder) {
        return this.obtained.getOrDefault(holder, false);
    }

    public boolean isActive(Holder<PlayerUnlock> holder) {
        return this.getActiveUnlocks().contains(holder);
    }

    public boolean isActiveExclusive(Holder<PlayerUnlock> holder) {
        return this.isActiveExclusive.getOrDefault(holder, false);
    }

    public boolean unlock(Holder<PlayerUnlock> holder) {
        if (this.obtained.getOrDefault(holder, false)) {
            return false;
        }

        this.obtained.put(holder, true);
        this.obtainedChanged.add(holder);
        DisplayInfo displayInfo = holder.value().display();
        if (displayInfo.shouldAnnounceChat()) {
            this.playerList.broadcastSystemMessage(displayInfo.getType().createPlayerUnlockAnnouncement(holder, this.player), false);
        }

        this.markForVisibilityUpdate(holder, PlayerUnlock.UnlockVisibility.VISIBLE);
        this.activate(holder);
        if (this.player.serverLevel().isMine()) {
            this.onMineEnter(holder);
        }

        return true;
    }

    public void reactivateUnlock(Holder<PlayerUnlock> holder) {
        if (!holder.value().exclusiveKey().isEmpty()) {
            if (this.isActiveExclusive(holder)) {
                this.deactivateExclusiveUnlock(holder);
            } else {
                this.activateExclusiveUnlock(holder);
            }
        }
    }

    public void reactivateAllUnlocks() {
        for (Holder<PlayerUnlock> holder : this.getActiveUnlocks()) {
            this.activate(holder);
        }
    }

    private void activate(Holder<PlayerUnlock> holder) {
        holder.value().activation().accept(this.player);
        if (!holder.value().exclusiveKey().isEmpty()) {
            this.activateExclusiveUnlock(holder);
        }
    }

    private void activateExclusiveUnlock(Holder<PlayerUnlock> holder) {
        if (!holder.value().exclusiveKey().isEmpty()) {
            for (Holder<PlayerUnlock> holder2 : this.getActiveUnlocks()) {
                if (holder2.value().exclusiveKey().equals(holder.value().exclusiveKey())) {
                    this.isActiveExclusive.put(holder2, false);
                    this.activeExclusiveChanged.add(holder2);
                }
            }

            this.isActiveExclusive.put(holder, true);
            this.activeExclusiveChanged.add(holder);
        }
    }

    private void deactivateExclusiveUnlock(Holder<PlayerUnlock> holder) {
        if (this.isActiveExclusive(holder)) {
            this.isActiveExclusive.put(holder, false);
            this.activeExclusiveChanged.add(holder);
        }
    }

    public void onMineEnter() {
        for (Holder<PlayerUnlock> holder : this.getActiveUnlocks()) {
            if (this.obtained.getOrDefault(holder, false)) {
                this.onMineEnter(holder);
            }
        }
    }

    private void onMineEnter(Holder<PlayerUnlock> holder) {
        holder.value().onMineEnter().accept(this.player);
    }

    public void makeVisible(Holder<PlayerUnlock> holder) {
        if (this.visibility.getOrDefault(holder, PlayerUnlock.UnlockVisibility.INVISIBLE) != PlayerUnlock.UnlockVisibility.VISIBLE) {
            this.markForVisibilityUpdate(holder, PlayerUnlock.UnlockVisibility.VISIBLE);
        }
    }

    public boolean revoke(Holder<PlayerUnlock> holder) {
        if (!this.obtained.getOrDefault(holder, false)) {
            return false;
        }

        this.obtained.put(holder, false);
        this.obtainedChanged.add(holder);
        this.markForVisibilityUpdate(holder, PlayerUnlock.UnlockVisibility.VISIBLE);
        return true;
    }

    private void markForVisibilityUpdate(Holder<PlayerUnlock> holder, PlayerUnlock.UnlockVisibility unlockVisibility) {
        if (!this.visibility.containsKey(holder) || this.visibility.get(holder) != unlockVisibility) {
            this.visibility.put(holder, unlockVisibility);
            this.updatedNodes.add(holder);
        }
    }

    public void flushDirty(ServerPlayer serverPlayer) {
        if (this.isFirstPacket) {
            serverPlayer.serverLevel()
                .theGame()
                .playerList()
                .broadcastAll(
                    new ClientboundUpdatePlayerUnlocksPacket(serverPlayer.getId(), this.isFirstPacket, this.isActiveExclusive, this.visibility, this.obtained)
                );
        }

        if (!this.updatedNodes.isEmpty() || !this.obtainedChanged.isEmpty() || !this.activeExclusiveChanged.isEmpty()) {
            Map<Holder<PlayerUnlock>, PlayerUnlock.UnlockVisibility> map = new HashMap<>();
            Map<Holder<PlayerUnlock>, Boolean> map2 = new HashMap<>();
            Map<Holder<PlayerUnlock>, Boolean> map3 = new HashMap<>();

            for (Holder<PlayerUnlock> holder : this.updatedNodes) {
                this.updateTreeVisibility(holder, map);
                map.put(holder, this.visibility.get(holder));
            }

            this.updatedNodes.clear();

            for (Holder<PlayerUnlock> holder2 : this.obtainedChanged) {
                map2.put(holder2, this.obtained.getOrDefault(holder2, false));
            }

            this.obtainedChanged.clear();

            for (Holder<PlayerUnlock> holder3 : this.activeExclusiveChanged) {
                map3.put(holder3, this.isActiveExclusive.getOrDefault(holder3, false));
            }

            this.activeExclusiveChanged.clear();
            if (!map2.isEmpty() || !map.isEmpty() || !map3.isEmpty()) {
                serverPlayer.serverLevel()
                    .theGame()
                    .playerList()
                    .broadcastAll(new ClientboundUpdatePlayerUnlocksPacket(serverPlayer.getId(), false, this.isActiveExclusive, map, map2));
            }
        }

        this.isFirstPacket = false;
    }

    private void updateTreeVisibility(Holder<PlayerUnlock> holder, Map<Holder<PlayerUnlock>, PlayerUnlock.UnlockVisibility> map) {
        if (holder.value().defaultVisibility() != this.visibility.getOrDefault(holder, PlayerUnlock.UnlockVisibility.VISIBLE)) {
            PlayerUnlock.UnlockVisibility unlockVisibility = this.visibility.getOrDefault(holder, PlayerUnlock.UnlockVisibility.VISIBLE);
            if (unlockVisibility != PlayerUnlock.UnlockVisibility.INVISIBLE) {
                for (Optional<Holder<PlayerUnlock>> optional = holder.value().parent(); optional.isPresent(); optional = optional.get().value().parent()) {
                    PlayerUnlock.UnlockVisibility unlockVisibility2 = this.visibility.getOrDefault(optional.get(), PlayerUnlock.UnlockVisibility.VISIBLE);
                    if (unlockVisibility2 == PlayerUnlock.UnlockVisibility.INVISIBLE) {
                        this.visibility.put(optional.get(), PlayerUnlock.UnlockVisibility.MYSTERY);
                        map.put(optional.get(), PlayerUnlock.UnlockVisibility.MYSTERY);
                    }
                }
            }
        }
    }

    public boolean isVisibleAtAll(Holder<PlayerUnlock> holder) {
        return this.visibility.getOrDefault(holder, PlayerUnlock.UnlockVisibility.INVISIBLE) == PlayerUnlock.UnlockVisibility.VISIBLE;
    }

    record Data(
        Map<Holder<PlayerUnlock>, Boolean> obtained,
        Map<Holder<PlayerUnlock>, PlayerUnlock.UnlockVisibility> visibility,
        Map<Holder<PlayerUnlock>, Boolean> isActiveExclusive
    ) {
        public static final Codec<ServerPlayerUnlocks.Data> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    Codec.unboundedMap(BuiltInRegistries.PLAYER_UNLOCK.holderByNameCodec(), Codec.BOOL)
                        .fieldOf("obtained")
                        .forGetter(ServerPlayerUnlocks.Data::obtained),
                    Codec.unboundedMap(BuiltInRegistries.PLAYER_UNLOCK.holderByNameCodec(), StringRepresentable.fromEnum(PlayerUnlock.UnlockVisibility::values))
                        .fieldOf("visibility")
                        .forGetter(ServerPlayerUnlocks.Data::visibility),
                    Codec.unboundedMap(BuiltInRegistries.PLAYER_UNLOCK.holderByNameCodec(), Codec.BOOL)
                        .fieldOf("isActiveExclusive")
                        .forGetter(ServerPlayerUnlocks.Data::isActiveExclusive)
                )
                .apply(instance, ServerPlayerUnlocks.Data::new)
        );
    }
}

