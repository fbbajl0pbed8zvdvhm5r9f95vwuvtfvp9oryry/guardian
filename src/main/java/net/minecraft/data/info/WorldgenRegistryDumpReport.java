package net.minecraft.data.info;

import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Encoder;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import org.slf4j.Logger;

public class WorldgenRegistryDumpReport implements DataProvider {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final DataGenerator generator;

    public WorldgenRegistryDumpReport(DataGenerator dataGenerator) {
        this.generator = dataGenerator;
    }

    public void run(CachedOutput cachedOutput) {
        RegistryAccess registryAccess = (RegistryAccess)RegistryAccess.BUILTIN.get();
        DynamicOps<JsonElement> dynamicOps = RegistryOps.create(JsonOps.INSTANCE, registryAccess);
        RegistryAccess.knownRegistries().forEach((registryData) -> {
            this.dumpRegistryCap(cachedOutput, registryAccess, dynamicOps, registryData);
        });
    }

    private <T> void dumpRegistryCap(CachedOutput cachedOutput, RegistryAccess registryAccess, DynamicOps<JsonElement> dynamicOps, RegistryAccess.RegistryData<T> registryData) {
        ResourceKey<? extends Registry<T>> resourceKey = registryData.key();
        Registry<T> registry = registryAccess.ownedRegistryOrThrow(resourceKey);
        DataGenerator.PathProvider pathProvider = this.generator.createPathProvider(DataGenerator.Target.REPORTS, resourceKey.location().getPath());
        Iterator var8 = registry.entrySet().iterator();

        while(var8.hasNext()) {
            Map.Entry<ResourceKey<T>, T> entry = (Map.Entry)var8.next();
            dumpValue(pathProvider.json(((ResourceKey)entry.getKey()).location()), cachedOutput, dynamicOps, registryData.codec(), entry.getValue());
        }

    }

    private static <E> void dumpValue(Path path, CachedOutput cachedOutput, DynamicOps<JsonElement> dynamicOps, Encoder<E> encoder, E object) {
        try {
            Optional<JsonElement> optional = encoder.encodeStart(dynamicOps, object).resultOrPartial((string) -> {
                LOGGER.error((String)"Couldn't serialize element {}: {}", (Object)path, (Object)string);
            });
            if (optional.isPresent()) {
                DataProvider.saveStable(cachedOutput, (JsonElement)optional.get(), path);
            }
        } catch (IOException var6) {
            LOGGER.error((String)"Couldn't save element {}", (Object)path, (Object)var6);
        }

    }

    public String getName() {
        return "Worldgen";
    }
}

