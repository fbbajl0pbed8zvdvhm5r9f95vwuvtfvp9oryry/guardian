package net.minecraft.server;

import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.io.Files;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2135;
import net.minecraft.class_2136;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerConfigList {
    protected static final Logger LOGGER = LogManager.getLogger();
    protected final Gson GSON;
    private final File file;
    private final Map map = Maps.newHashMap();
    private boolean enabled = true;
    private static final ParameterizedType field_9019 = new class_2135();

    public ServerConfigList(File var1) {
        this.file = var1;
        GsonBuilder var2 = new GsonBuilder().setPrettyPrinting();
        var2.registerTypeHierarchyAdapter(ServerConfigEntry.class, new class_2136(this, null));
        this.GSON = var2.create();
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public void setEnabled(boolean var1) {
        this.enabled = var1;
    }

    @Environment(EnvType.SERVER)
    public File getFile() {
        return this.file;
    }

    public ServerConfigEntry get(Object var1) {
        this.removeInvalidEntries();
        return (ServerConfigEntry)this.map.get(this.toString(var1));
    }

    public void add(ServerConfigEntry var1) {
        this.map.put(this.toString(var1.getKey()), var1);

        try {
            this.save();
        } catch (IOException var3) {
            LOGGER.warn("Could not save the list after adding a user.", var3);
        }
    }

    public String[] getNames() {
        return this.map.keySet().toArray(new String[this.map.size()]);
    }

    public void remove(Object var1) {
        this.map.remove(this.toString(var1));

        try {
            this.save();
        } catch (IOException var3) {
            LOGGER.warn("Could not save the list after removing a user.", var3);
        }
    }

    protected boolean contains(Object var1) {
        return this.map.containsKey(this.toString(var1));
    }

    @Environment(EnvType.SERVER)
    public boolean isEmpty() {
        return this.map.size() < 1;
    }

    protected String toString(Object var1) {
        return var1.toString();
    }

    protected ServerConfigEntry fromJson(JsonObject var1) {
        return new ServerConfigEntry((Object)null, var1);
    }

    private void removeInvalidEntries() {
        ArrayList var1 = Lists.newArrayList();

        for (ServerConfigEntry var3 : this.map.values()) {
            if (var3.isInvalid()) {
                var1.add(var3.getKey());
            }
        }

        for (Object var5 : var1) {
            this.map.remove(var5);
        }
    }

    public void save() {
        Collection var1 = this.map.values();
        String var2 = this.GSON.toJson(var1);
        BufferedWriter var3 = null;

        try {
            var3 = Files.newWriter(this.file, Charsets.UTF_8);
            var3.write(var2);
        } finally {
            IOUtils.closeQuietly(var3);
        }
    }

    protected Map values() {
        return this.map;
    }

    @Environment(EnvType.SERVER)
    public void load() {
        Object var1 = null;
        BufferedReader var2 = null;

        try {
            var2 = Files.newReader(this.file, Charsets.UTF_8);
            var1 = (Collection)this.GSON.fromJson(var2, field_9019);
        } finally {
            IOUtils.closeQuietly(var2);
        }

        if (var1 != null) {
            this.map.clear();

            for (ServerConfigEntry var4 : var1) {
                if (var4.getKey() != null) {
                    this.map.put(this.toString(var4.getKey()), var4);
                }
            }
        }
    }
}

