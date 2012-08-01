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
    public boolean loaded = false;
    private boolean mustAcceptTextures = true;
    private boolean acceptsTextures = false;

    public ServerListEntry(String var1, String var2) {
        this.name = var1;
        this.ip = var2;
    }

    public NbtCompound toNbt() {
        NbtCompound var1 = new NbtCompound();
        var1.putString("name", this.name);
        var1.putString("ip", this.ip);
        if (!this.mustAcceptTextures) {
            var1.putBoolean("acceptTextures", this.acceptsTextures);
        }

        return var1;
    }

    public boolean acceptsTextures() {
        return this.acceptsTextures;
    }

    public boolean mustAcceptTextures() {
        return this.mustAcceptTextures;
    }

    public void setAcceptsTextures(boolean var1) {
        this.acceptsTextures = var1;
        this.mustAcceptTextures = false;
    }

    public static ServerListEntry fromNbt(NbtCompound var0) {
        ServerListEntry var1 = new ServerListEntry(var0.getString("name"), var0.getString("ip"));
        if (var0.contains("acceptTextures")) {
            var1.setAcceptsTextures(var0.getBoolean("acceptTextures"));
        }

        return var1;
    }
}

