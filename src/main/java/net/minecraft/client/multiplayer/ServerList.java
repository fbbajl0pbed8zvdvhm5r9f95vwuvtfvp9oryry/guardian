package net.minecraft.client.multiplayer;

import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import java.io.File;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.util.thread.ProcessorMailbox;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class ServerList {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ProcessorMailbox<Runnable> IO_MAILBOX = ProcessorMailbox.create(Util.backgroundExecutor(), "server-list-io");
    private static final int MAX_HIDDEN_SERVERS = 16;
    private final Minecraft minecraft;
    private final List<ServerData> serverList = Lists.newArrayList();
    private final List<ServerData> hiddenServerList = Lists.newArrayList();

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
            this.hiddenServerList.clear();
            CompoundTag compoundTag = NbtIo.read(new File(this.minecraft.gameDirectory, "servers.dat"));
            if (compoundTag == null) {
                return;
            }

            ListTag listTag = compoundTag.getList("servers", 10);

            for (int i = 0; i < listTag.size(); i++) {
                CompoundTag compoundTag2 = listTag.getCompound(i);
                ServerData serverData = ServerData.read(compoundTag2);
                if (compoundTag2.getBoolean("hidden")) {
                    this.hiddenServerList.add(serverData);
                } else {
                    this.serverList.add(serverData);
                }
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
                CompoundTag compoundTag = serverData.write();
                compoundTag.putBoolean("hidden", false);
                listTag.add(compoundTag);
            }

            for (ServerData serverData2 : this.hiddenServerList) {
                CompoundTag compoundTag2 = serverData2.write();
                compoundTag2.putBoolean("hidden", true);
                listTag.add(compoundTag2);
            }

            CompoundTag compoundTag3 = new CompoundTag();
            compoundTag3.put("servers", listTag);
            File file = File.createTempFile("servers", ".dat", this.minecraft.gameDirectory);
            NbtIo.write(compoundTag3, file);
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

    @Nullable
    public ServerData get(String string) {
        for (ServerData serverData : this.serverList) {
            if (serverData.ip.equals(string)) {
                return serverData;
            }
        }

        for (ServerData serverData2 : this.hiddenServerList) {
            if (serverData2.ip.equals(string)) {
                return serverData2;
            }
        }

        return null;
    }

    @Nullable
    public ServerData unhide(String string) {
        for (int i = 0; i < this.hiddenServerList.size(); i++) {
            ServerData serverData = this.hiddenServerList.get(i);
            if (serverData.ip.equals(string)) {
                this.hiddenServerList.remove(i);
                this.serverList.add(serverData);
                return serverData;
            }
        }

        return null;
    }

    public void remove(ServerData serverData) {
        if (!this.serverList.remove(serverData)) {
            this.hiddenServerList.remove(serverData);
        }
    }

    public void add(ServerData server, boolean hidden) {
        if (hidden) {
            this.hiddenServerList.add(0, server);

            while (this.hiddenServerList.size() > 16) {
                this.hiddenServerList.remove(this.hiddenServerList.size() - 1);
            }
        } else {
            this.serverList.add(server);
        }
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

    private static boolean set(ServerData serverData, List<ServerData> list) {
        for (int i = 0; i < list.size(); i++) {
            ServerData serverData2 = list.get(i);
            if (serverData2.name.equals(serverData.name) && serverData2.ip.equals(serverData.ip)) {
                list.set(i, serverData);
                return true;
            }
        }

        return false;
    }

    public static void saveSingleServer(ServerData server) {
        IO_MAILBOX.tell(() -> {
            ServerList serverList = new ServerList(Minecraft.getInstance());
            serverList.load();
            if (!set(server, serverList.serverList)) {
                set(server, serverList.hiddenServerList);
            }

            serverList.save();
        });
    }
}

