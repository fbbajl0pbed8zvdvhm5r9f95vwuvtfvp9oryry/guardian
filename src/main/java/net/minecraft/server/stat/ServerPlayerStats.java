package net.minecraft.server.stat;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.StatsS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.stat.PlayerStats;
import net.minecraft.stat.Stat;
import net.minecraft.stat.StatCounter;
import net.minecraft.stat.StatProgress;
import net.minecraft.stat.Stats;
import net.minecraft.stat.achievement.AchievementStat;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.text.TranslatableText;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerPlayerStats extends PlayerStats {
    private static final Logger LOGGER = LogManager.getLogger();
    private final MinecraftServer server;
    private final File file;
    private final Set<Stat> dirtyStats = Sets.newHashSet();
    private int lastUpdate = -300;
    private boolean dirty = false;

    public ServerPlayerStats(MinecraftServer minecraftServer, File file) {
        this.server = minecraftServer;
        this.file = file;
    }

    public void load() {
        if (this.file.isFile()) {
            try {
                this.counters.clear();
                this.counters.putAll(this.deserialize(FileUtils.readFileToString(this.file)));
            } catch (IOException iOException) {
                LOGGER.error("Couldn't read statistics file " + this.file, iOException);
            } catch (JsonParseException jsonParseException) {
                LOGGER.error("Couldn't parse statistics file " + this.file, jsonParseException);
            }
        }
    }

    public void save() {
        try {
            FileUtils.writeStringToFile(this.file, serialize(this.counters));
        } catch (IOException iOException) {
            LOGGER.error("Couldn't save stats", iOException);
        }
    }

    @Override
    public void set(PlayerEntity playerEntity, Stat stat, int i) {
        int j = stat.isAchievement() ? this.get(stat) : 0;
        super.set(playerEntity, stat, i);
        this.dirtyStats.add(stat);
        if (stat.isAchievement() && j == 0 && i > 0) {
            this.dirty = true;
            if (this.server.shouldAnnouncePlayerAchievements()) {
                this.server
                    .getPlayerManager()
                    .sendSystemMessage(new TranslatableText("chat.type.achievement", playerEntity.getDisplayName(), stat.getNameForChat()));
            }
        }

        if (stat.isAchievement() && j > 0 && i == 0) {
            this.dirty = true;
            if (this.server.shouldAnnouncePlayerAchievements()) {
                this.server
                    .getPlayerManager()
                    .sendSystemMessage(new TranslatableText("chat.type.achievement.taken", playerEntity.getDisplayName(), stat.getNameForChat()));
            }
        }
    }

    public Set<Stat> takeDirty() {
        Set<Stat> set = Sets.newHashSet(this.dirtyStats);
        this.dirtyStats.clear();
        this.dirty = false;
        return set;
    }

    public Map<Stat, StatCounter> deserialize(String string) {
        JsonElement jsonElement = new JsonParser().parse(string);
        if (!jsonElement.isJsonObject()) {
            return Maps.newHashMap();
        }

        JsonObject jsonObject = jsonElement.getAsJsonObject();
        Map<Stat, StatCounter> map = Maps.newHashMap();

        for (Entry<String, JsonElement> entry : jsonObject.entrySet()) {
            Stat stat = Stats.byKey(entry.getKey());
            if (stat != null) {
                StatCounter statCounter = new StatCounter();
                if (entry.getValue().isJsonPrimitive() && entry.getValue().getAsJsonPrimitive().isNumber()) {
                    statCounter.setValue(entry.getValue().getAsInt());
                } else if (entry.getValue().isJsonObject()) {
                    JsonObject jsonObject2 = entry.getValue().getAsJsonObject();
                    if (jsonObject2.has("value") && jsonObject2.get("value").isJsonPrimitive() && jsonObject2.get("value").getAsJsonPrimitive().isNumber()) {
                        statCounter.setValue(jsonObject2.getAsJsonPrimitive("value").getAsInt());
                    }

                    if (jsonObject2.has("progress") && stat.getProgressType() != null) {
                        try {
                            Constructor<? extends StatProgress> constructor = stat.getProgressType().getConstructor();
                            StatProgress statProgress = constructor.newInstance();
                            statProgress.update(jsonObject2.get("progress"));
                            statCounter.setProgress(statProgress);
                        } catch (Throwable throwable) {
                            LOGGER.warn("Invalid statistic progress in " + this.file, throwable);
                        }
                    }
                }

                map.put(stat, statCounter);
            } else {
                LOGGER.warn("Invalid statistic in " + this.file + ": Don't know what " + entry.getKey() + " is");
            }
        }

        return map;
    }

    public static String serialize(Map<Stat, StatCounter> map) {
        JsonObject jsonObject = new JsonObject();

        for (Entry<Stat, StatCounter> entry : map.entrySet()) {
            if (entry.getValue().getProgress() != null) {
                JsonObject jsonObject2 = new JsonObject();
                jsonObject2.addProperty("value", entry.getValue().getValue());

                try {
                    jsonObject2.add("progress", entry.getValue().<StatProgress>getProgress().toJson());
                } catch (Throwable throwable) {
                    LOGGER.warn("Couldn't save statistic " + entry.getKey().getDecoratedName() + ": error serializing progress", throwable);
                }

                jsonObject.add(entry.getKey().key, jsonObject2);
            } else {
                jsonObject.addProperty(entry.getKey().key, entry.getValue().getValue());
            }
        }

        return jsonObject.toString();
    }

    public void markAllDirty() {
        for (Stat stat : this.counters.keySet()) {
            this.dirtyStats.add(stat);
        }
    }

    public void sendStats(ServerPlayerEntity serverPlayerEntity) {
        int i = this.server.getTicks();
        Map<Stat, Integer> map = Maps.newHashMap();
        if (this.dirty || i - this.lastUpdate > 300) {
            this.lastUpdate = i;

            for (Stat stat : this.takeDirty()) {
                map.put(stat, this.get(stat));
            }
        }

        serverPlayerEntity.networkHandler.sendPacket(new StatsS2CPacket(map));
    }

    public void sendAchievements(ServerPlayerEntity serverPlayerEntity) {
        Map<Stat, Integer> map = Maps.newHashMap();

        for (AchievementStat achievementStat : Achievements.ALL) {
            if (this.hasAchievement(achievementStat)) {
                map.put(achievementStat, this.get((Stat)achievementStat));
                this.dirtyStats.remove(achievementStat);
            }
        }

        serverPlayerEntity.networkHandler.sendPacket(new StatsS2CPacket(map));
    }

    public boolean isDirty() {
        return this.dirty;
    }
}

