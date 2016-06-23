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
public class AbstractPropertiesHandler {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Properties properties = new Properties();
    private final File propertyFile;

    public AbstractPropertiesHandler(File file) {
        this.propertyFile = file;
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
            fileOutputStream = new FileOutputStream(this.propertyFile);
            this.properties.store(fileOutputStream, "Minecraft server properties");
        } catch (Exception exception) {
            LOGGER.warn("Failed to save {}", this.propertyFile, exception);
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

    public File getPropertiesFile() {
        return this.propertyFile;
    }

    public String getOrDefault(String key, String value) {
        if (!this.properties.containsKey(key)) {
            this.properties.setProperty(key, value);
            this.save();
            this.save();
        }

        return this.properties.getProperty(key, value);
    }

    public int getIntOrDefault(String key, int value) {
        try {
            return Integer.parseInt(this.getOrDefault(key, "" + value));
        } catch (Exception exception) {
            this.properties.setProperty(key, "" + value);
            this.save();
            return value;
        }
    }

    public long getLongOrDefault(String key, long value) {
        try {
            return Long.parseLong(this.getOrDefault(key, "" + value));
        } catch (Exception exception) {
            this.properties.setProperty(key, "" + value);
            this.save();
            return value;
        }
    }

    public boolean getBooleanOrDefault(String key, boolean value) {
        try {
            return Boolean.parseBoolean(this.getOrDefault(key, "" + value));
        } catch (Exception exception) {
            this.properties.setProperty(key, "" + value);
            this.save();
            return value;
        }
    }

    public void set(String key, Object value) {
        this.properties.setProperty(key, "" + value);
    }

    public boolean method_12760(String string) {
        return this.properties.containsKey(string);
    }

    public void method_12761(String string) {
        this.properties.remove(string);
    }
}

