package net.minecraft.client.options;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;

@Environment(EnvType.CLIENT)
public class ServerListEntry {
    public String name;
    public String ip;
    public String status;
    public String motd;
    public long ping;
    public int protocol = 14;
    public String version = "14w11a";
    public boolean loaded;
    public String onlinePlayers;
    private boolean mustAcceptTextures = true;
    private boolean acceptsTextures;
    private boolean hideAddress;
    private String icon;

    public ServerListEntry(String var1, String var2) {
        this.name = var1;
        this.ip = var2;
    }

    public NbtCompound toNbt() {
        NbtCompound var1 = new NbtCompound();
        var1.putString("name", this.name);
        var1.putString("ip", this.ip);
        var1.putBoolean("hideAddress", this.hideAddress);
        if (this.icon != null) {
            var1.putString("icon", this.icon);
        }

        if (!this.mustAcceptTextures) {
            var1.putBoolean("acceptTextures", this.acceptsTextures);
        }

        return var1;
    }

    public boolean acceptTextures() {
        return this.acceptsTextures;
    }

    public boolean mustAcceptTextures() {
        return this.mustAcceptTextures;
    }

    public void setAcceptsTextures(boolean var1) {
        this.acceptsTextures = var1;
        this.mustAcceptTextures = false;
    }

    public boolean hideAddress() {
        return this.hideAddress;
    }

    public void setHideAdress(boolean var1) {
        this.hideAddress = var1;
    }

    public static ServerListEntry fromNbt(NbtCompound var0) {
        ServerListEntry var1 = new ServerListEntry(var0.getString("name"), var0.getString("ip"));
        var1.hideAddress = var0.getBoolean("hideAddress");
        if (var0.contains("icon", 8)) {
            var1.setIcon(var0.getString("icon"));
        }

        if (var0.contains("acceptTextures", 99)) {
            var1.setAcceptsTextures(var0.getBoolean("acceptTextures"));
        }

        return var1;
    }

    public String getIcon() {
        return this.icon;
    }

    public void setIcon(String var1) {
        this.icon = var1;
    }
}

