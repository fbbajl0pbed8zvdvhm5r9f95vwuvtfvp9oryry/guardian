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
import java.util.logging.Level;
import java.util.logging.Logger;
import net.minecraft.util.collection.LowercaseMap;

public class BannedIpList {
    private final LowercaseMap entries = new LowercaseMap();
    private final File file;
    private boolean enabled = true;

    public BannedIpList(File var1) {
        this.file = var1;
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public void setEnabled(boolean var1) {
        this.enabled = var1;
    }

    public Map getEntries() {
        this.removeExpiredBans();
        return this.entries;
    }

    public boolean contains(String var1) {
        if (!this.isEnabled()) {
            return false;
        }

        this.removeExpiredBans();
        return this.entries.containsKey(var1);
    }

    public void add(BanEntry var1) {
        this.entries.put(var1.getUsername(), var1);
        this.saveWithHeader();
    }

    public void remove(String var1) {
        this.entries.remove(var1);
        this.saveWithHeader();
    }

    public void removeExpiredBans() {
        Iterator var1 = this.entries.values().iterator();

        while (var1.hasNext()) {
            BanEntry var2 = (BanEntry)var1.next();
            if (var2.method_1961()) {
                var1.remove();
            }
        }
    }

    public void readFromFile() {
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
                        BanEntry var3 = BanEntry.read(var2);
                        if (var3 != null) {
                            this.entries.put(var3.getUsername(), var3);
                        }
                    }
                }
            } catch (IOException var5) {
                Logger.getLogger("Minecraft").log(Level.SEVERE, "Could not load ban list", var5);
            }
        }
    }

    public void saveWithHeader() {
        this.save(true);
    }

    public void save(boolean var1) {
        this.removeExpiredBans();

        try {
            PrintWriter var2 = new PrintWriter(new FileWriter(this.file, false));
            if (var1) {
                var2.println("# Updated " + new SimpleDateFormat().format(new Date()) + " by Minecraft " + "1.4.4");
                var2.println("# victim name | ban date | banned by | banned until | reason");
                var2.println();
            }

            for (BanEntry var4 : this.entries.values()) {
                var2.println(var4.write());
            }

            var2.close();
        } catch (IOException var5) {
            Logger.getLogger("Minecraft").log(Level.SEVERE, "Could not save ban list", var5);
        }
    }
}

