package net.minecraft;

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
import net.minecraft.util.collection.LowercaseMap;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class class_5090 {
    private static final Logger field_22927 = LogManager.getLogger();
    private final LowercaseMap field_22928 = new LowercaseMap();
    private final File field_22929;
    private boolean field_22930 = true;

    public class_5090(File var1) {
        this.field_22929 = var1;
    }

    public boolean method_22390() {
        return this.field_22930;
    }

    public void method_22389(boolean var1) {
        this.field_22930 = var1;
    }

    public Map method_22393() {
        this.method_22394();
        return this.field_22928;
    }

    public boolean method_22387(String var1) {
        if (!this.method_22390()) {
            return false;
        }

        this.method_22394();
        return this.field_22928.containsKey(var1);
    }

    public void method_22388(class_5089 var1) {
        this.field_22928.put(var1.method_22375(), var1);
        this.method_22396();
    }

    public void method_22391(String var1) {
        this.field_22928.remove(var1);
        this.method_22396();
    }

    public void method_22394() {
        Iterator var1 = this.field_22928.values().iterator();

        while (var1.hasNext()) {
            class_5089 var2 = (class_5089)var1.next();
            if (var2.method_22384()) {
                var1.remove();
            }
        }
    }

    @Environment(EnvType.SERVER)
    public void method_22395() {
        if (this.field_22929.isFile()) {
            BufferedReader var1;
            try {
                var1 = new BufferedReader(new FileReader(this.field_22929));
            } catch (FileNotFoundException var4) {
                throw new Error();
            }

            String var2;
            try {
                while ((var2 = var1.readLine()) != null) {
                    if (!var2.startsWith("#")) {
                        class_5089 var3 = class_5089.method_22382(var2);
                        if (var3 != null) {
                            this.field_22928.put(var3.method_22375(), var3);
                        }
                    }
                }
            } catch (IOException var5) {
                field_22927.error("Could not load ban list", var5);
            }
        }
    }

    public void method_22392(boolean var1) {
        this.method_22394();

        try {
            PrintWriter var2 = new PrintWriter(new FileWriter(this.field_22929, false));
            if (var1) {
                var2.println("# Updated " + new SimpleDateFormat().format(new Date()) + " by Minecraft " + "13w48a");
                var2.println("# victim name | ban date | banned by | banned until | reason");
                var2.println();
            }

            for (class_5089 var4 : this.field_22928.values()) {
                var2.println(var4.method_22386());
            }

            var2.close();
        } catch (IOException var5) {
            field_22927.error("Could not save ban list", var5);
        }
    }

    public void method_22396() {
        this.method_22392(true);
    }
}

