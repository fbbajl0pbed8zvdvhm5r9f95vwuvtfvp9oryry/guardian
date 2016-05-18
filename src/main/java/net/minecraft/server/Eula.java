package net.minecraft.server;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Properties;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.SERVER)
public class Eula {
    private static final Logger LOGGER = LogManager.getLogger();
    private final File file;
    private final boolean accepted;

    public Eula(File file) {
        this.file = file;
        this.accepted = this.load(file);
    }

    private boolean load(File file) {
        FileInputStream fileInputStream = null;
        boolean bl = false;

        try {
            Properties properties = new Properties();
            fileInputStream = new FileInputStream(file);
            properties.load(fileInputStream);
            bl = Boolean.parseBoolean(properties.getProperty("eula", "false"));
        } catch (Exception exception) {
            LOGGER.warn("Failed to load {}", new Object[]{file});
            this.write();
        } finally {
            IOUtils.closeQuietly(fileInputStream);
        }

        return bl;
    }

    public boolean isAccepted() {
        return this.accepted;
    }

    public void write() {
        FileOutputStream fileOutputStream = null;

        try {
            Properties properties = new Properties();
            fileOutputStream = new FileOutputStream(this.file);
            properties.setProperty("eula", "false");
            properties.store(
                fileOutputStream,
                "By changing the setting below to TRUE you are indicating your agreement to our EULA (https://account.mojang.com/documents/minecraft_eula)."
            );
        } catch (Exception exception) {
            LOGGER.warn("Failed to save {}", this.file, exception);
        } finally {
            IOUtils.closeQuietly(fileOutputStream);
        }
    }
}

