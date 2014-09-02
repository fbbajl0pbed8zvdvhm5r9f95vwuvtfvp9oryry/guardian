package net.minecraft.stat;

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
import net.minecraft.advancement.Achievement;
import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.packet.s2c.play.StatsUpdateS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.JsonElementProvider;
import net.minecraft.util.JsonIntSerializable;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerStatHandler extends StatHandler {
    private static final Logger LOGGER = LogManager.getLogger();
    private final MinecraftServer server;
    private final File file;
    private final Set pendingStats = Sets.newHashSet();
    private int lastStatsUpdate = -300;
    private boolean field_9036 = false;

    public ServerStatHandler(MinecraftServer var1, File var2) {
        this.server = var1;
        this.file = var2;
    }

    public void method_8270() {
        if (this.file.isFile()) {
            try {
                this.stats.clear();
                this.stats.putAll(this.method_8271(FileUtils.readFileToString(this.file)));
            } catch (IOException var2) {
                LOGGER.error("Couldn't read statistics file " + this.file, var2);
            } catch (JsonParseException var3) {
                LOGGER.error("Couldn't parse statistics file " + this.file, var3);
            }
        }
    }

    public void save() {
        try {
            FileUtils.writeStringToFile(this.file, method_8272(this.stats));
        } catch (IOException var2) {
            LOGGER.error("Couldn't save stats", var2);
        }
    }

    @Override
    public void setStatLevel(PlayerEntity var1, Stat var2, int var3) {
        int var4 = var2.isAchievement() ? this.getStatLevel(var2) : 0;
        super.setStatLevel(var1, var2, var3);
        this.pendingStats.add(var2);
        if (var2.isAchievement() && var4 == 0 && var3 > 0) {
            this.field_9036 = true;
            if (this.server.shouldAnnouncePlayerAchievements()) {
                this.server.getPlayerManager().sendToAll(new TranslatableText("chat.type.achievement", var1.getName(), var2.method_8281()));
            }
        }

        if (var2.isAchievement() && var4 > 0 && var3 == 0) {
            this.field_9036 = true;
            if (this.server.shouldAnnouncePlayerAchievements()) {
                this.server.getPlayerManager().sendToAll(new TranslatableText("chat.type.achievement.taken", var1.getName(), var2.method_8281()));
            }
        }
    }

    public Set takePendingStats() {
        HashSet var1 = Sets.newHashSet(this.pendingStats);
        this.pendingStats.clear();
        this.field_9036 = false;
        return var1;
    }

    public Map method_8271(String var1) {
        JsonElement var2 = new JsonParser().parse(var1);
        if (!var2.isJsonObject()) {
            return Maps.newHashMap();
        }

        JsonObject var3 = var2.getAsJsonObject();
        HashMap var4 = Maps.newHashMap();

        for (Entry var6 : var3.entrySet()) {
            Stat var7 = Stats.getAStat((String)var6.getKey());
            if (var7 != null) {
                JsonIntSerializable var8 = new JsonIntSerializable();
                if (((JsonElement)var6.getValue()).isJsonPrimitive() && ((JsonElement)var6.getValue()).getAsJsonPrimitive().isNumber()) {
                    var8.setValue(((JsonElement)var6.getValue()).getAsInt());
                } else if (((JsonElement)var6.getValue()).isJsonObject()) {
                    JsonObject var9 = ((JsonElement)var6.getValue()).getAsJsonObject();
                    if (var9.has("value") && var9.get("value").isJsonPrimitive() && var9.get("value").getAsJsonPrimitive().isNumber()) {
                        var8.setValue(var9.getAsJsonPrimitive("value").getAsInt());
                    }

                    if (var9.has("progress") && var7.getJsonElementProvider() != null) {
                        try {
                            Constructor var10 = var7.getJsonElementProvider().getConstructor();
                            JsonElementProvider var11 = (JsonElementProvider)var10.newInstance();
                            var11.read(var9.get("progress"));
                            var8.setJsonElementProvider(var11);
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

    public static String method_8272(Map var0) {
        JsonObject var1 = new JsonObject();

        for (Entry var3 : var0.entrySet()) {
            if (((JsonIntSerializable)var3.getValue()).getJsonElementProvider() != null) {
                JsonObject var4 = new JsonObject();
                var4.addProperty("value", ((JsonIntSerializable)var3.getValue()).getValue());

                try {
                    var4.add("progress", ((JsonIntSerializable)var3.getValue()).getJsonElementProvider().write());
                } catch (Throwable var6) {
                    LOGGER.warn("Couldn't save statistic " + ((Stat)var3.getKey()).getText() + ": error serializing progress", var6);
                }

                var1.add(((Stat)var3.getKey()).name, var4);
            } else {
                var1.addProperty(((Stat)var3.getKey()).name, ((JsonIntSerializable)var3.getValue()).getValue());
            }
        }

        return var1.toString();
    }

    public void updateStatSet() {
        for (Stat var2 : this.stats.keySet()) {
            this.pendingStats.add(var2);
        }
    }

    public void method_8273(ServerPlayerEntity var1) {
        int var2 = this.server.getTicks();
        HashMap var3 = Maps.newHashMap();
        if (this.field_9036 || var2 - this.lastStatsUpdate > 300) {
            this.lastStatsUpdate = var2;

            for (Stat var5 : this.takePendingStats()) {
                var3.put(var5, this.getStatLevel(var5));
            }
        }

        var1.networkHandler.sendPacket(new StatsUpdateS2CPacket(var3));
    }

    public void method_8275(ServerPlayerEntity var1) {
        HashMap var2 = Maps.newHashMap();

        for (Achievement var4 : AchievementsAndCriterions.ACHIEVEMENTS) {
            if (this.hasAchievement(var4)) {
                var2.put(var4, this.getStatLevel(var4));
                this.pendingStats.remove(var4);
            }
        }

        var1.networkHandler.sendPacket(new StatsUpdateS2CPacket(var2));
    }

    public boolean method_8278() {
        return this.field_9036;
    }
}

