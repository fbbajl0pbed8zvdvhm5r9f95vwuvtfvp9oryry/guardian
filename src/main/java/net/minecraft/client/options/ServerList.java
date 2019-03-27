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
    private final List<ServerListEntry> entries = Lists.newArrayList();

    public ServerList(Minecraft minecraft) {
        this.minecraft = minecraft;
        this.load();
    }

    public void load() {
        try {
            this.entries.clear();
            NbtCompound nbtCompound = NbtIo.read(new File(this.minecraft.gameDir, "servers.dat"));
            if (nbtCompound == null) {
                return;
            }

            NbtList nbtList = nbtCompound.getList("servers", 10);

            for (int i = 0; i < nbtList.size(); i++) {
                this.entries.add(ServerListEntry.fromNbt(nbtList.getCompound(i)));
            }
        } catch (Exception exception) {
            LOGGER.error("Couldn't load server list", exception);
        }
    }

    public void save() {
        try {
            NbtList nbtList = new NbtList();

            for (ServerListEntry serverListEntry : this.entries) {
                nbtList.add(serverListEntry.toNbt());
            }

            NbtCompound nbtCompound = new NbtCompound();
            nbtCompound.put("servers", nbtList);
            NbtIo.writeSafely(nbtCompound, new File(this.minecraft.gameDir, "servers.dat"));
        } catch (Exception exception) {
            LOGGER.error("Couldn't save server list", exception);
        }
    }

    public ServerListEntry get(int i) {
        return this.entries.get(i);
    }

    public void remove(ServerListEntry serverListEntry) {
        this.entries.remove(serverListEntry);
    }

    public void add(ServerListEntry serverListEntry) {
        this.entries.add(serverListEntry);
    }

    public int size() {
        return this.entries.size();
    }

    public void swap(int i, int j) {
        ServerListEntry serverListEntry = this.get(i);
        this.entries.set(i, this.get(j));
        this.entries.set(j, serverListEntry);
        this.save();
    }

    public void set(int i, ServerListEntry serverListEntry) {
        this.entries.set(i, serverListEntry);
    }

    public static void update(ServerListEntry serverListEntry) {
        ServerList serverList = new ServerList(Minecraft.getInstance());
        serverList.load();

        for (int i = 0; i < serverList.size(); i++) {
            ServerListEntry serverListEntry2 = serverList.get(i);
            if (serverListEntry2.name.equals(serverListEntry.name) && serverListEntry2.ip.equals(serverListEntry.ip)) {
                serverList.set(i, serverListEntry);
                break;
            }
        }

        serverList.save();
    }
}

