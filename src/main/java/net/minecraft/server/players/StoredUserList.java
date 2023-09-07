package net.minecraft.server.players;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.io.Files;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.util.GsonHelper;
import org.slf4j.Logger;

public abstract class StoredUserList<K, V extends StoredUserEntry<K>> {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = (new GsonBuilder()).setPrettyPrinting().create();
    private final File file;
    private final Map<String, V> map = Maps.newHashMap();

    public StoredUserList(File file) {
        this.file = file;
    }

    public File getFile() {
        return this.file;
    }

    public void add(V storedUserEntry) {
        this.map.put(this.getKeyForUser(storedUserEntry.getUser()), storedUserEntry);

        try {
            this.save();
        } catch (IOException var3) {
            LOGGER.warn((String)"Could not save the list after adding a user.", (Throwable)var3);
        }

    }

    @Nullable
    public V get(K object) {
        this.removeExpired();
        return (StoredUserEntry)this.map.get(this.getKeyForUser(object));
    }

    public void remove(K object) {
        this.map.remove(this.getKeyForUser(object));

        try {
            this.save();
        } catch (IOException var3) {
            LOGGER.warn((String)"Could not save the list after removing a user.", (Throwable)var3);
        }

    }

    public void remove(StoredUserEntry<K> storedUserEntry) {
        this.remove(storedUserEntry.getUser());
    }

    public String[] getUserList() {
        return (String[])this.map.keySet().toArray(new String[0]);
    }

    public boolean isEmpty() {
        return this.map.size() < 1;
    }

    protected String getKeyForUser(K object) {
        return object.toString();
    }

    protected boolean contains(K object) {
        return this.map.containsKey(this.getKeyForUser(object));
    }

    private void removeExpired() {
        List<K> list = Lists.newArrayList();
        Iterator var2 = this.map.values().iterator();

        while(var2.hasNext()) {
            V storedUserEntry = (StoredUserEntry)var2.next();
            if (storedUserEntry.hasExpired()) {
                list.add(storedUserEntry.getUser());
            }
        }

        var2 = list.iterator();

        while(var2.hasNext()) {
            K object = var2.next();
            this.map.remove(this.getKeyForUser(object));
        }

    }

    protected abstract StoredUserEntry<K> createEntry(JsonObject var1);

    public Collection<V> getEntries() {
        return this.map.values();
    }

    public void save() throws IOException {
        JsonArray jsonArray = new JsonArray();
        Stream var10000 = this.map.values().stream().map((storedUserEntry) -> {
            JsonObject var10000 = new JsonObject();
            Objects.requireNonNull(storedUserEntry);
            return (JsonObject)Util.make(var10000, storedUserEntry::serialize);
        });
        Objects.requireNonNull(jsonArray);
        var10000.forEach(jsonArray::add);
        BufferedWriter bufferedWriter = Files.newWriter(this.file, StandardCharsets.UTF_8);

        try {
            GSON.toJson((JsonElement)jsonArray, (Appendable)bufferedWriter);
        } catch (Throwable var6) {
            if (bufferedWriter != null) {
                try {
                    bufferedWriter.close();
                } catch (Throwable var5) {
                    var6.addSuppressed(var5);
                }
            }

            throw var6;
        }

        if (bufferedWriter != null) {
            bufferedWriter.close();
        }

    }

    public void load() throws IOException {
        if (this.file.exists()) {
            BufferedReader bufferedReader = Files.newReader(this.file, StandardCharsets.UTF_8);

            label54: {
                try {
                    this.map.clear();
                    JsonArray jsonArray = (JsonArray)GSON.fromJson((Reader)bufferedReader, (Class)JsonArray.class);
                    if (jsonArray != null) {
                        Iterator var3 = jsonArray.iterator();

                        while(true) {
                            if (!var3.hasNext()) {
                                break label54;
                            }

                            JsonElement jsonElement = (JsonElement)var3.next();
                            JsonObject jsonObject = GsonHelper.convertToJsonObject(jsonElement, "entry");
                            StoredUserEntry<K> storedUserEntry = this.createEntry(jsonObject);
                            if (storedUserEntry.getUser() != null) {
                                this.map.put(this.getKeyForUser(storedUserEntry.getUser()), storedUserEntry);
                            }
                        }
                    }
                } catch (Throwable var8) {
                    if (bufferedReader != null) {
                        try {
                            bufferedReader.close();
                        } catch (Throwable var7) {
                            var8.addSuppressed(var7);
                        }
                    }

                    throw var8;
                }

                if (bufferedReader != null) {
                    bufferedReader.close();
                }

                return;
            }

            if (bufferedReader != null) {
                bufferedReader.close();
            }

        }
    }
}

