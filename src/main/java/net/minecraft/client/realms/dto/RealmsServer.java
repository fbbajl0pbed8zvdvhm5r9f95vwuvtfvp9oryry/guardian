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
    public List invites;
    public String ip;
    @JsonIgnore
    public int serverId;
    @JsonIgnore
    public int f_2395336;
    @JsonIgnore
    public String f_0788338 = "";
    @JsonIgnore
    public String serverName = "";
    @JsonIgnore
    public boolean f_8828385;
    @JsonIgnore
    public long f_4012702;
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
        this.f_0788338 = var1.f_0788338;
        this.f_2395336 = var1.f_2395336;
        this.f_4012702 = var1.f_4012702;
        this.f_8828385 = var1.f_8828385;
        this.serverId = var1.serverId;
    }
}

