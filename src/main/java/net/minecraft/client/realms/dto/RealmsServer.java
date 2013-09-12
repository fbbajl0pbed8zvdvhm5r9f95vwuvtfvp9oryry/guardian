package net.minecraft.client.realms.dto;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonIOException;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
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
    public boolean f_59827928;
    public boolean f_31053852;
    public long f_87219316;
    private String decodedMotd;
    private String decodedName;

    public String getMotd() {
        if (this.decodedMotd == null) {
            try {
                this.decodedMotd = URLDecoder.decode(this.motd, "UTF-8");
            } catch (UnsupportedEncodingException var2) {
                this.decodedMotd = this.motd;
            }
        }

        return this.decodedMotd;
    }

    public String getName() {
        if (this.decodedName == null) {
            try {
                this.decodedName = URLDecoder.decode(this.name, "UTF-8");
            } catch (UnsupportedEncodingException var2) {
                this.decodedName = this.name;
            }
        }

        return this.decodedName;
    }

    public void setName(String var1) {
        this.name = var1;
        this.decodedName = null;
    }

    public void setMotd(String var1) {
        this.motd = var1;
        this.decodedMotd = null;
    }

    public void copyFromServer(RealmsServer var1) {
        this.serverName = var1.serverName;
        this.f_87219316 = var1.f_87219316;
        this.f_59827928 = var1.f_59827928;
        this.serverId = var1.serverId;
        this.f_31053852 = true;
    }

    public static RealmsServer parse(JsonObject var0) {
        RealmsServer var1 = new RealmsServer();

        try {
            var1.id = var0.get("id").getAsLong();
            var1.name = var0.get("name").getAsString();
            var1.motd = var0.get("motd").getAsString();
            var1.state = var0.get("state").getAsString();
            var1.owner = var0.get("owner").getAsString();
            if (var0.get("invited").isJsonArray()) {
                var1.invites = getListFromJsonArray(var0.get("invited").getAsJsonArray());
            } else {
                var1.invites = new ArrayList();
            }

            var1.daysLeft = var0.get("daysLeft").getAsInt();
            var1.ip = var0.get("ip").getAsString();
            var1.expired = var0.get("expired").getAsBoolean();
            var1.difficulty = var0.get("difficulty").getAsInt();
            var1.gameMode = var0.get("gameMode").getAsInt();
        } catch (IllegalArgumentException var3) {
        }

        return var1;
    }

    private static List getListFromJsonArray(JsonArray var0) {
        ArrayList var1 = new ArrayList();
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

