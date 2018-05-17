package net.minecraft.client;

import java.io.File;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.References;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class HotbarManager {
    private static final Logger LOGGER = LogManager.getLogger();
    private final File file;
    private final DataFixerUpper dataFixer;
    private final Hotbar[] hotbars = new Hotbar[9];
    private boolean loaded;

    public HotbarManager(File file, DataFixerUpper dataFixerUpper) {
        this.file = new File(file, "hotbar.nbt");
        this.dataFixer = dataFixerUpper;

        for (int i = 0; i < 9; i++) {
            this.hotbars[i] = new Hotbar();
        }
    }

    private void load() {
        try {
            NbtCompound nbtCompound = NbtIo.read(this.file);
            if (nbtCompound == null) {
                return;
            }

            if (!nbtCompound.contains("DataVersion", 99)) {
                nbtCompound.putInt("DataVersion", 1343);
            }

            nbtCompound = this.dataFixer.m_4743218(References.f_7743046, nbtCompound);

            for (int i = 0; i < 9; i++) {
                this.hotbars[i].readNbt(nbtCompound.getList(String.valueOf(i), 10));
            }
        } catch (Exception exception) {
            LOGGER.error("Failed to load creative mode options", exception);
        }
    }

    public void save() {
        try {
            NbtCompound nbtCompound = new NbtCompound();
            nbtCompound.putInt("DataVersion", 1493);

            for (int i = 0; i < 9; i++) {
                nbtCompound.put(String.valueOf(i), this.get(i).toNbt());
            }

            NbtIo.write(nbtCompound, this.file);
        } catch (Exception exception) {
            LOGGER.error("Failed to save creative mode options", exception);
        }
    }

    public Hotbar get(int i) {
        if (!this.loaded) {
            this.load();
            this.loaded = true;
        }

        return this.hotbars[i];
    }
}

