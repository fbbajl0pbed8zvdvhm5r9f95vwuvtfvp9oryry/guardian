package net.minecraft.data.loot;

import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.RandomSequence;
import net.minecraft.world.level.levelgen.RandomSupport;
import net.minecraft.world.level.storage.loot.LootDataId;
import net.minecraft.world.level.storage.loot.LootDataResolver;
import net.minecraft.world.level.storage.loot.LootDataType;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import org.slf4j.Logger;

public class LootTableProvider implements DataProvider {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final PackOutput.PathProvider pathProvider;
    private final Set<ResourceLocation> requiredTables;
    private final List<SubProviderEntry> subProviders;

    public LootTableProvider(PackOutput packOutput, Set<ResourceLocation> set, List<SubProviderEntry> list) {
        this.pathProvider = packOutput.createPathProvider(PackOutput.Target.DATA_PACK, "loot_tables");
        this.subProviders = list;
        this.requiredTables = set;
    }

    public CompletableFuture<?> run(CachedOutput cachedOutput) {
        final Map<ResourceLocation, LootTable> map = Maps.newHashMap();
        Map<RandomSupport.Seed128bit, ResourceLocation> map2 = new Object2ObjectOpenHashMap();
        this.subProviders.forEach((subProviderEntry) -> {
            ((LootTableSubProvider)subProviderEntry.provider().get()).generate((resourceLocation, builder) -> {
                ResourceLocation resourceLocation2 = (ResourceLocation)map2.put(RandomSequence.seedForKey(resourceLocation), resourceLocation);
                if (resourceLocation2 != null) {
                    Util.logAndPauseIfInIde("Loot table random sequence seed collision on " + resourceLocation2 + " and " + resourceLocation);
                }

                builder.setRandomSequence(resourceLocation);
                if (map.put(resourceLocation, builder.setParamSet(subProviderEntry.paramSet).build()) != null) {
                    throw new IllegalStateException("Duplicate loot table " + resourceLocation);
                }
            });
        });
        ValidationContext validationContext = new ValidationContext(LootContextParamSets.ALL_PARAMS, new LootDataResolver() {
            @Nullable
            public <T> T getElement(LootDataId<T> lootDataId) {
                return lootDataId.type() == LootDataType.TABLE ? map.get(lootDataId.location()) : null;
            }
        });
        Set<ResourceLocation> set = Sets.difference(this.requiredTables, map.keySet());
        Iterator var6 = set.iterator();

        while(var6.hasNext()) {
            ResourceLocation resourceLocation = (ResourceLocation)var6.next();
            validationContext.reportProblem("Missing built-in table: " + resourceLocation);
        }

        map.forEach((resourceLocationx, lootTable) -> {
            lootTable.validate(validationContext.setParams(lootTable.getParamSet()).enterElement("{" + resourceLocationx + "}", new LootDataId(LootDataType.TABLE, resourceLocationx)));
        });
        Multimap<String, String> multimap = validationContext.getProblems();
        if (!multimap.isEmpty()) {
            multimap.forEach((string, string2) -> {
                LOGGER.warn((String)"Found validation problem in {}: {}", (Object)string, (Object)string2);
            });
            throw new IllegalStateException("Failed to validate loot tables, see logs");
        } else {
            return CompletableFuture.allOf((CompletableFuture[])map.entrySet().stream().map((entry) -> {
                ResourceLocation resourceLocation = (ResourceLocation)entry.getKey();
                LootTable lootTable = (LootTable)entry.getValue();
                Path path = this.pathProvider.json(resourceLocation);
                return DataProvider.saveStable(cachedOutput, LootDataType.TABLE.parser().toJsonTree(lootTable), path);
            }).toArray((i) -> {
                return new CompletableFuture[i];
            }));
        }
    }

    public final String getName() {
        return "Loot Tables";
    }

    public static record SubProviderEntry(Supplier<LootTableSubProvider> provider, LootContextParamSet paramSet) {
        public SubProviderEntry(Supplier<LootTableSubProvider> supplier, LootContextParamSet lootContextParamSet) {
            this.provider = supplier;
            this.paramSet = lootContextParamSet;
        }

        public Supplier<LootTableSubProvider> provider() {
            return this.provider;
        }

        public LootContextParamSet paramSet() {
            return this.paramSet;
        }
    }
}

