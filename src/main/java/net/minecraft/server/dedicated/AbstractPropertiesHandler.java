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

    public AbstractPropertiesHandler(File var1) {
        this.propertyFile = var1;
        if (var1.exists()) {
            FileInputStream var2 = null;

            try {
                var2 = new FileInputStream(var1);
                this.properties.load(var2);
            } catch (Exception var12) {
                LOGGER.warn("Failed to load " + var1, var12);
                this.generate();
            } finally {
                if (var2 != null) {
                    try {
                        var2.close();
                    } catch (IOException var11) {
                    }
                }
            }
        } else {
            LOGGER.warn(var1 + " does not exist");
            this.generate();
        }
    }

    public void generate() {
        LOGGER.info("Generating new properties file");
        this.save();
    }

    public void save() {
        FileOutputStream var1 = null;

        try {
            var1 = new FileOutputStream(this.propertyFile);
            this.properties.store(var1, "Minecraft server properties");
        } catch (Exception var11) {
            LOGGER.warn("Failed to save " + this.propertyFile, var11);
            this.generate();
        } finally {
            if (var1 != null) {
                try {
                    var1.close();
                } catch (IOException var10) {
                }
            }
        }
    }

    public File getPropertiesFile() {
        return this.propertyFile;
    }

    public String getOrDefault(String var1, String var2) {
        if (!this.properties.containsKey(var1)) {
            this.properties.setProperty(var1, var2);
            this.save();
            this.save();
        }

        return this.properties.getProperty(var1, var2);
    }

    public int getIntOrDefault(String var1, int var2) {
        try {
            return Integer.parseInt(this.getOrDefault(var1, "" + var2));
        } catch (Exception var4) {
            this.properties.setProperty(var1, "" + var2);
            this.save();
            return var2;
        }
    }

    public long getLongOrDefault(String var1, long var2) {
        try {
            return Long.parseLong(this.getOrDefault(var1, "" + var2));
        } catch (Exception var5) {
            this.properties.setProperty(var1, "" + var2);
            this.save();
            return var2;
        }
    }

    public boolean getBooleanOrDefault(String var1, boolean var2) {
        try {
            return Boolean.parseBoolean(this.getOrDefault(var1, "" + var2));
        } catch (Exception var4) {
            this.properties.setProperty(var1, "" + var2);
            this.save();
            return var2;
        }
    }

    public void set(String var1, Object var2) {
        this.properties.setProperty(var1, "" + var2);
    }
}

