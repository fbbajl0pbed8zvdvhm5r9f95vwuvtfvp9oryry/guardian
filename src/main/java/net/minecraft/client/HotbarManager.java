package net.minecraft.client;

import java.io.File;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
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

        this.load();
    }

    public void load() {
        try {
            NbtCompound nbtCompound = NbtIo.read(this.file);
            if (nbtCompound == null) {
                return;
            }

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
}

