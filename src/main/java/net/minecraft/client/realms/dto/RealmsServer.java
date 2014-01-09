package net.minecraft.client.realms.dto;

import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonIOException;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

@Environment(EnvType.CLIENT)
public class RealmsServer {
    public long id;
    public String name;
    public String motd;
    public String state;
    public String owner;
    public List invites;
    public String ip;
    public boolean expired;
    public int difficulty;
    public int gameMode;
    public int daysLeft;
    public int serverId;
    public String serverName = "";
    public String playerCount = "§70";
    public long f_93058877 = 0L;

    public String getMotd() {
        return this.motd;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String var1) {
        this.name = var1;
    }

    public void setMotd(String var1) {
        this.motd = var1;
    }

    public void copyFromServer(RealmsServer var1) {
        this.serverName = var1.serverName;
        this.serverId = var1.serverId;
        this.f_93058877 = var1.f_93058877;
    }

    public static RealmsServer parse(JsonObject var0) {
        RealmsServer var1 = new RealmsServer();

        try {
            var1.id = !var0.get("id").isJsonNull() ? var0.get("id").getAsLong() : -1L;
            var1.name = !var0.get("name").isJsonNull() ? var0.get("name").getAsString() : null;
            var1.motd = !var0.get("motd").isJsonNull() ? var0.get("motd").getAsString() : null;
            var1.state = !var0.get("state").isJsonNull() ? var0.get("state").getAsString() : RealmsServerState.CLOSED.name();
            var1.owner = !var0.get("owner").isJsonNull() ? var0.get("owner").getAsString() : null;
            if (var0.get("invited").isJsonArray()) {
                var1.invites = getListFromJsonArray(var0.get("invited").getAsJsonArray());
            } else {
                var1.invites = Lists.newArrayList();
            }

            var1.daysLeft = !var0.get("daysLeft").isJsonNull() ? var0.get("daysLeft").getAsInt() : 0;
            var1.ip = !var0.get("ip").isJsonNull() ? var0.get("ip").getAsString() : null;
            var1.expired = !var0.get("expired").isJsonNull() && var0.get("expired").getAsBoolean();
            var1.difficulty = !var0.get("difficulty").isJsonNull() ? var0.get("difficulty").getAsInt() : 0;
            var1.gameMode = !var0.get("gameMode").isJsonNull() ? var0.get("gameMode").getAsInt() : 0;
        } catch (IllegalArgumentException var3) {
        }

        return var1;
    }

    private static List getListFromJsonArray(JsonArray var0) {
        ArrayList var1 = Lists.newArrayList();
        Iterator var2 = var0.iterator();

        while (var2.hasNext()) {
            var1.add(((JsonElement)var2.next()).getAsString());
        }

        return var1;
    }

    public static RealmsServer createServer(String var0) {
        RealmsServer var1 = new RealmsServer();

        try {
            JsonParser var2 = new JsonParser();
            JsonObject var3 = var2.parse(var0).getAsJsonObject();
            var1 = parse(var3);
        } catch (JsonIOException var4) {
        } catch (JsonSyntaxException var5) {
        }

        return var1;
    }

    public boolean m_87206913(long var1) {
        return var1 - this.f_93058877 >= 6000L;
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
            .append(this.id)
            .append(this.name)
            .append(this.motd)
            .append(this.state)
            .append(this.owner)
            .append(this.expired)
            .toHashCode();
    }

    @Override
    public boolean equals(Object var1) {
        if (var1 == null) {
            return false;
        }

        if (var1 == this) {
            return true;
        }

        if (var1.getClass() != this.getClass()) {
            return false;
        }

        RealmsServer var2 = (RealmsServer)var1;
        return new EqualsBuilder()
            .append(this.id, var2.id)
            .append(this.name, var2.name)
            .append(this.motd, var2.motd)
            .append(this.state, var2.state)
            .append(this.owner, var2.owner)
            .append(this.expired, var2.expired)
            .isEquals();
    }
}

