package net.minecraft.world.level.storage;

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
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.util.ProgressListener;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelType;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.BiomeSourceType;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.biome.FixedBiomeSourceSettings;
import net.minecraft.world.level.biome.OverworldBiomeSource;
import net.minecraft.world.level.biome.OverworldBiomeSourceSettings;
import net.minecraft.world.level.chunk.ChunkGeneratorType;
import net.minecraft.world.level.chunk.storage.OldChunkStorage;
import net.minecraft.world.level.chunk.storage.RegionFile;
import net.minecraft.world.level.dimension.DimensionType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class McRegionUpgrader {
    private static final Logger LOGGER = LogManager.getLogger();

    static boolean convertLevel(Path path, DataFixer dataFixer, String string, ProgressListener progressListener) {
        progressListener.progressStagePercentage(0);
        List<File> list = Lists.newArrayList();
        List<File> list2 = Lists.newArrayList();
        List<File> list3 = Lists.newArrayList();
        File file = new File(path.toFile(), string);
        File file2 = DimensionType.NETHER.getStorageFolder(file);
        File file3 = DimensionType.THE_END.getStorageFolder(file);
        LOGGER.info("Scanning folders...");
        addRegionFiles(file, list);
        if (file2.exists()) {
            addRegionFiles(file2, list2);
        }

        if (file3.exists()) {
            addRegionFiles(file3, list3);
        }

        int i = list.size() + list2.size() + list3.size();
        LOGGER.info("Total conversion count is {}", i);
        LevelData levelData = LevelStorageSource.getDataTagFor(path, dataFixer, string);
        BiomeSourceType<FixedBiomeSourceSettings, FixedBiomeSource> biomeSourceType = BiomeSourceType.FIXED;
        BiomeSourceType<OverworldBiomeSourceSettings, OverworldBiomeSource> biomeSourceType2 = BiomeSourceType.VANILLA_LAYERED;
        BiomeSource biomeSource;
        if (levelData != null && levelData.getGeneratorType() == LevelType.FLAT) {
            biomeSource = biomeSourceType.create(biomeSourceType.createSettings().setBiome(Biomes.PLAINS));
        } else {
            biomeSource = biomeSourceType2.create(
                biomeSourceType2.createSettings().setLevelData(levelData).setGeneratorSettings(ChunkGeneratorType.SURFACE.createSettings())
            );
        }

        convertRegions(new File(file, "region"), list, biomeSource, 0, i, progressListener);
        convertRegions(
            new File(file2, "region"),
            list2,
            biomeSourceType.create(biomeSourceType.createSettings().setBiome(Biomes.NETHER)),
            list.size(),
            i,
            progressListener
        );
        convertRegions(
            new File(file3, "region"),
            list3,
            biomeSourceType.create(biomeSourceType.createSettings().setBiome(Biomes.THE_END)),
            list.size() + list2.size(),
            i,
            progressListener
        );
        levelData.setVersion(19133);
        if (levelData.getGeneratorType() == LevelType.NORMAL_1_1) {
            levelData.setGenerator(LevelType.NORMAL);
        }

        makeMcrLevelDatBackup(path, string);
        LevelStorage levelStorage = LevelStorageSource.selectLevel(path, dataFixer, string, null);
        levelStorage.saveLevelData(levelData);
        return true;
    }

    private static void makeMcrLevelDatBackup(Path path, String string) {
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

    private static void convertRegions(File file, Iterable<File> iterable, BiomeSource biomeSource, int i, int j, ProgressListener progressListener) {
        for (File file2 : iterable) {
            convertRegion(file, file2, biomeSource, i, j, progressListener);
            i++;
            int k = (int)Math.round(100.0 * i / j);
            progressListener.progressStagePercentage(k);
        }
    }

    private static void convertRegion(File file, File file2, BiomeSource biomeSource, int i, int j, ProgressListener progressListener) {
        String string = file2.getName();

        try (
            RegionFile regionFile = new RegionFile(file2);
            RegionFile regionFile2 = new RegionFile(new File(file, string.substring(0, string.length() - ".mcr".length()) + ".mca"));
        ) {
            for (int k = 0; k < 32; k++) {
                for (int l = 0; l < 32; l++) {
                    ChunkPos chunkPos = new ChunkPos(k, l);
                    if (regionFile.hasChunk(chunkPos) && !regionFile2.hasChunk(chunkPos)) {
                        CompoundTag compoundTag;
                        try (DataInputStream dataInputStream = regionFile.getChunkDataInputStream(chunkPos)) {
                            if (dataInputStream == null) {
                                LOGGER.warn("Failed to fetch input stream for chunk {}", chunkPos);
                                continue;
                            }

                            compoundTag = NbtIo.read(dataInputStream);
                        } catch (IOException iOException) {
                            LOGGER.warn("Failed to read data for chunk {}", chunkPos, iOException);
                            continue;
                        }

                        CompoundTag compoundTag4 = compoundTag.getCompound("Level");
                        OldChunkStorage.OldLevelChunk oldLevelChunk = OldChunkStorage.load(compoundTag4);
                        CompoundTag compoundTag5 = new CompoundTag();
                        CompoundTag compoundTag6 = new CompoundTag();
                        compoundTag5.put("Level", compoundTag6);
                        OldChunkStorage.convertToAnvilFormat(oldLevelChunk, compoundTag6, biomeSource);

                        try (DataOutputStream dataOutputStream = regionFile2.getChunkDataOutputStream(chunkPos)) {
                            NbtIo.write(compoundTag5, dataOutputStream);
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

    private static void addRegionFiles(File file, Collection<File> collection) {
        File file2 = new File(file, "region");
        File[] files = file2.listFiles((filex, string) -> string.endsWith(".mcr"));
        if (files != null) {
            Collections.addAll(collection, files);
        }
    }
}

