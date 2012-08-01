package net.minecraft.server.dedicated;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ServerProperties {
    public static Logger LOGGER = Logger.getLogger("Minecraft");
    private Properties properties = new Properties();
    private File file;

    public ServerProperties(File var1) {
        this.file = var1;
        if (var1.exists()) {
            FileInputStream var2 = null;

            try {
                var2 = new FileInputStream(var1);
                this.properties.load(var2);
            } catch (Exception var12) {
                LOGGER.log(Level.WARNING, "Failed to load " + var1, var12);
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
            LOGGER.log(Level.WARNING, var1 + " does not exist");
            this.generate();
        }
    }

    public void generate() {
        LOGGER.log(Level.INFO, "Generating new properties file");
        this.save();
    }

    public void save() {
        FileOutputStream var1 = null;

        try {
            var1 = new FileOutputStream(this.file);
            this.properties.store(var1, "Minecraft server properties");
        } catch (Exception var11) {
            LOGGER.log(Level.WARNING, "Failed to save " + this.file, var11);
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

