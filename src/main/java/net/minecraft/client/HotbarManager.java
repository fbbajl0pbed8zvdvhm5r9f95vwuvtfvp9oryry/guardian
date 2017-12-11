package net.minecraft.client;

import java.io.File;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.util.datafix.DataFixer;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.DataFixes;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.Schema;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class HotbarManager {
    private static final Logger LOGGER = LogManager.getLogger();
    protected Minecraft minecraft;
    private final File file;
    private final Hotbar[] hotbars = new Hotbar[9];

    public HotbarManager(Minecraft minecraft, File file) {
        this.minecraft = minecraft;
        this.file = new File(file, "hotbar.nbt");

        for (int i = 0; i < 9; i++) {
            this.hotbars[i] = new Hotbar();
        }

        this.load(minecraft.getDataFixerUpper());
    }

    public void load(DataFixerUpper dataFixerUpper) {
        try {
            NbtCompound nbtCompound = NbtIo.read(this.file);
            if (nbtCompound == null) {
                return;
            }

            if (!nbtCompound.contains("DataVersion", 99)) {
                nbtCompound.putInt("DataVersion", 1343);
            }

            nbtCompound = dataFixerUpper.run(References.f_7743046, nbtCompound);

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
            nbtCompound.putInt("DataVersion", 1457);

            for (int i = 0; i < 9; i++) {
                nbtCompound.put(String.valueOf(i), this.hotbars[i].toNbt());
            }

            NbtIo.write(nbtCompound, this.file);
        } catch (Exception exception) {
            LOGGER.error("Failed to save creative mode options", exception);
        }
    }

    public Hotbar get(int i) {
        return this.hotbars[i];
    }

    public static void m_8503792(DataFixerUpper dataFixerUpper) {
        dataFixerUpper.register(References.f_7743046, new Schema() {
            @Override
            public NbtCompound run(DataFixer dataFixer, NbtCompound nbtCompound, int i) {
                for (int j = 0; j < 9; j++) {
                    DataFixes.runList(dataFixer, nbtCompound, i, String.valueOf(j));
                }

                return nbtCompound;
            }
        });
    }
}

