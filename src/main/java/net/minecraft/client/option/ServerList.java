package net.minecraft.client.option;

import com.google.common.collect.Lists;
import java.io.File;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ServerList {
    private static final Logger LOGGER = LogManager.getLogger();
    private final MinecraftClient client;
    private final List servers = Lists.newArrayList();

    public ServerList(MinecraftClient var1) {
        this.client = var1;
        this.loadFile();
    }

    public void loadFile() {
        try {
            this.servers.clear();
            NbtCompound var1 = NbtIo.read(new File(this.client.runDirectory, "servers.dat"));
            if (var1 == null) {
                return;
            }

            NbtList var2 = var1.getList("servers", 10);

            for (int var3 = 0; var3 < var2.size(); var3++) {
                this.servers.add(ServerInfo.deserialize(var2.getCompound(var3)));
            }
        } catch (Exception var4) {
            LOGGER.error("Couldn't load server list", var4);
        }
    }

    public void saveFile() {
        try {
            NbtList var1 = new NbtList();

            for (ServerInfo var3 : this.servers) {
                var1.add(var3.serialize());
            }

            NbtCompound var5 = new NbtCompound();
            var5.put("servers", var1);
            NbtIo.safeWrite(var5, new File(this.client.runDirectory, "servers.dat"));
        } catch (Exception var4) {
            LOGGER.error("Couldn't save server list", var4);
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

    public void set(int var1, ServerInfo var2) {
        this.servers.set(var1, var2);
    }

    public static void updateServerListEntry(ServerInfo var0) {
        ServerList var1 = new ServerList(MinecraftClient.getInstance());
        var1.loadFile();

        for (int var2 = 0; var2 < var1.size(); var2++) {
            ServerInfo var3 = var1.get(var2);
            if (var3.name.equals(var0.name) && var3.address.equals(var0.address)) {
                var1.set(var2, var0);
                break;
            }
        }

        var1.saveFile();
    }
}

