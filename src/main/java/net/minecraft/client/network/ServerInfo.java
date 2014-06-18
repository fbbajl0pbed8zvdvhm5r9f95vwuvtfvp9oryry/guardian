package net.minecraft.client.network;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.multiplayer.ServerResourcePackMode;
import net.minecraft.nbt.NbtCompound;

@Environment(EnvType.CLIENT)
public class ServerInfo {
    public String name;
    public String address;
    public String playerCountLabel;
    public String label;
    public long ping;
    public int protocolVersion = 5;
    public String version = "1.7.10-pre4";
    public boolean online;
    public String playerListSummary;
    private ServerResourcePackMode field_7927 = ServerResourcePackMode.PROMPT;
    private String icon;
    private boolean local;

    public ServerInfo(String var1, String var2) {
        this.name = var1;
        this.address = var2;
    }

    public ServerInfo(String var1, String var2, boolean var3) {
        this(var1, var2);
        this.local = var3;
    }

    public NbtCompound serialize() {
        NbtCompound var1 = new NbtCompound();
        var1.putString("name", this.name);
        var1.putString("ip", this.address);
        if (this.icon != null) {
            var1.putString("icon", this.icon);
        }

        if (this.field_7927 == ServerResourcePackMode.ENABLED) {
            var1.putBoolean("acceptTextures", true);
        } else if (this.field_7927 == ServerResourcePackMode.DISABLED) {
            var1.putBoolean("acceptTextures", false);
        }

        return var1;
    }

    public ServerResourcePackMode method_6849() {
        return this.field_7927;
    }

    public void method_6846(ServerResourcePackMode var1) {
        this.field_7927 = var1;
    }

    public static ServerInfo deserialize(NbtCompound var0) {
        ServerInfo var1 = new ServerInfo(var0.getString("name"), var0.getString("ip"));
        if (var0.contains("icon", 8)) {
            var1.setIcon(var0.getString("icon"));
        }

        if (var0.contains("acceptTextures", 1)) {
            if (var0.getBoolean("acceptTextures")) {
                var1.method_6846(ServerResourcePackMode.ENABLED);
            } else {
                var1.method_6846(ServerResourcePackMode.DISABLED);
            }
        } else {
            var1.method_6846(ServerResourcePackMode.PROMPT);
        }

        return var1;
    }

    public String getIcon() {
        return this.icon;
    }

    public void setIcon(String var1) {
        this.icon = var1;
    }

    public void copyFrom(ServerInfo var1) {
        this.address = var1.address;
        this.name = var1.name;
        this.method_6846(var1.method_6849());
        this.icon = var1.icon;
    }

    public boolean isLocal() {
        return this.local;
    }
}

