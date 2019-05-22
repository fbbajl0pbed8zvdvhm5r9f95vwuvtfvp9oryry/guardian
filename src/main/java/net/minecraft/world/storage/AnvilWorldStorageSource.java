package net.minecraft.world.storage;

import com.google.common.collect.Lists;
import com.mojang.datafixers.DataFixer;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.WorldData;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.biome.source.BiomeSourceType;
import net.minecraft.world.biome.source.FixedBiomeSource;
import net.minecraft.world.biome.source.OverworldBiomeSource;
import net.minecraft.world.biome.source.settings.FixedBiomeSourceSettings;
import net.minecraft.world.biome.source.settings.LayeredBiomeSourceSettings;
import net.minecraft.world.chunk.storage.RegionChunkConverter;
import net.minecraft.world.chunk.storage.RegionFile;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.gen.chunk.ChunkGeneratorType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AnvilWorldStorageSource {
    private static final Logger LOGGER = LogManager.getLogger();

    static boolean m_49902149(Path path, DataFixer dataFixer, String string, ProgressListener progressListener) {
        progressListener.progressStagePercentage(0);
        List<File> list = Lists.newArrayList();
        List<File> list2 = Lists.newArrayList();
        List<File> list3 = Lists.newArrayList();
        File file = new File(path.toFile(), string);
        File file2 = DimensionType.NETHER.getDir(file);
        File file3 = DimensionType.THE_END.getDir(file);
        LOGGER.info("Scanning folders...");
        collectRegionFiles(file, list);
        if (file2.exists()) {
            collectRegionFiles(file2, list2);
        }

        if (file3.exists()) {
            collectRegionFiles(file3, list3);
        }

        int i = list.size() + list2.size() + list3.size();
        LOGGER.info("Total conversion count is {}", i);
        WorldData worldData = WorldStorageSource.m_74577467(path, dataFixer, string);
        BiomeSourceType<FixedBiomeSourceSettings, FixedBiomeSource> biomeSourceType = BiomeSourceType.FIXED;
        BiomeSourceType<LayeredBiomeSourceSettings, OverworldBiomeSource> biomeSourceType2 = BiomeSourceType.VANILLA_LAYERED;
        BiomeSource biomeSource;
        if (worldData != null && worldData.getGeneratorType() == WorldGeneratorType.FLAT) {
            biomeSource = biomeSourceType.create(biomeSourceType.createSettings().setBiome(Biomes.PLAINS));
        } else {
            biomeSource = biomeSourceType2.create(
                biomeSourceType2.createSettings().setWorldData(worldData).setGeneratorOptions(ChunkGeneratorType.SURFACE.createSettings())
            );
        }

        convertRegionsToAnvil(new File(file, "region"), list, biomeSource, 0, i, progressListener);
        convertRegionsToAnvil(
            new File(file2, "region"), list2, biomeSourceType.create(biomeSourceType.createSettings().setBiome(Biomes.HELL)), list.size(), i, progressListener
        );
        convertRegionsToAnvil(
            new File(file3, "region"),
            list3,
            biomeSourceType.create(biomeSourceType.createSettings().setBiome(Biomes.SKY)),
            list.size() + list2.size(),
            i,
            progressListener
        );
        worldData.setVersion(19133);
        if (worldData.getGeneratorType() == WorldGeneratorType.DEFAULT_1_1) {
            worldData.setGeneratorType(WorldGeneratorType.DEFAULT);
        }

        createRegionDataBackup(path, string);
        AlphaWorldStorage alphaWorldStorage = WorldStorageSource.m_49603994(path, dataFixer, string, null);
        alphaWorldStorage.m_22438379(worldData);
        return true;
    }

    private static void createRegionDataBackup(Path path, String string) {
        File file = new File(path.toFile(), string);
        if (!file.exists()) {
            LOGGER.warn("Unable to create level.dat_mcr backup");
        } else {
            File file2 = new File(file, "level.dat");
            if (!file2.exists()) {
                LOGGER.warn("Unable to create level.dat_mcr backup");
            } else {
                File file3 = new File(file, "level.dat_mcr");
                if (!file2.renameTo(file3)) {
                    LOGGER.warn("Unable to create level.dat_mcr backup");
                }
            }
        }
    }

    private static void convertRegionsToAnvil(File file, Iterable<File> iterable, BiomeSource biomeSource, int i, int j, ProgressListener progressListener) {
        for (File file2 : iterable) {
            convertRegionToAnvil(file, file2, biomeSource, i, j, progressListener);
            i++;
            int k = (int)Math.round(100.0 * i / j);
            progressListener.progressStagePercentage(k);
        }
    }

    private static void convertRegionToAnvil(File file, File file2, BiomeSource biomeSource, int i, int j, ProgressListener progressListener) {
        String string = file2.getName();

        try (
            RegionFile regionFile = new RegionFile(file2);
            RegionFile regionFile2 = new RegionFile(new File(file, string.substring(0, string.length() - ".mcr".length()) + ".mca"));
        ) {
            for (int k = 0; k < 32; k++) {
                for (int l = 0; l < 32; l++) {
                    ChunkPos chunkPos = new ChunkPos(k, l);
                    if (regionFile.hasChunkData(chunkPos) && !regionFile2.hasChunkData(chunkPos)) {
                        NbtCompound nbtCompound;
                        try (DataInputStream dataInputStream = regionFile.getChunkInputStream(chunkPos)) {
                            if (dataInputStream == null) {
                                LOGGER.warn("Failed to fetch input stream for chunk {}", chunkPos);
                                continue;
                            }

                            nbtCompound = NbtIo.read(dataInputStream);
                        } catch (IOException iOException) {
                            LOGGER.warn("Failed to read data for chunk {}", chunkPos, iOException);
                            continue;
                        }

                        NbtCompound nbtCompound4 = nbtCompound.getCompound("Level");
                        RegionChunkConverter.RegionChunk regionChunk = RegionChunkConverter.loadChunk(nbtCompound4);
                        NbtCompound nbtCompound5 = new NbtCompound();
                        NbtCompound nbtCompound6 = new NbtCompound();
                        nbtCompound5.put("Level", nbtCompound6);
                        RegionChunkConverter.convertChunkToAnvil(regionChunk, nbtCompound6, biomeSource);

                        try (DataOutputStream dataOutputStream = regionFile2.getChunkOutputStream(chunkPos)) {
                            NbtIo.write(nbtCompound5, dataOutputStream);
                        }
                    }
                }

                int m = (int)Math.round(100.0 * (i * 1024) / (j * 1024));
                int n = (int)Math.round(100.0 * ((k + 1) * 32 + i * 1024) / (j * 1024));
                if (n > m) {
                    progressListener.progressStagePercentage(n);
                }
            }
        } catch (IOException iOException2) {
            LOGGER.error("Failed to upgrade region file {}", file2, iOException2);
        }
    }

    private static void collectRegionFiles(File file, Collection<File> collection) {
        File file2 = new File(file, "region");
        File[] files = file2.listFiles((filex, string) -> string.endsWith(".mcr"));
        if (files != null) {
            Collections.addAll(collection, files);
        }
    }
}

