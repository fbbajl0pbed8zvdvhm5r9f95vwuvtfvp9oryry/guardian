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
import java.util.HashMap;
import java.util.HashSet;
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
    private final Set dirtyStats = Sets.newHashSet();
    private int lastUpdate = -300;
    private boolean dirty = false;

    public ServerPlayerStats(MinecraftServer var1, File var2) {
        this.server = var1;
        this.file = var2;
    }

    public void load() {
        if (this.file.isFile()) {
            try {
                this.counters.clear();
                this.counters.putAll(this.deserialize(FileUtils.readFileToString(this.file)));
            } catch (IOException var2) {
                LOGGER.error("Couldn't read statistics file " + this.file, var2);
            } catch (JsonParseException var3) {
                LOGGER.error("Couldn't parse statistics file " + this.file, var3);
            }
        }
    }

    public void save() {
        try {
            FileUtils.writeStringToFile(this.file, serialize(this.counters));
        } catch (IOException var2) {
            LOGGER.error("Couldn't save stats", var2);
        }
    }

    @Override
    public void set(PlayerEntity var1, Stat var2, int var3) {
        int var4 = var2.isAchievement() ? this.get(var2) : 0;
        super.set(var1, var2, var3);
        this.dirtyStats.add(var2);
        if (var2.isAchievement() && var4 == 0 && var3 > 0) {
            this.dirty = true;
            if (this.server.shouldAnnouncePlayerAchievements()) {
                this.server.getPlayerManager().sendSystemMessage(new TranslatableText("chat.type.achievement", var1.getDisplayName(), var2.getNameForChat()));
            }
        }

        if (var2.isAchievement() && var4 > 0 && var3 == 0) {
            this.dirty = true;
            if (this.server.shouldAnnouncePlayerAchievements()) {
                this.server
                    .getPlayerManager()
                    .sendSystemMessage(new TranslatableText("chat.type.achievement.taken", var1.getDisplayName(), var2.getNameForChat()));
            }
        }
    }

    public Set takeDirty() {
        HashSet var1 = Sets.newHashSet(this.dirtyStats);
        this.dirtyStats.clear();
        this.dirty = false;
        return var1;
    }

    public Map deserialize(String var1) {
        JsonElement var2 = new JsonParser().parse(var1);
        if (!var2.isJsonObject()) {
            return Maps.newHashMap();
        }

        JsonObject var3 = var2.getAsJsonObject();
        HashMap var4 = Maps.newHashMap();

        for (Entry var6 : var3.entrySet()) {
            Stat var7 = Stats.byKey((String)var6.getKey());
            if (var7 != null) {
                StatCounter var8 = new StatCounter();
                if (((JsonElement)var6.getValue()).isJsonPrimitive() && ((JsonElement)var6.getValue()).getAsJsonPrimitive().isNumber()) {
                    var8.setValue(((JsonElement)var6.getValue()).getAsInt());
                } else if (((JsonElement)var6.getValue()).isJsonObject()) {
                    JsonObject var9 = ((JsonElement)var6.getValue()).getAsJsonObject();
                    if (var9.has("value") && var9.get("value").isJsonPrimitive() && var9.get("value").getAsJsonPrimitive().isNumber()) {
                        var8.setValue(var9.getAsJsonPrimitive("value").getAsInt());
                    }

                    if (var9.has("progress") && var7.getProgressType() != null) {
                        try {
                            Constructor var10 = var7.getProgressType().getConstructor();
                            StatProgress var11 = (StatProgress)var10.newInstance();
                            var11.update(var9.get("progress"));
                            var8.setProgress(var11);
                        } catch (Throwable var12) {
                            LOGGER.warn("Invalid statistic progress in " + this.file, var12);
                        }
                    }
                }

                var4.put(var7, var8);
            } else {
                LOGGER.warn("Invalid statistic in " + this.file + ": Don't know what " + (String)var6.getKey() + " is");
            }
        }

        return var4;
    }

    public static String serialize(Map var0) {
        JsonObject var1 = new JsonObject();

        for (Entry var3 : var0.entrySet()) {
            if (((StatCounter)var3.getValue()).getProgress() != null) {
                JsonObject var4 = new JsonObject();
                var4.addProperty("value", ((StatCounter)var3.getValue()).getValue());

                try {
                    var4.add("progress", ((StatCounter)var3.getValue()).getProgress().toJson());
                } catch (Throwable var6) {
                    LOGGER.warn("Couldn't save statistic " + ((Stat)var3.getKey()).getDecoratedName() + ": error serializing progress", var6);
                }

                var1.add(((Stat)var3.getKey()).key, var4);
            } else {
                var1.addProperty(((Stat)var3.getKey()).key, ((StatCounter)var3.getValue()).getValue());
            }
        }

        return var1.toString();
    }

    public void markAllDirty() {
        for (Stat var2 : this.counters.keySet()) {
            this.dirtyStats.add(var2);
        }
    }

    public void sendStats(ServerPlayerEntity var1) {
        int var2 = this.server.getTicks();
        HashMap var3 = Maps.newHashMap();
        if (this.dirty || var2 - this.lastUpdate > 300) {
            this.lastUpdate = var2;

            for (Stat var5 : this.takeDirty()) {
                var3.put(var5, this.get(var5));
            }
        }

        var1.networkHandler.sendPacket(new StatsS2CPacket(var3));
    }

    public void sendAchievements(ServerPlayerEntity var1) {
        HashMap var2 = Maps.newHashMap();

        for (AchievementStat var4 : Achievements.ALL) {
            if (this.hasAchievement(var4)) {
                var2.put(var4, this.get((Stat)var4));
                this.dirtyStats.remove(var4);
            }
        }

        var1.networkHandler.sendPacket(new StatsS2CPacket(var2));
    }

    public boolean isDirty() {
        return this.dirty;
    }
}

