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
    public int protocolVersion = 51;
    public String version = "1.4.7";
    public boolean online = false;
    private boolean field_1692 = true;
    private boolean field_1693 = false;
    private boolean local = false;

    public ServerInfo(String var1, String var2) {
        this.name = var1;
        this.address = var2;
    }

    public NbtCompound serialize() {
        NbtCompound var1 = new NbtCompound();
        var1.putString("name", this.name);
        var1.putString("ip", this.address);
        var1.putBoolean("hideAddress", this.local);
        if (!this.field_1692) {
            var1.putBoolean("acceptTextures", this.field_1693);
        }

        return var1;
    }

    public boolean method_1271() {
        return this.field_1693;
    }

    public boolean method_1272() {
        return this.field_1692;
    }

    public void method_1270(boolean var1) {
        this.field_1693 = var1;
        this.field_1692 = false;
    }

    public boolean isLocal() {
        return this.local;
    }

    public void method_4280(boolean var1) {
        this.local = var1;
    }

    public static ServerInfo method_1269(NbtCompound var0) {
        ServerInfo var1 = new ServerInfo(var0.getString("name"), var0.getString("ip"));
        var1.local = var0.getBoolean("hideAddress");
        if (var0.contains("acceptTextures")) {
            var1.method_1270(var0.getBoolean("acceptTextures"));
        }

        return var1;
    }
}

