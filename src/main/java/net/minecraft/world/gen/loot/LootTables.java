package net.minecraft.world.gen.loot;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.LoadingCache;
import com.google.common.io.Files;
import com.google.common.io.Resources;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import javax.annotation.Nullable;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;
import net.minecraft.world.gen.loot.conditions.LootItemConditions;
import net.minecraft.world.gen.loot.entries.LootPoolEntry;
import net.minecraft.world.gen.loot.functions.LootItemFunction;
import net.minecraft.world.gen.loot.functions.LootItemFunctions;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LootTables {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new GsonBuilder()
        .registerTypeAdapter(RandomNumberBounds.class, new RandomNumberBounds.Serializer())
        .registerTypeAdapter(LootPool.class, new LootPool.Serializer())
        .registerTypeAdapter(LootTable.class, new LootTable.Serializer())
        .registerTypeHierarchyAdapter(LootPoolEntry.class, new LootPoolEntry.Serializer())
        .registerTypeHierarchyAdapter(LootItemFunction.class, new LootItemFunctions.Serializer())
        .registerTypeHierarchyAdapter(LootItemCondition.class, new LootItemConditions.Serializer())
        .registerTypeHierarchyAdapter(LootContext.EntityTarget.class, new LootContext.EntityTarget.Serializer())
        .create();
    private final LoadingCache<Identifier, LootTable> lootTables = CacheBuilder.newBuilder().build(new LootTables.CacheLoader());
    private final File dir;

    public LootTables(@Nullable File file) {
        this.dir = file;
        this.reload();
    }

    public LootTable get(Identifier identifier) {
        return this.lootTables.getUnchecked(identifier);
    }

    public void reload() {
        this.lootTables.invalidateAll();

        for (Identifier identifier : BuiltInLootTables.all()) {
            this.get(identifier);
        }
    }

    class CacheLoader extends com.google.common.cache.CacheLoader<Identifier, LootTable> {
        private CacheLoader() {
        }

        public LootTable load(Identifier identifier) throws Exception {
            if (identifier.getPath().contains(".")) {
                LootTables.LOGGER.debug("Invalid loot table name '{}' (can't contain periods)", identifier);
                return LootTable.EMPTY;
            }

            LootTable lootTable = this.loadFromDir(identifier);
            if (lootTable == null) {
                lootTable = this.loadFromAssets(identifier);
            }

            if (lootTable == null) {
                lootTable = LootTable.EMPTY;
                LootTables.LOGGER.warn("Couldn't find resource table {}", identifier);
            }

            return lootTable;
        }

        @Nullable
        private LootTable loadFromDir(Identifier identifier) {
            if (LootTables.this.dir == null) {
                return null;
            }

            File file = new File(new File(LootTables.this.dir, identifier.getNamespace()), identifier.getPath() + ".json");
            if (file.exists()) {
                if (file.isFile()) {
                    String string;
                    try {
                        string = Files.toString(file, StandardCharsets.UTF_8);
                    } catch (IOException iOException) {
                        LootTables.LOGGER.warn("Couldn't load loot table {} from {}", identifier, file, iOException);
                        return LootTable.EMPTY;
                    }

                    try {
                        return JsonUtils.fromJson(LootTables.GSON, string, LootTable.class);
                    } catch (JsonParseException | IllegalArgumentException runtimeException) {
                        LootTables.LOGGER.error("Couldn't load loot table {} from {}", identifier, file, runtimeException);
                        return LootTable.EMPTY;
                    }
                } else {
                    LootTables.LOGGER.warn("Expected to find loot table {} at {} but it was a folder.", identifier, file);
                    return LootTable.EMPTY;
                }
            } else {
                return null;
            }
        }

        @Nullable
        private LootTable loadFromAssets(Identifier identifier) {
            URL uRL = LootTables.class.getResource("/assets/" + identifier.getNamespace() + "/loot_tables/" + identifier.getPath() + ".json");
            if (uRL != null) {
                String string;
                try {
                    string = Resources.toString(uRL, StandardCharsets.UTF_8);
                } catch (IOException iOException) {
                    LootTables.LOGGER.warn("Couldn't load loot table {} from {}", identifier, uRL, iOException);
                    return LootTable.EMPTY;
                }

                try {
                    return JsonUtils.fromJson(LootTables.GSON, string, LootTable.class);
                } catch (JsonParseException jsonParseException) {
                    LootTables.LOGGER.error("Couldn't load loot table {} from {}", identifier, uRL, jsonParseException);
                    return LootTable.EMPTY;
                }
            } else {
                return null;
            }
        }
    }
}

