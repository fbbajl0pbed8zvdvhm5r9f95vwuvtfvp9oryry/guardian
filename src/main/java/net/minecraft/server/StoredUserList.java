package net.minecraft.server;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.io.Files;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.JsonUtils;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class StoredUserList<K, V extends StoredUserEntry<K>> {
    protected static final Logger LOGGER = LogManager.getLogger();
    protected final Gson gson;
    private final File file;
    private final Map<String, V> users = Maps.newHashMap();
    private boolean enabled = true;
    private static final ParameterizedType ENTRY_TYPE = new ParameterizedType() {
        @Override
        public Type[] getActualTypeArguments() {
            return new Type[]{StoredUserEntry.class};
        }

        @Override
        public Type getRawType() {
            return List.class;
        }

        @Override
        public Type getOwnerType() {
            return null;
        }
    };

    public StoredUserList(File file) {
        this.file = file;
        GsonBuilder gsonBuilder = new GsonBuilder().setPrettyPrinting();
        gsonBuilder.registerTypeHierarchyAdapter(StoredUserEntry.class, new StoredUserList.Serializer());
        this.gson = gsonBuilder.create();
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public void setEnabled(boolean bl) {
        this.enabled = bl;
    }

    @Environment(EnvType.SERVER)
    public File getFile() {
        return this.file;
    }

    public V get(K object) {
        this.removeExpiredEntries();
        return this.users.get(this.getKey(object));
    }

    public void add(V storedUserEntry) {
        this.users.put(this.getKey(storedUserEntry.getUser()), storedUserEntry);

        try {
            this.save();
        } catch (IOException iOException) {
            LOGGER.warn("Could not save the list after adding a user.", iOException);
        }
    }

    public void remove(StoredUserEntry<K> storedUserEntry) {
        this.remove(storedUserEntry.getUser());
    }

    public void remove(K object) {
        this.users.remove(this.getKey(object));

        try {
            this.save();
        } catch (IOException iOException) {
            LOGGER.warn("Could not save the list after removing a user.", iOException);
        }
    }

    protected String getKey(K object) {
        return object.toString();
    }

    public String[] getNames() {
        return this.users.keySet().toArray(new String[this.users.size()]);
    }

    @Environment(EnvType.SERVER)
    public boolean isEmpty() {
        return this.users.size() < 1;
    }

    private void removeExpiredEntries() {
        List<K> list = Lists.newArrayList();

        for (V storedUserEntry : this.users.values()) {
            if (storedUserEntry.hasExpired()) {
                list.add(storedUserEntry.getUser());
            }
        }

        for (K object : list) {
            this.users.remove(object);
        }
    }

    protected boolean contains(K object) {
        return this.users.containsKey(this.getKey(object));
    }

    protected Map<String, V> getEntries() {
        return this.users;
    }

    protected StoredUserEntry<K> deserialize(JsonObject jsonObject) {
        return new StoredUserEntry<>(null, jsonObject);
    }

    public void save() throws IOException {
        Collection<V> collection = this.users.values();
        String string = this.gson.toJson(collection);
        BufferedWriter bufferedWriter = null;

        try {
            bufferedWriter = Files.newWriter(this.file, StandardCharsets.UTF_8);
            bufferedWriter.write(string);
        } finally {
            IOUtils.closeQuietly(bufferedWriter);
        }
    }

    public Collection<V> getUsers() {
        return this.users.values();
    }

    @Environment(EnvType.SERVER)
    public void load() throws FileNotFoundException {
        if (this.file.exists()) {
            Collection<StoredUserEntry<K>> collection = null;
            BufferedReader bufferedReader = null;

            try {
                bufferedReader = Files.newReader(this.file, StandardCharsets.UTF_8);
                collection = JsonUtils.fromJson(this.gson, bufferedReader, ENTRY_TYPE);
            } finally {
                IOUtils.closeQuietly(bufferedReader);
            }

            if (collection != null) {
                this.users.clear();

                for (StoredUserEntry<K> storedUserEntry : collection) {
                    if (storedUserEntry.getUser() != null) {
                        this.users.put(this.getKey(storedUserEntry.getUser()), (V)storedUserEntry);
                    }
                }
            }
        }
    }

    class Serializer implements JsonDeserializer<StoredUserEntry<K>>, JsonSerializer<StoredUserEntry<K>> {
        private Serializer() {
        }

        public JsonElement serialize(StoredUserEntry<K> storedUserEntry, Type type, JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject = new JsonObject();
            storedUserEntry.serialize(jsonObject);
            return jsonObject;
        }

        public StoredUserEntry<K> deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            if (jsonElement.isJsonObject()) {
                JsonObject jsonObject = jsonElement.getAsJsonObject();
                return StoredUserList.this.deserialize(jsonObject);
            } else {
                return null;
            }
        }
    }
}

