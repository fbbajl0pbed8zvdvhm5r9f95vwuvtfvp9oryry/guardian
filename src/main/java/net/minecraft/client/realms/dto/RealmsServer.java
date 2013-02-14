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
    public List<String> invited;
    public String ip;
    public boolean expired;
    @JsonIgnore
    public int protocol;
    @JsonIgnore
    public int nrOfPlayers;
    @JsonIgnore
    public String version = "";
    @JsonIgnore
    public String status = "";
    @JsonIgnore
    public boolean pinged;
    @JsonIgnore
    public long ping;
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

    public void latestStatFrom(RealmsServer var1) {
        this.status = var1.status;
        this.version = var1.version;
        this.nrOfPlayers = var1.nrOfPlayers;
        this.ping = var1.ping;
        this.pinged = var1.pinged;
        this.protocol = var1.protocol;
    }
}

