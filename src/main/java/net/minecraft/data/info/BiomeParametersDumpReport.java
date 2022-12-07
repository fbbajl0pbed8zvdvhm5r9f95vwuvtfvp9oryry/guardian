package net.minecraft.data.info;

import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Encoder;
import com.mojang.serialization.JsonOps;
import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import org.slf4j.Logger;

public class BiomeParametersDumpReport implements DataProvider {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Path topPath;
    private final CompletableFuture<HolderLookup.Provider> registries;

    public BiomeParametersDumpReport(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        this.topPath = output.getOutputFolder(PackOutput.Target.REPORTS).resolve("biome_parameters");
        this.registries = registries;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        return this.registries.thenCompose(provider -> {
            DynamicOps<JsonElement> dynamicOps = RegistryOps.create(JsonOps.INSTANCE, provider);
            HolderGetter<Biome> holderGetter = provider.lookupOrThrow(Registries.BIOME);
            return CompletableFuture.allOf(MultiNoiseBiomeSource.Preset.getPresets().map(pair -> {
                MultiNoiseBiomeSource multiNoiseBiomeSource = pair.getSecond().biomeSource(holderGetter, false);
                return dumpValue(this.createPath(pair.getFirst()), output, dynamicOps, MultiNoiseBiomeSource.CODEC, multiNoiseBiomeSource);
            }).toArray(CompletableFuture[]::new));
        });
    }

    private static <E> CompletableFuture<?> dumpValue(Path path, CachedOutput output, DynamicOps<JsonElement> ops, Encoder<E> encoder, E value) {
        Optional<JsonElement> optional = encoder.encodeStart(ops, value)
            .resultOrPartial(string -> LOGGER.error("Couldn't serialize element {}: {}", path, string));
        return optional.isPresent() ? DataProvider.saveStable(output, optional.get(), path) : CompletableFuture.completedFuture(null);
    }

    private Path createPath(ResourceLocation location) {
        return this.topPath.resolve(location.getNamespace()).resolve(location.getPath() + ".json");
    }

    /**
     * Gets a name for this provider, to use in logging.
     */
    @Override
    public final String getName() {
        return "Biome Parameters";
    }
}

