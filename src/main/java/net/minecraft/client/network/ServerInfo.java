package net.minecraft.client.network;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;

@Environment(EnvType.CLIENT)
public class ServerInfo {
    public String name;
    public String address;
    public String playerCountLabel;
    public String label;
    public long ping;
    public int protocolVersion = 4;
    public String version = "13w48a";
    public boolean online;
    public String playerListSummary;
    private boolean askForResourcePack = true;
    private boolean acceptedResourcePack;
    private boolean hideAddress;
    private String icon;

    public ServerInfo(String var1, String var2) {
        this.name = var1;
        this.address = var2;
    }

    public NbtCompound serialize() {
        NbtCompound var1 = new NbtCompound();
        var1.putString("name", this.name);
        var1.putString("ip", this.address);
        var1.putBoolean("hideAddress", this.hideAddress);
        if (this.icon != null) {
            var1.putString("icon", this.icon);
        }

        if (!this.askForResourcePack) {
            var1.putBoolean("acceptTextures", this.acceptedResourcePack);
        }

        return var1;
    }

    public boolean acceptedResourcePack() {
        return this.acceptedResourcePack;
    }

    public boolean shouldAskForResourcePack() {
        return this.askForResourcePack;
    }

    public void setResourcePackChoice(boolean var1) {
        this.acceptedResourcePack = var1;
        this.askForResourcePack = false;
    }

    public boolean shouldHideAddress() {
        return this.hideAddress;
    }

    public void setHideAddress(boolean var1) {
        this.hideAddress = var1;
    }

    public static ServerInfo deserialize(NbtCompound var0) {
        ServerInfo var1 = new ServerInfo(var0.getString("name"), var0.getString("ip"));
        var1.hideAddress = var0.getBoolean("hideAddress");
        if (var0.contains("icon", 8)) {
            var1.setIcon(var0.getString("icon"));
        }

        if (var0.contains("acceptTextures", 99)) {
            var1.setResourcePackChoice(var0.getBoolean("acceptTextures"));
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

