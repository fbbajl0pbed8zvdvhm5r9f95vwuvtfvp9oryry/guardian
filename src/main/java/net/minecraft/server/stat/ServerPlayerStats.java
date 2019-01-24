package net.minecraft.server.stat;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.internal.Streams;
import com.google.gson.stream.JsonReader;
import com.mojang.datafixers.DataFixTypes;
import com.mojang.datafixers.DataFixer;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.SharedConstants;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.packet.s2c.play.StatsS2CPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.stat.PlayerStats;
import net.minecraft.stat.Stat;
import net.minecraft.stat.StatType;
import net.minecraft.util.Utils;
import net.minecraft.util.registry.Registry;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerPlayerStats extends PlayerStats {
    private static final Logger LOGGER = LogManager.getLogger();
    private final MinecraftServer server;
    private final File file;
    private final Set<Stat<?>> dirtyStats = Sets.newHashSet();
    private int lastUpdate = -300;

    public ServerPlayerStats(MinecraftServer minecraftServer, File file) {
        this.server = minecraftServer;
        this.file = file;
        if (file.isFile()) {
            try {
                this.deserialize(minecraftServer.getDataFixerUpper(), FileUtils.readFileToString(file));
            } catch (IOException iOException) {
                LOGGER.error("Couldn't read statistics file {}", file, iOException);
            } catch (JsonParseException jsonParseException) {
                LOGGER.error("Couldn't parse statistics file {}", file, jsonParseException);
            }
        }
    }

    public void save() {
        try {
            FileUtils.writeStringToFile(this.file, this.serialize());
        } catch (IOException iOException) {
            LOGGER.error("Couldn't save stats", iOException);
        }
    }

    @Override
    public void set(PlayerEntity playerEntity, Stat<?> stat, int i) {
        super.set(playerEntity, stat, i);
        this.dirtyStats.add(stat);
    }

    private Set<Stat<?>> takeDirty() {
        Set<Stat<?>> set = Sets.newHashSet(this.dirtyStats);
        this.dirtyStats.clear();
        return set;
    }

    public void deserialize(DataFixer dataFixer, String string) {
        try (JsonReader jsonReader = new JsonReader(new StringReader(string))) {
            jsonReader.setLenient(false);
            JsonElement jsonElement = Streams.parse(jsonReader);
            if (!jsonElement.isJsonNull()) {
                NbtCompound nbtCompound = jsonToCompound(jsonElement.getAsJsonObject());
                if (!nbtCompound.contains("DataVersion", 99)) {
                    nbtCompound.putInt("DataVersion", 1343);
                }

                nbtCompound = NbtUtils.fix(dataFixer, DataFixTypes.STATS, nbtCompound, nbtCompound.getInt("DataVersion"));
                if (nbtCompound.contains("stats", 10)) {
                    NbtCompound nbtCompound2 = nbtCompound.getCompound("stats");

                    for (String string2 : nbtCompound2.getKeys()) {
                        if (nbtCompound2.contains(string2, 10)) {
                            Utils.m_03198809(
                                Registry.STAT.m_45772998(new Identifier(string2)),
                                statType -> {
                                    NbtCompound nbtCompound2x = nbtCompound2.getCompound(string2);

                                    for (String string2x : nbtCompound2x.getKeys()) {
                                        if (nbtCompound2x.contains(string2x, 99)) {
                                            Utils.m_03198809(
                                                this.createStat(statType, string2x),
                                                stat -> this.stats.put(stat, nbtCompound2x.getInt(string2x)),
                                                () -> LOGGER.warn("Invalid statistic in {}: Don't know what {} is", this.file, string2x)
                                            );
                                        } else {
                                            LOGGER.warn(
                                                "Invalid statistic value in {}: Don't know what {} is for key {}",
                                                this.file,
                                                nbtCompound2x.get(string2x),
                                                string2x
                                            );
                                        }
                                    }
                                },
                                () -> LOGGER.warn("Invalid statistic type in {}: Don't know what {} is", this.file, string2)
                            );
                        }
                    }
                }
            } else {
                LOGGER.error("Unable to parse Stat data from {}", this.file);
            }
        } catch (JsonParseException | IOException exception) {
            LOGGER.error("Unable to parse Stat data from {}", this.file, exception);
        }
    }

    private <T> Optional<Stat<T>> createStat(StatType<T> statType, String string) {
        return Optional.ofNullable(Identifier.parse(string)).flatMap(statType.getRegistry()::m_45772998).map(statType::get);
    }

    private static NbtCompound jsonToCompound(JsonObject jsonObject) {
        NbtCompound nbtCompound = new NbtCompound();

        for (Entry<String, JsonElement> entry : jsonObject.entrySet()) {
            JsonElement jsonElement = entry.getValue();
            if (jsonElement.isJsonObject()) {
                nbtCompound.put(entry.getKey(), jsonToCompound(jsonElement.getAsJsonObject()));
            } else if (jsonElement.isJsonPrimitive()) {
                JsonPrimitive jsonPrimitive = jsonElement.getAsJsonPrimitive();
                if (jsonPrimitive.isNumber()) {
                    nbtCompound.putInt(entry.getKey(), jsonPrimitive.getAsInt());
                }
            }
        }

        return nbtCompound;
    }

    protected String serialize() {
        Map<StatType<?>, JsonObject> map = Maps.newHashMap();

        for (it.unimi.dsi.fastutil.objects.Object2IntMap.Entry<Stat<?>> entry : this.stats.object2IntEntrySet()) {
            Stat<?> stat = entry.getKey();
            map.computeIfAbsent(stat.getType(), statType -> new JsonObject()).addProperty(getStatId(stat).toString(), entry.getIntValue());
        }

        JsonObject jsonObject = new JsonObject();

        for (Entry<StatType<?>, JsonObject> entry2 : map.entrySet()) {
            jsonObject.add(Registry.STAT.getKey(entry2.getKey()).toString(), entry2.getValue());
        }

        JsonObject jsonObject2 = new JsonObject();
        jsonObject2.add("stats", jsonObject);
        jsonObject2.addProperty("DataVersion", SharedConstants.m_66841122().getWorldVersion());
        return jsonObject2.toString();
    }

    private static <T> Identifier getStatId(Stat<T> stat) {
        return stat.getType().getRegistry().getKey(stat.getValue());
    }

    public void markAllDirty() {
        this.dirtyStats.addAll(this.stats.keySet());
    }

    public void sendStats(ServerPlayerEntity serverPlayerEntity) {
        int i = this.server.getTicks();
        Object2IntMap<Stat<?>> object2IntMap = new Object2IntOpenHashMap<>();
        if (i - this.lastUpdate > 300) {
            this.lastUpdate = i;

            for (Stat<?> stat : this.takeDirty()) {
                object2IntMap.put(stat, this.get(stat));
            }
        }

        serverPlayerEntity.networkHandler.sendPacket(new StatsS2CPacket(object2IntMap));
    }
}

