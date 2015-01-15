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
    public int protocol = 47;
    public String version = "1.8.2-pre2";
    public boolean loaded;
    public String onlinePlayers;
    private ServerListEntry__ResourcePackStatus resourcePackStatus = ServerListEntry__ResourcePackStatus.PROMPT;
    private String icon;
    private boolean local;

    public ServerListEntry(String var1, String var2, boolean var3) {
        this.name = var1;
        this.ip = var2;
        this.local = var3;
    }

    public NbtCompound toNbt() {
        NbtCompound var1 = new NbtCompound();
        var1.putString("name", this.name);
        var1.putString("ip", this.ip);
        if (this.icon != null) {
            var1.putString("icon", this.icon);
        }

        if (this.resourcePackStatus == ServerListEntry__ResourcePackStatus.ENABLED) {
            var1.putBoolean("acceptTextures", true);
        } else if (this.resourcePackStatus == ServerListEntry__ResourcePackStatus.DISABLED) {
            var1.putBoolean("acceptTextures", false);
        }

        return var1;
    }

    public ServerListEntry__ResourcePackStatus getResourcePackStatus() {
        return this.resourcePackStatus;
    }

    public void setResourcePackStatus(ServerListEntry__ResourcePackStatus var1) {
        this.resourcePackStatus = var1;
    }

    public static ServerListEntry fromNbt(NbtCompound var0) {
        ServerListEntry var1 = new ServerListEntry(var0.getString("name"), var0.getString("ip"), false);
        if (var0.contains("icon", 8)) {
            var1.setIcon(var0.getString("icon"));
        }

        if (var0.contains("acceptTextures", 1)) {
            if (var0.getBoolean("acceptTextures")) {
                var1.setResourcePackStatus(ServerListEntry__ResourcePackStatus.ENABLED);
            } else {
                var1.setResourcePackStatus(ServerListEntry__ResourcePackStatus.DISABLED);
            }
        } else {
            var1.setResourcePackStatus(ServerListEntry__ResourcePackStatus.PROMPT);
        }

        return var1;
    }

    public String getIcon() {
        return this.icon;
    }

    public void setIcon(String var1) {
        this.icon = var1;
    }

    public boolean isLocal() {
        return this.local;
    }

    public void set(ServerListEntry var1) {
        this.ip = var1.ip;
        this.name = var1.name;
        this.setResourcePackStatus(var1.getResourcePackStatus());
        this.icon = var1.icon;
        this.local = var1.local;
    }
}

