package net.minecraft.world.storage;

import com.google.common.collect.Maps;
import com.mojang.datafixers.DataFixer;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.PushbackInputStream;
import java.util.Map;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.unmapped.C_49339849;
import net.minecraft.world.saveddata.SavedData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SavedDataStorage {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Map<String, SavedData> savedDataById = Maps.newHashMap();
    private final DataFixer f_29029460;
    private final File f_49889446;

    public SavedDataStorage(File file, DataFixer dataFixer) {
        this.f_29029460 = dataFixer;
        this.f_49889446 = file;
    }

    private File m_89068753(String string) {
        return new File(this.f_49889446, string + ".dat");
    }

    public <T extends SavedData> T m_34885892(Supplier<T> supplier, String string) {
        T savedData = this.m_08516238(supplier, string);
        if (savedData != null) {
            return savedData;
        }

        T savedData2 = (T)supplier.get();
        this.set(savedData2);
        return savedData2;
    }

    @Nullable
    public <T extends SavedData> T m_08516238(Supplier<T> supplier, String string) {
        SavedData savedData = this.savedDataById.get(string);
        if (savedData == null && !this.savedDataById.containsKey(string)) {
            savedData = this.load(supplier, string);
            this.savedDataById.put(string, savedData);
        }

        return (T)savedData;
    }

    @Nullable
    private <T extends SavedData> T load(Supplier<T> supplier, String string) {
        try {
            File file = this.m_89068753(string);
            if (file.exists()) {
                T savedData = (T)supplier.get();
                NbtCompound nbtCompound = this.m_42778332(string, SharedConstants.m_66841122().getWorldVersion());
                savedData.readNbt(nbtCompound.getCompound("data"));
                return savedData;
            }
        } catch (Exception exception) {
            LOGGER.error("Error loading saved data: {}", string, exception);
        }

        return null;
    }

    public void set(SavedData savedData) {
        this.savedDataById.put(savedData.getId(), savedData);
    }

    public NbtCompound m_42778332(String string, int i) throws IOException {
        File file = this.m_89068753(string);

        try (PushbackInputStream pushbackInputStream = new PushbackInputStream(new FileInputStream(file), 2)) {
            NbtCompound nbtCompound;
            if (this.m_10729850(pushbackInputStream)) {
                nbtCompound = NbtIo.readCompressed(pushbackInputStream);
            } else {
                try (DataInputStream dataInputStream = new DataInputStream(pushbackInputStream)) {
                    nbtCompound = NbtIo.read(dataInputStream);
                }
            }

            int j = nbtCompound.contains("DataVersion", 99) ? nbtCompound.getInt("DataVersion") : 1343;
            return NbtUtils.fix(this.f_29029460, C_49339849.SAVED_DATA, nbtCompound, j, i);
        }
    }

    private boolean m_10729850(PushbackInputStream pushbackInputStream) throws IOException {
        byte[] bs = new byte[2];
        boolean bl = false;
        int i = pushbackInputStream.read(bs, 0, 2);
        if (i == 2) {
            int j = (bs[1] & 255) << 8 | bs[0] & 255;
            if (j == 35615) {
                bl = true;
            }
        }

        if (i != 0) {
            pushbackInputStream.unread(bs, 0, i);
        }

        return bl;
    }

    public void save() {
        for (SavedData savedData : this.savedDataById.values()) {
            if (savedData != null) {
                savedData.m_05088539(this.m_89068753(savedData.getId()));
            }
        }
    }
}

