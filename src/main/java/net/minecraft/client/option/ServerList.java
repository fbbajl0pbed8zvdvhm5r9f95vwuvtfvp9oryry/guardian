package net.minecraft.client.option;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtList;

@Environment(EnvType.CLIENT)
public class ServerList {
    private final Minecraft field_1694;
    private final List servers = new ArrayList();

    public ServerList(Minecraft var1) {
        this.field_1694 = var1;
        this.loadFile();
    }

    public void loadFile() {
        try {
            NbtCompound var1 = NbtIo.method_1349(new File(this.field_1694.runDirectory, "servers.dat"));
            NbtList var2 = var1.getList("servers");
            this.servers.clear();

            for (int var3 = 0; var3 < var2.size(); var3++) {
                this.servers.add(ServerInfo.method_1269((NbtCompound)var2.getItem(var3)));
            }
        } catch (Exception var4) {
            var4.printStackTrace();
        }
    }

    public void saveFile() {
        try {
            NbtList var1 = new NbtList();

            for (ServerInfo var3 : this.servers) {
                var1.addItem(var3.serialize());
            }

            NbtCompound var5 = new NbtCompound();
            var5.put("servers", var1);
            NbtIo.safeWrite(var5, new File(this.field_1694.runDirectory, "servers.dat"));
        } catch (Exception var4) {
            var4.printStackTrace();
        }
    }

    public ServerInfo get(int var1) {
        return (ServerInfo)this.servers.get(var1);
    }

    public void remove(int var1) {
        this.servers.remove(var1);
    }

    public void add(ServerInfo var1) {
        this.servers.add(var1);
    }

    public int size() {
        return this.servers.size();
    }

    public void swapEntries(int var1, int var2) {
        ServerInfo var3 = this.get(var1);
        this.servers.set(var1, this.get(var2));
        this.servers.set(var2, var3);
        this.saveFile();
    }

    public void method_1276(int var1, ServerInfo var2) {
        this.servers.set(var1, var2);
    }

    public static void method_1280(ServerInfo var0) {
        ServerList var1 = new ServerList(Minecraft.getMinecraft());
        var1.loadFile();

        for (int var2 = 0; var2 < var1.size(); var2++) {
            ServerInfo var3 = var1.get(var2);
            if (var3.name.equals(var0.name) && var3.address.equals(var0.address)) {
                var1.method_1276(var2, var0);
                break;
            }
        }

        var1.saveFile();
    }
}

