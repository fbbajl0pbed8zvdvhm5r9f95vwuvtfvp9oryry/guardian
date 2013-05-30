package net.minecraft.client.realms.dto;

import argo.jdom.JdomParser;
import argo.jdom.JsonNode;
import argo.saj.InvalidSyntaxException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RealmsServer extends ValueObject {
    public long id;
    public String name;
    public String motd;
    public String state;
    public String owner;
    public List invites;
    public String ip;
    public boolean expired;
    public int difficulty = 0;
    public int gameMode = 0;
    public int daysLeft;
    public int serverId;
    public String f_66795962 = "";
    public String serverName = "";
    public boolean f_59827928;
    public boolean f_31053852 = false;
    public long f_87219316;
    private String decodedMotd = null;
    private String decodedName = null;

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
        this.f_66795962 = var1.f_66795962;
        this.f_87219316 = var1.f_87219316;
        this.f_59827928 = var1.f_59827928;
        this.serverId = var1.serverId;
        this.f_31053852 = true;
    }

    public static RealmsServer parse(JsonNode var0) {
        RealmsServer var1 = new RealmsServer();

        try {
            var1.id = Long.parseLong(var0.getNumberValue("id"));
            var1.name = var0.getStringValue("name");
            var1.motd = var0.getStringValue("motd");
            var1.state = var0.getStringValue("state");
            var1.owner = var0.getStringValue("owner");
            if (var0.isArrayNode("invited")) {
                var1.invites = getListFromJsonArray(var0.getArrayNode("invited"));
            } else {
                var1.invites = new ArrayList();
            }

            var1.daysLeft = Integer.parseInt(var0.getNumberValue("daysLeft"));
            var1.ip = var0.getStringValue("ip");
            var1.expired = var0.getBooleanValue("expired");
            var1.difficulty = Integer.parseInt(var0.getNumberValue("difficulty"));
            var1.gameMode = Integer.parseInt(var0.getNumberValue("gameMode"));
        } catch (IllegalArgumentException var3) {
        }

        return var1;
    }

    private static List getListFromJsonArray(List var0) {
        ArrayList var1 = new ArrayList();

        for (JsonNode var3 : var0) {
            var1.add(var3.getStringValue());
        }

        return var1;
    }

    public static RealmsServer createServer(String var0) {
        RealmsServer var1 = new RealmsServer();

        try {
            var1 = parse(new JdomParser().parse(var0));
        } catch (InvalidSyntaxException var3) {
        }

        return var1;
    }
}

