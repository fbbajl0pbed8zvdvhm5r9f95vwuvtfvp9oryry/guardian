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
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class StoredUserList {
    protected static final Logger LOGGER = LogManager.getLogger();
    protected final Gson gson;
    private final File file;
    private final Map users = Maps.newHashMap();
    private boolean enabled = true;
    private static final ParameterizedType ENTRY_TYPE = new StoredUserList__44572668();

    public StoredUserList(File var1) {
        this.file = var1;
        GsonBuilder var2 = new GsonBuilder().setPrettyPrinting();
        var2.registerTypeHierarchyAdapter(StoredUserEntry.class, new StoredUserList__Serializer(this, null));
        this.gson = var2.create();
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

    public StoredUserEntry get(Object var1) {
        this.removeExpiredEntries();
        return (StoredUserEntry)this.users.get(this.getKey(var1));
    }

    public void add(StoredUserEntry var1) {
        this.users.put(this.getKey(var1.getUser()), var1);

        try {
            this.save();
        } catch (IOException var3) {
            LOGGER.warn("Could not save the list after adding a user.", var3);
        }
    }

    public String[] getNames() {
        return this.users.keySet().toArray(new String[this.users.size()]);
    }

    public void remove(Object var1) {
        this.users.remove(this.getKey(var1));

        try {
            this.save();
        } catch (IOException var3) {
            LOGGER.warn("Could not save the list after removing a user.", var3);
        }
    }

    protected boolean contains(Object var1) {
        return this.users.containsKey(this.getKey(var1));
    }

    @Environment(EnvType.SERVER)
    public boolean isEmpty() {
        return this.users.size() < 1;
    }

    protected String getKey(Object var1) {
        return var1.toString();
    }

    protected StoredUserEntry deserialize(JsonObject var1) {
        return new StoredUserEntry((Object)null, var1);
    }

    private void removeExpiredEntries() {
        ArrayList var1 = Lists.newArrayList();

        for (StoredUserEntry var3 : this.users.values()) {
            if (var3.hasExpired()) {
                var1.add(var3.getUser());
            }
        }

        for (Object var5 : var1) {
            this.users.remove(var5);
        }
    }

    public void save() {
        Collection var1 = this.users.values();
        String var2 = this.gson.toJson(var1);
        BufferedWriter var3 = null;

        try {
            var3 = Files.newWriter(this.file, Charsets.UTF_8);
            var3.write(var2);
        } finally {
            IOUtils.closeQuietly(var3);
        }
    }

    protected Map getEntries() {
        return this.users;
    }

    @Environment(EnvType.SERVER)
    public void load() {
        Object var1 = null;
        BufferedReader var2 = null;

        try {
            var2 = Files.newReader(this.file, Charsets.UTF_8);
            var1 = (Collection)this.gson.fromJson(var2, ENTRY_TYPE);
        } finally {
            IOUtils.closeQuietly(var2);
        }

        if (var1 != null) {
            this.users.clear();

            for (StoredUserEntry var4 : var1) {
                if (var4.getUser() != null) {
                    this.users.put(this.getKey(var4.getUser()), var4);
                }
            }
        }
    }
}

