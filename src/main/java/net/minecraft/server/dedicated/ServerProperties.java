package net.minecraft.server.dedicated;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.SERVER)
public class ServerProperties {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Properties properties = new Properties();
    private final File file;

    public ServerProperties(File file) {
        this.file = file;
        if (file.exists()) {
            FileInputStream fileInputStream = null;

            try {
                fileInputStream = new FileInputStream(file);
                this.properties.load(fileInputStream);
            } catch (Exception exception) {
                LOGGER.warn("Failed to load {}", file, exception);
                this.generate();
            } finally {
                if (fileInputStream != null) {
                    try {
                        fileInputStream.close();
                    } catch (IOException var11) {
                    }
                }
            }
        } else {
            LOGGER.warn("{} does not exist", new Object[]{file});
            this.generate();
        }
    }

    public void generate() {
        LOGGER.info("Generating new properties file");
        this.save();
    }

    public void save() {
        FileOutputStream fileOutputStream = null;

        try {
            fileOutputStream = new FileOutputStream(this.file);
            this.properties.store(fileOutputStream, "Minecraft server properties");
        } catch (Exception exception) {
            LOGGER.warn("Failed to save {}", this.file, exception);
            this.generate();
        } finally {
            if (fileOutputStream != null) {
                try {
                    fileOutputStream.close();
                } catch (IOException var10) {
                }
            }
        }
    }

    public File getFile() {
        return this.file;
    }

    public String getString(String string, String string2) {
        if (!this.properties.containsKey(string)) {
            this.properties.setProperty(string, string2);
            this.save();
            this.save();
        }

        return this.properties.getProperty(string, string2);
    }

    public int getInt(String string, int i) {
        try {
            return Integer.parseInt(this.getString(string, "" + i));
        } catch (Exception exception) {
            this.properties.setProperty(string, "" + i);
            this.save();
            return i;
        }
    }

    public long getOrDefault(String string, long l) {
        try {
            return Long.parseLong(this.getString(string, "" + l));
        } catch (Exception exception) {
            this.properties.setProperty(string, "" + l);
            this.save();
            return l;
        }
    }

    public boolean getBoolean(String string, boolean bl) {
        try {
            return Boolean.parseBoolean(this.getString(string, "" + bl));
        } catch (Exception exception) {
            this.properties.setProperty(string, "" + bl);
            this.save();
            return bl;
        }
    }

    public void set(String string, Object object) {
        this.properties.setProperty(string, "" + object);
    }

    public boolean has(String string) {
        return this.properties.containsKey(string);
    }

    public void remove(String string) {
        this.properties.remove(string);
    }
}

