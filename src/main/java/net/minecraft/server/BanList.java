package net.minecraft.server;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.LowercaseMap;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class BanList {
    private static final Logger LOGGER = LogManager.getLogger();
    private final LowercaseMap bans = new LowercaseMap();
    private final File file;
    private boolean enabled = true;

    public BanList(File var1) {
        this.file = var1;
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public void setEnabled(boolean var1) {
        this.enabled = var1;
    }

    public Map getBans() {
        this.removeExpiredBans();
        return this.bans;
    }

    public boolean isBanned(String var1) {
        if (!this.isEnabled()) {
            return false;
        }

        this.removeExpiredBans();
        return this.bans.containsKey(var1);
    }

    public void add(BanEntry var1) {
        this.bans.put(var1.getUser(), var1);
        this.save();
    }

    public void unban(String var1) {
        this.bans.remove(var1);
        this.save();
    }

    public void removeExpiredBans() {
        Iterator var1 = this.bans.values().iterator();

        while (var1.hasNext()) {
            BanEntry var2 = (BanEntry)var1.next();
            if (var2.hasExpired()) {
                var1.remove();
            }
        }
    }

    @Environment(EnvType.SERVER)
    public void load() {
        if (this.file.isFile()) {
            BufferedReader var1;
            try {
                var1 = new BufferedReader(new FileReader(this.file));
            } catch (FileNotFoundException var4) {
                throw new Error();
            }

            String var2;
            try {
                while ((var2 = var1.readLine()) != null) {
                    if (!var2.startsWith("#")) {
                        BanEntry var3 = BanEntry.deserialize(var2);
                        if (var3 != null) {
                            this.bans.put(var3.getUser(), var3);
                        }
                    }
                }
            } catch (IOException var5) {
                LOGGER.error("Could not load ban list", var5);
            }
        }
    }

    public void save(boolean var1) {
        this.removeExpiredBans();

        try {
            PrintWriter var2 = new PrintWriter(new FileWriter(this.file, false));
            if (var1) {
                var2.println("# Updated " + new SimpleDateFormat().format(new Date()) + " by Minecraft " + "14w04b");
                var2.println("# victim name | ban date | banned by | banned until | reason");
                var2.println();
            }

            for (BanEntry var4 : this.bans.values()) {
                var2.println(var4.serialize());
            }

            var2.close();
        } catch (IOException var5) {
            LOGGER.error("Could not save ban list", var5);
        }
    }

    public void save() {
        this.save(true);
    }
}

