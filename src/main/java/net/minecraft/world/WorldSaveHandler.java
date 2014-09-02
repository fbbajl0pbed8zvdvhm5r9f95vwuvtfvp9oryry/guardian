package net.minecraft.world;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.chunk.ChunkStorage;
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.level.LevelProperties;
import net.minecraft.world.level.storage.WorldSaveException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class WorldSaveHandler implements SaveHandler, PlayerDataHandler {
    private static final Logger LOGGER = LogManager.getLogger();
    private final File worldDir;
    private final File playerDataDir;
    private final File dataDir;
    private final long startTime = MinecraftServer.getTimeMillis();
    private final String worldName;

    public WorldSaveHandler(File var1, String var2, boolean var3) {
        this.worldDir = new File(var1, var2);
        this.worldDir.mkdirs();
        this.playerDataDir = new File(this.worldDir, "playerdata");
        this.dataDir = new File(this.worldDir, "data");
        this.dataDir.mkdirs();
        this.worldName = var2;
        if (var3) {
            this.playerDataDir.mkdirs();
        }

        this.writeSessionLock();
    }

    private void writeSessionLock() {
        try {
            File var1 = new File(this.worldDir, "session.lock");
            DataOutputStream var2 = new DataOutputStream(new FileOutputStream(var1));

            try {
                var2.writeLong(this.startTime);
            } finally {
                var2.close();
            }
        } catch (IOException var7) {
            var7.printStackTrace();
            throw new RuntimeException("Failed to check session lock, aborting");
        }
    }

    @Override
    public File getWorldFolder() {
        return this.worldDir;
    }

    @Override
    public void readSessionLock() {
        try {
            File var1 = new File(this.worldDir, "session.lock");
            DataInputStream var2 = new DataInputStream(new FileInputStream(var1));

            try {
                if (var2.readLong() != this.startTime) {
                    throw new WorldSaveException("The save is being accessed from another location, aborting");
                }
            } finally {
                var2.close();
            }
        } catch (IOException var7) {
            throw new WorldSaveException("Failed to check session lock, aborting");
        }
    }

    @Override
    public ChunkStorage getChunkWriter(Dimension var1) {
        throw new RuntimeException("Old Chunk Storage is no longer supported.");
    }

    @Override
    public LevelProperties getLevelProperties() {
        File var1 = new File(this.worldDir, "level.dat");
        if (var1.exists()) {
            try {
                NbtCompound var7 = NbtIo.readCompressed(new FileInputStream(var1));
                NbtCompound var8 = var7.getCompound("Data");
                return new LevelProperties(var8);
            } catch (Exception var5) {
                var5.printStackTrace();
            }
        }

        var1 = new File(this.worldDir, "level.dat_old");
        if (var1.exists()) {
            try {
                NbtCompound var2 = NbtIo.readCompressed(new FileInputStream(var1));
                NbtCompound var3 = var2.getCompound("Data");
                return new LevelProperties(var3);
            } catch (Exception var4) {
                var4.printStackTrace();
            }
        }

        return null;
    }

    @Override
    public void saveWorld(LevelProperties var1, NbtCompound var2) {
        NbtCompound var3 = var1.toNbt(var2);
        NbtCompound var4 = new NbtCompound();
        var4.put("Data", var3);

        try {
            File var5 = new File(this.worldDir, "level.dat_new");
            File var6 = new File(this.worldDir, "level.dat_old");
            File var7 = new File(this.worldDir, "level.dat");
            NbtIo.writeCompressed(var4, new FileOutputStream(var5));
            if (var6.exists()) {
                var6.delete();
            }

            var7.renameTo(var6);
            if (var7.exists()) {
                var7.delete();
            }

            var5.renameTo(var7);
            if (var5.exists()) {
                var5.delete();
            }
        } catch (Exception var8) {
            var8.printStackTrace();
        }
    }

    @Override
    public void saveWorld(LevelProperties var1) {
        NbtCompound var2 = var1.toNbt();
        NbtCompound var3 = new NbtCompound();
        var3.put("Data", var2);

        try {
            File var4 = new File(this.worldDir, "level.dat_new");
            File var5 = new File(this.worldDir, "level.dat_old");
            File var6 = new File(this.worldDir, "level.dat");
            NbtIo.writeCompressed(var3, new FileOutputStream(var4));
            if (var5.exists()) {
                var5.delete();
            }

            var6.renameTo(var5);
            if (var6.exists()) {
                var6.delete();
            }

            var4.renameTo(var6);
            if (var4.exists()) {
                var4.delete();
            }
        } catch (Exception var7) {
            var7.printStackTrace();
        }
    }

    @Override
    public void savePlayerData(PlayerEntity var1) {
        try {
            NbtCompound var2 = new NbtCompound();
            var1.writePlayerData(var2);
            File var3 = new File(this.playerDataDir, var1.getUuid().toString() + ".dat.tmp");
            File var4 = new File(this.playerDataDir, var1.getUuid().toString() + ".dat");
            NbtIo.writeCompressed(var2, new FileOutputStream(var3));
            if (var4.exists()) {
                var4.delete();
            }

            var3.renameTo(var4);
        } catch (Exception var5) {
            LOGGER.warn("Failed to save player data for " + var1.getTranslationKey());
        }
    }

    @Override
    public NbtCompound getPlayerData(PlayerEntity var1) {
        NbtCompound var2 = null;

        try {
            File var3 = new File(this.playerDataDir, var1.getUuid().toString() + ".dat");
            if (var3.exists() && var3.isFile()) {
                var2 = NbtIo.readCompressed(new FileInputStream(var3));
            }
        } catch (Exception var4) {
            LOGGER.warn("Failed to load player data for " + var1.getTranslationKey());
        }

        if (var2 != null) {
            var1.fromNbt(var2);
        }

        return var2;
    }

    @Override
    public PlayerDataHandler getInstance() {
        return this;
    }

    @Override
    public String[] getSavedPlayerIds() {
        String[] var1 = this.playerDataDir.list();
        if (var1 == null) {
            var1 = new String[0];
        }

        for (int var2 = 0; var2 < var1.length; var2++) {
            if (var1[var2].endsWith(".dat")) {
                var1[var2] = var1[var2].substring(0, var1[var2].length() - 4);
            }
        }

        return var1;
    }

    @Override
    public void clear() {
    }

    @Override
    public File getDataFile(String var1) {
        return new File(this.dataDir, var1 + ".dat");
    }

    @Override
    public String getWorldName() {
        return this.worldName;
    }
}

