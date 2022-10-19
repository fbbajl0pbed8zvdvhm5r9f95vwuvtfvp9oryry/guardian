package net.minecraft.data.loot;

import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.LootTables;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import org.slf4j.Logger;

public class LootTableProvider implements DataProvider {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final String name;
    private final PackOutput.PathProvider pathProvider;
    private final Set<ResourceLocation> requiredTables;
    private final List<SubProviderEntry> subProviders;

    public LootTableProvider(String string, PackOutput packOutput, Set<ResourceLocation> set, List<SubProviderEntry> list) {
        this.name = string;
        this.pathProvider = packOutput.createPathProvider(PackOutput.Target.DATA_PACK, "loot_tables");
        this.subProviders = list;
        this.requiredTables = set;
    }

    public void run(CachedOutput cachedOutput) {
        Map<ResourceLocation, LootTable> map = Maps.newHashMap();
        this.subProviders.forEach((subProviderEntry) -> {
            ((LootTableSubProvider)subProviderEntry.provider().get()).generate((resourceLocation, builder) -> {
                if (map.put(resourceLocation, builder.setParamSet(subProviderEntry.paramSet).build()) != null) {
                    throw new IllegalStateException("Duplicate loot table " + resourceLocation);
                }
            });
        });
        LootContextParamSet var10002 = LootContextParamSets.ALL_PARAMS;
        Function var10003 = (resourceLocationx) -> {
            return null;
        };
        Objects.requireNonNull(map);
        ValidationContext validationContext = new ValidationContext(var10002, var10003, map::get);
        Set<ResourceLocation> set = Sets.difference(this.requiredTables, map.keySet());
        Iterator var5 = set.iterator();

        while(var5.hasNext()) {
            ResourceLocation resourceLocation = (ResourceLocation)var5.next();
            validationContext.reportProblem("Missing built-in table: " + resourceLocation);
        }

        map.forEach((resourceLocationx, lootTable) -> {
            LootTables.validate(validationContext, resourceLocationx, lootTable);
        });
        Multimap<String, String> multimap = validationContext.getProblems();
        if (!multimap.isEmpty()) {
            multimap.forEach((string, string2) -> {
                LOGGER.warn((String)"Found validation problem in {}: {}", (Object)string, (Object)string2);
            });
            throw new IllegalStateException("Failed to validate loot tables, see logs");
        } else {
            map.forEach((resourceLocationx, lootTable) -> {
                Path path = this.pathProvider.json(resourceLocationx);

                try {
                    DataProvider.saveStable(cachedOutput, LootTables.serialize(lootTable), path);
                } catch (IOException var6) {
                    LOGGER.error((String)"Couldn't save loot table {}", (Object)path, (Object)var6);
                }

            });
        }
    }

    public String getName() {
        return this.name;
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

