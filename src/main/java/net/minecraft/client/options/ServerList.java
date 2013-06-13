package net.minecraft.client.options;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtList;

@Environment(EnvType.CLIENT)
public class ServerList {
    private final Minecraft minecraft;
    private final List entries = new ArrayList();

    public ServerList(Minecraft var1) {
        this.minecraft = var1;
        this.load();
    }

    public void load() {
        try {
            this.entries.clear();
            NbtCompound var1 = NbtIo.read(new File(this.minecraft.gameDir, "servers.dat"));
            if (var1 == null) {
                return;
            }

            NbtList var2 = var1.getList("servers");

            for (int var3 = 0; var3 < var2.size(); var3++) {
                this.entries.add(ServerListEntry.fromNbt((NbtCompound)var2.get(var3)));
            }
        } catch (Exception var4) {
            var4.printStackTrace();
        }
    }

    public void save() {
        try {
            NbtList var1 = new NbtList();

            for (ServerListEntry var3 : this.entries) {
                var1.addElement(var3.toNbt());
            }

            NbtCompound var5 = new NbtCompound();
            var5.put("servers", var1);
            NbtIo.writeSafely(var5, new File(this.minecraft.gameDir, "servers.dat"));
        } catch (Exception var4) {
            var4.printStackTrace();
        }
    }

    public ServerListEntry get(int var1) {
        return (ServerListEntry)this.entries.get(var1);
    }

    public void remove(int var1) {
        this.entries.remove(var1);
    }

    public void add(ServerListEntry var1) {
        this.entries.add(var1);
    }

    public int size() {
        return this.entries.size();
    }

    public void swap(int var1, int var2) {
        ServerListEntry var3 = this.get(var1);
        this.entries.set(var1, this.get(var2));
        this.entries.set(var2, var3);
        this.save();
    }
}

