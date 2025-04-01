package net.minecraft.server.level;

import com.google.gson.JsonElement;
import com.google.gson.stream.JsonWriter;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import javax.annotation.CheckReturnValue;
import net.minecraft.FileUtil;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.DataProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.TheGame;
import net.minecraft.server.packs.GeneratedMarkerMetadataSection;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.mines.MineSpawnStrategy;
import net.minecraft.world.level.mines.SpecialMine;
import net.minecraft.world.level.mines.WorldEffect;
import net.minecraft.world.level.mines.WorldEffects;
import net.minecraft.world.level.mines.WorldGenBuilder;
import net.minecraft.world.level.mines.WorldGenEffect;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.ServerLevelData;
import org.slf4j.Logger;

public class DimensionGenerator {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final String LEVEL_PREFIX = "level";

    public static DimensionGenerator.GeneratedDimension generateDimension(TheGame theGame, List<WorldEffect> list, Optional<SpecialMine> optional) {
        ServerLevelData serverLevelData = theGame.getWorldData().overworldData();
        int i = serverLevelData.incrementAndGetLevelCount();
        ResourceLocation resourceLocation = ResourceLocation.withDefaultNamespace("level" + i);
        Path path = theGame.server().getWorldPath(LevelResource.DATAPACK_DIR).resolve(resourceLocation.getPath());
        Component component = Component.translatable("minecraftlike.pack_name", i);
        RegistryOps<JsonElement> registryOps = theGame.registryAccess().createSerializationContext(JsonOps.INSTANCE);
        List<CompletableFuture<?>> list2 = new ArrayList<>();
        list2.add(
            save(
                new DimensionGenerator.DimensionPackMetadata(new PackMetadataSection(component, 71, Optional.empty()), new GeneratedMarkerMetadataSection()),
                DimensionGenerator.DimensionPackMetadata.CODEC,
                registryOps,
                path.resolve("pack.mcmeta")
            )
        );
        Path path2 = path.resolve("data").resolve(resourceLocation.getNamespace());
        Holder<DimensionType> holder = theGame.registryAccess().getOrThrow(BuiltinDimensionTypes.GENERATED);
        WorldGenBuilder worldGenBuilder = new WorldGenBuilder(theGame.registryAccess());
        WorldEffects.componentsOfType(list, WorldGenEffect.class).forEach(worldGenEffect -> worldGenEffect.modifyWorld(worldGenBuilder));
        Optional<DimensionType> optional2 = worldGenBuilder.createDimensionType(holder.value());
        ResourceKey<DimensionType> resourceKey;
        if (optional2.isEmpty()) {
            resourceKey = holder.unwrapKey().get();
        } else {
            DimensionType dimensionType = optional2.get();
            Path path3 = path2.resolve("dimension_type").resolve(resourceLocation.getPath() + ".json");
            list2.add(save(dimensionType, DimensionType.DIRECT_CODEC, registryOps, path3));
            resourceKey = ResourceKey.create(Registries.DIMENSION_TYPE, resourceLocation);
        }

        for (WorldGenBuilder.ModifiedBiome modifiedBiome : worldGenBuilder.createModifiedBiomes(
            theGame.registryAccess().lookupOrThrow(Registries.BIOME), resourceLocation.getPath()
        )) {
            list2.add(
                save(
                    modifiedBiome.biome(),
                    Biome.DIRECT_CODEC,
                    registryOps,
                    path2.resolve("worldgen").resolve("biome").resolve(modifiedBiome.modified().location().getPath() + ".json")
                )
            );
        }

        Path path4 = path2.resolve("dimension").resolve(resourceLocation.getPath() + ".json");
        list2.add(
            save(
                new DimensionGenerator.FakeLevelStem(resourceKey, Optional.empty(), list, optional, worldGenBuilder.spawnStrategy()),
                DimensionGenerator.FakeLevelStem.CODEC,
                registryOps,
                path4
            )
        );
        return new DimensionGenerator.GeneratedDimension(
            ResourceKey.create(Registries.LEVEL_STEM, resourceLocation), () -> CompletableFuture.allOf(list2.toArray(new CompletableFuture[0])).join()
        );
    }

    @CheckReturnValue
    private static <T> CompletableFuture<?> save(T object, Codec<T> codec, RegistryOps<JsonElement> registryOps, Path path) {
        return CompletableFuture.runAsync(() -> {
            try {
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                DataResult<JsonElement> dataResult = codec.encodeStart(registryOps, object);
                if (dataResult.isError()) {
                    LOGGER.error("Failed to encode entry {}: {}", path, dataResult.error());
                    return;
                }

                try (JsonWriter jsonWriter = new JsonWriter(new OutputStreamWriter(byteArrayOutputStream, StandardCharsets.UTF_8))) {
                    jsonWriter.setSerializeNulls(false);
                    jsonWriter.setIndent("  ");
                    GsonHelper.writeValue(jsonWriter, dataResult.getOrThrow(), DataProvider.KEY_COMPARATOR);
                }

                FileUtil.createDirectoriesSafe(path.getParent());
                Files.write(path, byteArrayOutputStream.toByteArray());
            } catch (IOException iOException) {
                LOGGER.error("Failed to save file to {}", path, iOException);
            }
        }, Util.backgroundExecutor().forName("saveDimension"));
    }

    record DimensionPackMetadata(PackMetadataSection pack, GeneratedMarkerMetadataSection generated) {
        public static final Codec<DimensionGenerator.DimensionPackMetadata> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    PackMetadataSection.CODEC.fieldOf("pack").forGetter(DimensionGenerator.DimensionPackMetadata::pack),
                    GeneratedMarkerMetadataSection.CODEC.fieldOf("generated").forGetter(DimensionGenerator.DimensionPackMetadata::generated)
                )
                .apply(instance, DimensionGenerator.DimensionPackMetadata::new)
        );
    }

    record FakeLevelStem(
        ResourceKey<DimensionType> type, Optional<ChunkGenerator> generator, List<WorldEffect> effects, Optional<SpecialMine> mine, MineSpawnStrategy spawn
    ) {
        public static final Codec<DimensionGenerator.FakeLevelStem> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    ResourceKey.codec(Registries.DIMENSION_TYPE).fieldOf("type").forGetter(DimensionGenerator.FakeLevelStem::type),
                    ChunkGenerator.CODEC.optionalFieldOf("generator").forGetter(DimensionGenerator.FakeLevelStem::generator),
                    WorldEffect.CODEC.listOf().fieldOf("effects").forGetter(DimensionGenerator.FakeLevelStem::effects),
                    SpecialMine.CODEC.optionalFieldOf("mine").forGetter(DimensionGenerator.FakeLevelStem::mine),
                    MineSpawnStrategy.CODEC.fieldOf("spawn").forGetter(DimensionGenerator.FakeLevelStem::spawn)
                )
                .apply(instance, DimensionGenerator.FakeLevelStem::new)
        );
    }

    public record GeneratedDimension(ResourceKey<LevelStem> id, Runnable synchronize) {
    }
}

