package net.minecraft.client.multiplayer;

import com.google.common.collect.Lists;
import java.io.File;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ServerList {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Minecraft minecraft;
    private final List<ServerData> serverList = Lists.newArrayList();

    public ServerList(Minecraft minecraft) {
        this.minecraft = minecraft;
        this.load();
    }

    /**
     * Loads a list of servers from servers.dat, by running ServerData.getServerDataFromNBTCompound on each NBT compound found in the "servers" tag list.
     */
    public void load() {
        try {
            this.serverList.clear();
            CompoundTag compoundTag = NbtIo.read(new File(this.minecraft.gameDirectory, "servers.dat"));
            if (compoundTag == null) {
                return;
            }

            ListTag listTag = compoundTag.getList("servers", 10);

            for (int i = 0; i < listTag.size(); i++) {
                this.serverList.add(ServerData.read(listTag.getCompound(i)));
            }
        } catch (Exception exception) {
            LOGGER.error("Couldn't load server list", exception);
        }
    }

    /**
     * Runs getNBTCompound on each ServerData instance, puts everything into a "servers" NBT list and writes it to servers.dat.
     */
    public void save() {
        try {
            ListTag listTag = new ListTag();

            for (ServerData serverData : this.serverList) {
                listTag.add(serverData.write());
            }

            CompoundTag compoundTag = new CompoundTag();
            compoundTag.put("servers", listTag);
            File file = File.createTempFile("servers", ".dat", this.minecraft.gameDirectory);
            NbtIo.write(compoundTag, file);
            File file2 = new File(this.minecraft.gameDirectory, "servers.dat_old");
            File file3 = new File(this.minecraft.gameDirectory, "servers.dat");
            Util.safeReplaceFile(file3, file, file2);
        } catch (Exception exception) {
            LOGGER.error("Couldn't save server list", exception);
        }
    }

    /**
     * Gets the ServerData instance stored for the given index in the list.
     */
    public ServerData get(int index) {
        return this.serverList.get(index);
    }

    public void remove(ServerData serverData) {
        this.serverList.remove(serverData);
    }

    /**
     * Adds the given ServerData instance to the list.
     */
    public void add(ServerData server) {
        this.serverList.add(server);
    }

    /**
     * Counts the number of ServerData instances in the list.
     */
    public int size() {
        return this.serverList.size();
    }

    /**
     * Takes two list indexes, and swaps their order around.
     */
    public void swap(int pos1, int pos2) {
        ServerData serverData = this.get(pos1);
        this.serverList.set(pos1, this.get(pos2));
        this.serverList.set(pos2, serverData);
        this.save();
    }

    public void replace(int index, ServerData server) {
        this.serverList.set(index, server);
    }

    public static void saveSingleServer(ServerData server) {
        ServerList serverList = new ServerList(Minecraft.getInstance());
        serverList.load();

        for (int i = 0; i < serverList.size(); i++) {
            ServerData serverData = serverList.get(i);
            if (serverData.name.equals(server.name) && serverData.ip.equals(server.ip)) {
                serverList.replace(i, server);
                break;
            }
        }

        serverList.save();
    }
}

