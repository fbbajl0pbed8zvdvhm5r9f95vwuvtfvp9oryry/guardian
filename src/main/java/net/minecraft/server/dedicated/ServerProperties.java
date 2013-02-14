package net.minecraft.server.dedicated;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;
import net.minecraft.util.Logger;

public class ServerProperties {
    private final Properties properties = new Properties();
    private final Logger logger;
    private final File file;

    public ServerProperties(File var1, Logger var2) {
        this.file = var1;
        this.logger = var2;
        if (var1.exists()) {
            FileInputStream var3 = null;

            try {
                var3 = new FileInputStream(var1);
                this.properties.load(var3);
            } catch (Exception var13) {
                var2.warning("Failed to load " + var1, var13);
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
            var2.warning(var1 + " does not exist");
            this.generate();
        }
    }

    public void generate() {
        this.logger.info("Generating new properties file");
        this.save();
    }

    public void save() {
        FileOutputStream var1 = null;

        try {
            var1 = new FileOutputStream(this.file);
            this.properties.store(var1, "Minecraft server properties");
        } catch (Exception var11) {
            this.logger.warning("Failed to save " + this.file, var11);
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

    public File getFile() {
        return this.file;
    }

    public String getString(String var1, String var2) {
        if (!this.properties.containsKey(var1)) {
            this.properties.setProperty(var1, var2);
            this.save();
        }

        return this.properties.getProperty(var1, var2);
    }

    public int getInt(String var1, int var2) {
        try {
            return Integer.parseInt(this.getString(var1, "" + var2));
        } catch (Exception var4) {
            this.properties.setProperty(var1, "" + var2);
            return var2;
        }
    }

    public boolean getBoolean(String var1, boolean var2) {
        try {
            return Boolean.parseBoolean(this.getString(var1, "" + var2));
        } catch (Exception var4) {
            this.properties.setProperty(var1, "" + var2);
            return var2;
        }
    }

    public void set(String var1, Object var2) {
        this.properties.setProperty(var1, "" + var2);
    }
}

