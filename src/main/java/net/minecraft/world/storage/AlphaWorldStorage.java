package net.minecraft.world.storage;

import com.mojang.datafixers.DataFixTypes;
import com.mojang.datafixers.DataFixer;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import javax.annotation.Nullable;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Utils;
import net.minecraft.world.WorldData;
import net.minecraft.world.gen.structure.template.StructureManager;
import net.minecraft.world.storage.exception.SessionLockException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AlphaWorldStorage implements PlayerDataStorage {
    private static final Logger LOGGER = LogManager.getLogger();
    private final File dir;
    private final File playerDataDir;
    private final long startTime = Utils.getTimeMillis();
    private final String name;
    private final StructureManager structureManager;
    protected final DataFixer datafixer;

    public AlphaWorldStorage(File file, String string, @Nullable MinecraftServer minecraftServer, DataFixer dataFixer) {
        this.datafixer = dataFixer;
        this.dir = new File(file, string);
        this.dir.mkdirs();
        this.playerDataDir = new File(this.dir, "playerdata");
        this.name = string;
        if (minecraftServer != null) {
            this.playerDataDir.mkdirs();
            this.structureManager = new StructureManager(minecraftServer, this.dir, dataFixer);
        } else {
            this.structureManager = null;
        }

        this.writeSessionLock();
    }

    public void m_92317641(WorldData worldData, @Nullable NbtCompound nbtCompound) {
        worldData.setVersion(19133);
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

    public File m_52081685() {
        return this.dir;
    }

    public void m_34534721() throws SessionLockException {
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

    @Nullable
    public WorldData m_16306786() {
        File file = new File(this.dir, "level.dat");
        if (file.exists()) {
            WorldData worldData = WorldStorageSource.m_08031801(file, this.datafixer);
            if (worldData != null) {
                return worldData;
            }
        }

        file = new File(this.dir, "level.dat_old");
        return file.exists() ? WorldStorageSource.m_08031801(file, this.datafixer) : null;
    }

    public void m_22438379(WorldData worldData) {
        this.m_92317641(worldData, null);
    }

    @Override
    public void savePlayerData(PlayerEntity playerEntity) {
        try {
            NbtCompound nbtCompound = playerEntity.writeNbtWithoutId(new NbtCompound());
            File file = new File(this.playerDataDir, playerEntity.getUuidString() + ".dat.tmp");
            File file2 = new File(this.playerDataDir, playerEntity.getUuidString() + ".dat");
            NbtIo.writeCompressed(nbtCompound, new FileOutputStream(file));
            if (file2.exists()) {
                file2.delete();
            }

            file.renameTo(file2);
        } catch (Exception exception) {
            LOGGER.warn("Failed to save player data for {}", playerEntity.getName().getString());
        }
    }

    @Nullable
    @Override
    public NbtCompound loadPlayerData(PlayerEntity playerEntity) {
        NbtCompound nbtCompound = null;

        try {
            File file = new File(this.playerDataDir, playerEntity.getUuidString() + ".dat");
            if (file.exists() && file.isFile()) {
                nbtCompound = NbtIo.readCompressed(new FileInputStream(file));
            }
        } catch (Exception exception) {
            LOGGER.warn("Failed to load player data for {}", playerEntity.getName().getString());
        }

        if (nbtCompound != null) {
            int i = nbtCompound.contains("DataVersion", 3) ? nbtCompound.getInt("DataVersion") : -1;
            playerEntity.readNbt(NbtUtils.fix(this.datafixer, DataFixTypes.PLAYER, nbtCompound, i));
        }

        return nbtCompound;
    }

    public String[] m_96794794() {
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

    public StructureManager m_86365275() {
        return this.structureManager;
    }

    public DataFixer m_09353902() {
        return this.datafixer;
    }
}

