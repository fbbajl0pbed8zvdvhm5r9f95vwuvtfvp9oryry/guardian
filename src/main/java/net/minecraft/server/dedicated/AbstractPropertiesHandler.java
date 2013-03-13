package net.minecraft.server.dedicated;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;
import net.minecraft.util.logging.LogManager;

public class AbstractPropertiesHandler {
    private final Properties properties = new Properties();
    private final LogManager field_6080;
    private final File propertyFile;

    public AbstractPropertiesHandler(File var1, LogManager var2) {
        this.propertyFile = var1;
        this.field_6080 = var2;
        if (var1.exists()) {
            FileInputStream var3 = null;

            try {
                var3 = new FileInputStream(var1);
                this.properties.load(var3);
            } catch (Exception var13) {
                var2.warn("Failed to load " + var1, var13);
                this.generate();
            } finally {
                if (var3 != null) {
                    try {
                        var3.close();
                    } catch (IOException var12) {
                    }
                }
            }
        } else {
            var2.warn(var1 + " does not exist");
            this.generate();
        }
    }

    public void generate() {
        this.field_6080.info("Generating new properties file");
        this.save();
    }

    public void save() {
        FileOutputStream var1 = null;

        try {
            var1 = new FileOutputStream(this.propertyFile);
            this.properties.store(var1, "Minecraft server properties");
        } catch (Exception var11) {
            this.field_6080.warn("Failed to save " + this.propertyFile, var11);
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
        }

        return this.properties.getProperty(var1, var2);
    }

    public int getIntOrDefault(String var1, int var2) {
        try {
            return Integer.parseInt(this.getOrDefault(var1, "" + var2));
        } catch (Exception var4) {
            this.properties.setProperty(var1, "" + var2);
            return var2;
        }
    }

    public boolean getBooleanOrDefault(String var1, boolean var2) {
        try {
            return Boolean.parseBoolean(this.getOrDefault(var1, "" + var2));
        } catch (Exception var4) {
            this.properties.setProperty(var1, "" + var2);
            return var2;
        }
    }

    public void set(String var1, Object var2) {
        this.properties.setProperty(var1, "" + var2);
    }
}

