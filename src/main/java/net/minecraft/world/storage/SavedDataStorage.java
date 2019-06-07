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
import net.minecraft.unmapped.C_2536913;
import net.minecraft.world.saveddata.SavedData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SavedDataStorage {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Map<String, SavedData> savedDataById = Maps.newHashMap();
    private final DataFixer f_2452016;
    private final File f_7191433;

    public SavedDataStorage(File file, DataFixer dataFixer) {
        this.f_2452016 = dataFixer;
        this.f_7191433 = file;
    }

    private File m_1231528(String string) {
        return new File(this.f_7191433, string + ".dat");
    }

    public <T extends SavedData> T m_1589302(Supplier<T> supplier, String string) {
        T savedData = this.m_6380209(supplier, string);
        if (savedData != null) {
            return savedData;
        }

        T savedData2 = (T)supplier.get();
        this.set(savedData2);
        return savedData2;
    }

    @Nullable
    public <T extends SavedData> T m_6380209(Supplier<T> supplier, String string) {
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
            File file = this.m_1231528(string);
            if (file.exists()) {
                T savedData = (T)supplier.get();
                NbtCompound nbtCompound = this.m_4160699(string, SharedConstants.m_0171173().getWorldVersion());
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

    public NbtCompound m_4160699(String string, int i) throws IOException {
        File file = this.m_1231528(string);

        try (PushbackInputStream pushbackInputStream = new PushbackInputStream(new FileInputStream(file), 2)) {
            NbtCompound nbtCompound;
            if (this.m_3073452(pushbackInputStream)) {
                nbtCompound = NbtIo.readCompressed(pushbackInputStream);
            } else {
                try (DataInputStream dataInputStream = new DataInputStream(pushbackInputStream)) {
                    nbtCompound = NbtIo.read(dataInputStream);
                }
            }

            int j = nbtCompound.contains("DataVersion", 99) ? nbtCompound.getInt("DataVersion") : 1343;
            return NbtUtils.fix(this.f_2452016, C_2536913.f_9462061, nbtCompound, j, i);
        }
    }

    private boolean m_3073452(PushbackInputStream pushbackInputStream) throws IOException {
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
                savedData.m_4016669(this.m_1231528(savedData.getId()));
            }
        }
    }
}

