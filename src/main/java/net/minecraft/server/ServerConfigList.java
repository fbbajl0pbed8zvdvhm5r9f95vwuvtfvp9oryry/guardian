package net.minecraft.server;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.io.Files;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.util.JsonHelper;
import net.minecraft.util.Util;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class ServerConfigList<K, V extends ServerConfigEntry<K>> {
    protected static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final File file;
    private final Map<String, V> map = Maps.newHashMap();
    private boolean enabled = true;

    public ServerConfigList(File file) {
        this.file = file;
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public File getFile() {
        return this.file;
    }

    public void add(V serverConfigEntry) {
        this.map.put(this.toString(serverConfigEntry.getKey()), serverConfigEntry);

        try {
            this.save();
        } catch (IOException iOException) {
            LOGGER.warn("Could not save the list after adding a user.", iOException);
        }
    }

    @Nullable
    public V get(K object) {
        this.removeInvalidEntries();
        return this.map.get(this.toString(object));
    }

    public void remove(K object) {
        this.map.remove(this.toString(object));

        try {
            this.save();
        } catch (IOException iOException) {
            LOGGER.warn("Could not save the list after removing a user.", iOException);
        }
    }

    public void removeEntry(ServerConfigEntry<K> serverConfigEntry) {
        this.remove(serverConfigEntry.getKey());
    }

    public String[] getNames() {
        return this.map.keySet().toArray(new String[this.map.size()]);
    }

    public boolean isEmpty() {
        return this.map.size() < 1;
    }

    protected String toString(K profile) {
        return profile.toString();
    }

    protected boolean contains(K object) {
        return this.map.containsKey(this.toString(object));
    }

    private void removeInvalidEntries() {
        List<K> list = Lists.newArrayList();

        for (V serverConfigEntry : this.map.values()) {
            if (serverConfigEntry.isInvalid()) {
                list.add(serverConfigEntry.getKey());
            }
        }

        for (K object : list) {
            this.map.remove(this.toString(object));
        }
    }

    protected abstract ServerConfigEntry<K> fromJson(JsonObject jsonObject);

    public Collection<V> values() {
        return this.map.values();
    }

    public void save() throws IOException {
        JsonArray jsonArray = new JsonArray();
        this.map.values().stream().map(serverConfigEntry -> Util.make(new JsonObject(), serverConfigEntry::method_24896)).forEach(jsonArray::add);

        try (BufferedWriter bufferedWriter = Files.newWriter(this.file, StandardCharsets.UTF_8)) {
            GSON.toJson(jsonArray, bufferedWriter);
        }
    }

    public void load() throws IOException {
        if (this.file.exists()) {
            try (BufferedReader bufferedReader = Files.newReader(this.file, StandardCharsets.UTF_8)) {
                JsonArray jsonArray = GSON.fromJson(bufferedReader, JsonArray.class);
                this.map.clear();

                for (JsonElement jsonElement : jsonArray) {
                    JsonObject jsonObject = JsonHelper.asObject(jsonElement, "entry");
                    ServerConfigEntry<K> serverConfigEntry = this.fromJson(jsonObject);
                    if (serverConfigEntry.getKey() != null) {
                        this.map.put(this.toString(serverConfigEntry.getKey()), (V)serverConfigEntry);
                    }
                }
            }
        }
    }
}

