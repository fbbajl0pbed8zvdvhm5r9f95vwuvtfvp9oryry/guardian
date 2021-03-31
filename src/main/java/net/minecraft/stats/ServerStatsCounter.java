package net.minecraft.stats;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.internal.Streams;
import com.google.gson.stream.JsonReader;
import com.mojang.datafixers.DataFixer;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.game.ClientboundAwardStatsPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.entity.player.Player;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerStatsCounter extends StatsCounter {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final int STAT_REQUEST_COOLDOWN = 300;
    private final MinecraftServer server;
    private final File file;
    private final Set<Stat<?>> dirty = Sets.newHashSet();
    private int lastStatRequest = -300;

    public ServerStatsCounter(MinecraftServer minecraftServer, File file) {
        this.server = minecraftServer;
        this.file = file;
        if (file.isFile()) {
            try {
                this.parseLocal(minecraftServer.getFixerUpper(), FileUtils.readFileToString(file));
            } catch (IOException var4) {
                LOGGER.error((String)"Couldn't read statistics file {}", (Object)file, (Object)var4);
            } catch (JsonParseException var5) {
                LOGGER.error((String)"Couldn't parse statistics file {}", (Object)file, (Object)var5);
            }
        }

    }

    public void save() {
        try {
            FileUtils.writeStringToFile(this.file, this.toJson());
        } catch (IOException var2) {
            LOGGER.error((String)"Couldn't save stats", (Throwable)var2);
        }

    }

    public void setValue(Player player, Stat<?> stat, int i) {
        super.setValue(player, stat, i);
        this.dirty.add(stat);
    }

    private Set<Stat<?>> getDirty() {
        Set<Stat<?>> set = Sets.newHashSet((Iterable)this.dirty);
        this.dirty.clear();
        return set;
    }

    public void parseLocal(DataFixer dataFixer, String string) {
        try {
            JsonReader jsonReader = new JsonReader(new StringReader(string));
            Throwable var4 = null;

            try {
                jsonReader.setLenient(false);
                JsonElement jsonElement = Streams.parse(jsonReader);
                if (!jsonElement.isJsonNull()) {
                    CompoundTag compoundTag = fromJson(jsonElement.getAsJsonObject());
                    if (!compoundTag.contains("DataVersion", 99)) {
                        compoundTag.putInt("DataVersion", 1343);
                    }

                    compoundTag = NbtUtils.update(dataFixer, DataFixTypes.STATS, compoundTag, compoundTag.getInt("DataVersion"));
                    if (compoundTag.contains("stats", 10)) {
                        CompoundTag compoundTag2 = compoundTag.getCompound("stats");
                        Iterator var8 = compoundTag2.getAllKeys().iterator();

                        while(var8.hasNext()) {
                            String string2 = (String)var8.next();
                            if (compoundTag2.contains(string2, 10)) {
                                Util.ifElse(Registry.STAT_TYPE.getOptional(new ResourceLocation(string2)), (statType) -> {
                                    CompoundTag compoundTag2x = compoundTag2.getCompound(string2);
                                    Iterator var5 = compoundTag2x.getAllKeys().iterator();

                                    while(var5.hasNext()) {
                                        String string2x = (String)var5.next();
                                        if (compoundTag2x.contains(string2x, 99)) {
                                            Util.ifElse(this.getStat(statType, string2x), (stat) -> {
                                                this.stats.put(stat, compoundTag2x.getInt(string2x));
                                            }, () -> {
                                                LOGGER.warn((String)"Invalid statistic in {}: Don't know what {} is", (Object)this.file, (Object)string2x);
                                            });
                                        } else {
                                            LOGGER.warn((String)"Invalid statistic value in {}: Don't know what {} is for key {}", (Object)this.file, compoundTag2x.get(string2x), string2x);
                                        }
                                    }

                                }, () -> {
                                    LOGGER.warn((String)"Invalid statistic type in {}: Don't know what {} is", (Object)this.file, (Object)string2);
                                });
                            }
                        }
                    }

                    return;
                }

                LOGGER.error((String)"Unable to parse Stat data from {}", (Object)this.file);
            } catch (Throwable var19) {
                var4 = var19;
                throw var19;
            } finally {
                if (jsonReader != null) {
                    if (var4 != null) {
                        try {
                            jsonReader.close();
                        } catch (Throwable var18) {
                            var4.addSuppressed(var18);
                        }
                    } else {
                        jsonReader.close();
                    }
                }

            }

        } catch (IOException | JsonParseException var21) {
            LOGGER.error((String)"Unable to parse Stat data from {}", (Object)this.file, (Object)var21);
        }
    }

    private <T> Optional<Stat<T>> getStat(StatType<T> statType, String string) {
        Optional var10000 = Optional.ofNullable(ResourceLocation.tryParse(string));
        Registry var10001 = statType.getRegistry();
        var10001.getClass();
        var10000 = var10000.flatMap(var10001::getOptional);
        statType.getClass();
        return var10000.map(statType::get);
    }

    private static CompoundTag fromJson(JsonObject jsonObject) {
        CompoundTag compoundTag = new CompoundTag();
        Iterator var2 = jsonObject.entrySet().iterator();

        while(var2.hasNext()) {
            Map.Entry<String, JsonElement> entry = (Map.Entry)var2.next();
            JsonElement jsonElement = (JsonElement)entry.getValue();
            if (jsonElement.isJsonObject()) {
                compoundTag.put((String)entry.getKey(), fromJson(jsonElement.getAsJsonObject()));
            } else if (jsonElement.isJsonPrimitive()) {
                JsonPrimitive jsonPrimitive = jsonElement.getAsJsonPrimitive();
                if (jsonPrimitive.isNumber()) {
                    compoundTag.putInt((String)entry.getKey(), jsonPrimitive.getAsInt());
                }
            }
        }

        return compoundTag;
    }

    protected String toJson() {
        Map<StatType<?>, JsonObject> map = Maps.newHashMap();
        ObjectIterator var2 = this.stats.object2IntEntrySet().iterator();

        while(var2.hasNext()) {
            Object2IntMap.Entry<Stat<?>> entry = (Object2IntMap.Entry)var2.next();
            Stat<?> stat = (Stat)entry.getKey();
            ((JsonObject)map.computeIfAbsent(stat.getType(), (statType) -> {
                return new JsonObject();
            })).addProperty(getKey(stat).toString(), (Number)entry.getIntValue());
        }

        JsonObject jsonObject = new JsonObject();
        Iterator var6 = map.entrySet().iterator();

        while(var6.hasNext()) {
            Map.Entry<StatType<?>, JsonObject> entry2 = (Map.Entry)var6.next();
            jsonObject.add(Registry.STAT_TYPE.getKey(entry2.getKey()).toString(), (JsonElement)entry2.getValue());
        }

        JsonObject jsonObject2 = new JsonObject();
        jsonObject2.add("stats", jsonObject);
        jsonObject2.addProperty("DataVersion", (Number)SharedConstants.getCurrentVersion().getWorldVersion());
        return jsonObject2.toString();
    }

    private static <T> ResourceLocation getKey(Stat<T> stat) {
        return stat.getType().getRegistry().getKey(stat.getValue());
    }

    public void markAllDirty() {
        this.dirty.addAll(this.stats.keySet());
    }

    public void sendStats(ServerPlayer serverPlayer) {
        int i = this.server.getTickCount();
        Object2IntMap<Stat<?>> object2IntMap = new Object2IntOpenHashMap();
        if (i - this.lastStatRequest > 300) {
            this.lastStatRequest = i;
            Iterator var4 = this.getDirty().iterator();

            while(var4.hasNext()) {
                Stat<?> stat = (Stat)var4.next();
                object2IntMap.put(stat, this.getValue(stat));
            }
        }

        serverPlayer.connection.send(new ClientboundAwardStatsPacket(object2IntMap));
    }
}

