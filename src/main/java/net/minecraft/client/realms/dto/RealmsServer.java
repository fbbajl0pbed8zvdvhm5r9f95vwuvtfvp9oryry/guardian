package net.minecraft.client.realms.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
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
    public List<String> invites;
    public String ip;
    public boolean expired;
    @JsonIgnore
    public int serverId;
    @JsonIgnore
    public int f_38118438;
    @JsonIgnore
    public String f_66795962 = "";
    @JsonIgnore
    public String serverName = "";
    @JsonIgnore
    public boolean f_59827928;
    @JsonIgnore
    public long f_87219316;
    @JsonIgnore
    private String decodedMotd = null;
    @JsonIgnore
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
}

