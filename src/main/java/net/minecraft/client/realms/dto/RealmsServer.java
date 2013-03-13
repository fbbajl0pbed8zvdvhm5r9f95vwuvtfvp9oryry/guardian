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
public class RealmsServer extends ValueObject implements Comparable {
    public long id;
    public String name;
    public String motd;
    public String state;
    public String owner;
    public List invites;
    public String ip;
    public boolean expired;
    public int serverId;
    public int f_38118438;
    public String f_66795962 = "";
    public String serverName = "";
    public boolean f_59827928;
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
        this.f_38118438 = var1.f_38118438;
        this.f_87219316 = var1.f_87219316;
        this.f_59827928 = var1.f_59827928;
        this.serverId = var1.serverId;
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

            var1.ip = var0.getStringValue("ip");
            var1.expired = var0.getBooleanValue("expired");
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

    public int compareTo(RealmsServer var1) {
        if (this.owner.equals(var1.owner)) {
            if (this.id < var1.id) {
                return 1;
            } else {
                return this.id > var1.id ? -1 : 0;
            }
        } else {
            if (this.state.equals("CLOSED") || var1.state.equals("CLOSED")) {
                if (this.state.equals("CLOSED")) {
                    return 1;
                }

                if (var1.state.equals("CLOSED")) {
                    return 0;
                }
            }

            if (this.id < var1.id) {
                return 1;
            } else {
                return this.id > var1.id ? -1 : 0;
            }
        }
    }
}

