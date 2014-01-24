package net.minecraft.client.options;

import com.google.common.collect.Lists;
import java.io.File;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ServerList {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Minecraft minecraft;
    private final List entries = Lists.newArrayList();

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

            NbtList var2 = var1.getList("servers", 10);

            for (int var3 = 0; var3 < var2.size(); var3++) {
                this.entries.add(ServerListEntry.fromNbt(var2.getCompound(var3)));
            }
        } catch (Exception var4) {
            LOGGER.error("Couldn't load server list", var4);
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
            LOGGER.error("Couldn't save server list", var4);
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

    public void set(int var1, ServerListEntry var2) {
        this.entries.set(var1, var2);
    }

    public static void update(ServerListEntry var0) {
        ServerList var1 = new ServerList(Minecraft.getInstance());
        var1.load();

        for (int var2 = 0; var2 < var1.size(); var2++) {
            ServerListEntry var3 = var1.get(var2);
            if (var3.name.equals(var0.name) && var3.ip.equals(var0.ip)) {
                var1.set(var2, var0);
                break;
            }
        }

        var1.save();
    }
}

