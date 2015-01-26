package net.minecraft.world.storage;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldData;
import net.minecraft.world.chunk.storage.ChunkStorage;
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.storage.exception.SessionLockException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AlphaWorldStorage implements WorldStorage, PlayerDataStorage {
    private static final Logger LOGGER = LogManager.getLogger();
    private final File dir;
    private final File playerDataDir;
    private final File dataDir;
    private final long startTime = MinecraftServer.getTimeMillis();
    private final String name;

    public AlphaWorldStorage(File file, String string, boolean bl) {
        this.dir = new File(file, string);
        this.dir.mkdirs();
        this.playerDataDir = new File(this.dir, "playerdata");
        this.dataDir = new File(this.dir, "data");
        this.dataDir.mkdirs();
        this.name = string;
        if (bl) {
            this.playerDataDir.mkdirs();
        }

        this.writeSessionLock();
    }

    private void writeSessionLock() {
        try {
            File file = new File(this.dir, "session.lock");
            DataOutputStream dataOutputStream = new DataOutputStream(new FileOutputStream(file));

            try {
                dataOutputStream.writeLong(this.startTime);
            } finally {
                dataOutputStream.close();
            }
        } catch (IOException iOException) {
            iOException.printStackTrace();
            throw new RuntimeException("Failed to check session lock, aborting");
        }
    }

    @Override
    public File getDirectory() {
        return this.dir;
    }

    @Override
    public void checkSessionLock() throws SessionLockException {
        try {
            File file = new File(this.dir, "session.lock");
            DataInputStream dataInputStream = new DataInputStream(new FileInputStream(file));

            try {
                if (dataInputStream.readLong() != this.startTime) {
                    throw new SessionLockException("The save is being accessed from another location, aborting");
                }
            } finally {
                dataInputStream.close();
            }
        } catch (IOException iOException) {
            throw new SessionLockException("Failed to check session lock, aborting");
        }
    }

    @Override
    public ChunkStorage getChunkStorage(Dimension dimension) {
        throw new RuntimeException("Old Chunk Storage is no longer supported.");
    }

    @Override
    public WorldData loadData() {
        File file = new File(this.dir, "level.dat");
        if (file.exists()) {
            try {
                NbtCompound nbtCompound = NbtIo.readCompressed(new FileInputStream(file));
                NbtCompound nbtCompound2 = nbtCompound.getCompound("Data");
                return new WorldData(nbtCompound2);
            } catch (Exception exception) {
                exception.printStackTrace();
            }
        }

        file = new File(this.dir, "level.dat_old");
        if (file.exists()) {
            try {
                NbtCompound nbtCompound3 = NbtIo.readCompressed(new FileInputStream(file));
                NbtCompound nbtCompound4 = nbtCompound3.getCompound("Data");
                return new WorldData(nbtCompound4);
            } catch (Exception exception2) {
                exception2.printStackTrace();
            }
        }

        return null;
    }

    @Override
    public void saveData(WorldData worldData, NbtCompound nbtCompound) {
        NbtCompound nbtCompound2 = worldData.toNbt(nbtCompound);
        NbtCompound nbtCompound3 = new NbtCompound();
        nbtCompound3.put("Data", nbtCompound2);

        try {
            File file = new File(this.dir, "level.dat_new");
            File file2 = new File(this.dir, "level.dat_old");
            File file3 = new File(this.dir, "level.dat");
            NbtIo.writeCompressed(nbtCompound3, new FileOutputStream(file));
            if (file2.exists()) {
                file2.delete();
            }

            file3.renameTo(file2);
            if (file3.exists()) {
                file3.delete();
            }

            file.renameTo(file3);
            if (file.exists()) {
                file.delete();
            }
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    @Override
    public void saveData(WorldData worldData) {
        NbtCompound nbtCompound = worldData.toNbt();
        NbtCompound nbtCompound2 = new NbtCompound();
        nbtCompound2.put("Data", nbtCompound);

        try {
            File file = new File(this.dir, "level.dat_new");
            File file2 = new File(this.dir, "level.dat_old");
            File file3 = new File(this.dir, "level.dat");
            NbtIo.writeCompressed(nbtCompound2, new FileOutputStream(file));
            if (file2.exists()) {
                file2.delete();
            }

            file3.renameTo(file2);
            if (file3.exists()) {
                file3.delete();
            }

            file.renameTo(file3);
            if (file.exists()) {
                file.delete();
            }
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    @Override
    public void savePlayerData(PlayerEntity playerEntity) {
        try {
            NbtCompound nbtCompound = new NbtCompound();
            playerEntity.writeNbtWithoutId(nbtCompound);
            File file = new File(this.playerDataDir, playerEntity.getUuid().toString() + ".dat.tmp");
            File file2 = new File(this.playerDataDir, playerEntity.getUuid().toString() + ".dat");
            NbtIo.writeCompressed(nbtCompound, new FileOutputStream(file));
            if (file2.exists()) {
                file2.delete();
            }

            file.renameTo(file2);
        } catch (Exception exception) {
            LOGGER.warn("Failed to save player data for " + playerEntity.getName());
        }
    }

    @Override
    public NbtCompound loadPlayerData(PlayerEntity playerEntity) {
        NbtCompound nbtCompound = null;

        try {
            File file = new File(this.playerDataDir, playerEntity.getUuid().toString() + ".dat");
            if (file.exists() && file.isFile()) {
                nbtCompound = NbtIo.readCompressed(new FileInputStream(file));
            }
        } catch (Exception exception) {
            LOGGER.warn("Failed to load player data for " + playerEntity.getName());
        }

        if (nbtCompound != null) {
            playerEntity.readNbt(nbtCompound);
        }

        return nbtCompound;
    }

    @Override
    public PlayerDataStorage getPlayerDataStorage() {
        return this;
    }

    @Override
    public String[] getSavedPlayerIds() {
        String[] strings = this.playerDataDir.list();
        if (strings == null) {
            strings = new String[0];
        }

        for (int i = 0; i < strings.length; i++) {
            if (strings[i].endsWith(".dat")) {
                strings[i] = strings[i].substring(0, strings[i].length() - 4);
            }
        }

        return strings;
    }

    @Override
    public void forceSave() {
    }

    @Override
    public File getDataFile(String string) {
        return new File(this.dataDir, string + ".dat");
    }

    @Override
    public String getName() {
        return this.name;
    }
}

