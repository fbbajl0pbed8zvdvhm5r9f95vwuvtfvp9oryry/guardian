package net.minecraft.world.level.storage;

import com.google.common.collect.Lists;
import com.mojang.datafixers.DataFixer;
import java.io.DataInputStream;
import java.io.DataOutput;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.MinecraftServer;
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
import net.minecraft.world.level.levelgen.OverworldGeneratorSettings;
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
        LOGGER.info((String)"Total conversion count is {}", (Object)i);
        LevelData levelData = LevelStorageSource.getDataTagFor(path, dataFixer, string);
        BiomeSourceType<FixedBiomeSourceSettings, FixedBiomeSource> biomeSourceType = BiomeSourceType.FIXED;
        BiomeSourceType<OverworldBiomeSourceSettings, OverworldBiomeSource> biomeSourceType2 = BiomeSourceType.VANILLA_LAYERED;
        BiomeSource biomeSource2;
        if (levelData != null && levelData.getGeneratorType() == LevelType.FLAT) {
            biomeSource2 = biomeSourceType.create(((FixedBiomeSourceSettings)biomeSourceType.createSettings()).setBiome(Biomes.PLAINS));
        } else {
            biomeSource2 = biomeSourceType2.create(((OverworldBiomeSourceSettings)biomeSourceType2.createSettings()).setLevelData(levelData).setGeneratorSettings((OverworldGeneratorSettings)ChunkGeneratorType.SURFACE.createSettings()));
        }

        convertRegions(new File(file, "region"), list, biomeSource2, 0, i, progressListener);
        convertRegions(new File(file2, "region"), list2, biomeSourceType.create(((FixedBiomeSourceSettings)biomeSourceType.createSettings()).setBiome(Biomes.NETHER)), list.size(), i, progressListener);
        convertRegions(new File(file3, "region"), list3, biomeSourceType.create(((FixedBiomeSourceSettings)biomeSourceType.createSettings()).setBiome(Biomes.THE_END)), list.size() + list2.size(), i, progressListener);
        levelData.setVersion(19133);
        if (levelData.getGeneratorType() == LevelType.NORMAL_1_1) {
            levelData.setGenerator(LevelType.NORMAL);
        }

        makeMcrLevelDatBackup(path, string);
        LevelStorage levelStorage = LevelStorageSource.selectLevel(path, dataFixer, string, (MinecraftServer)null);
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
        Iterator var6 = iterable.iterator();

        while(var6.hasNext()) {
            File file2 = (File)var6.next();
            convertRegion(file, file2, biomeSource, i, j, progressListener);
            ++i;
            int k = (int)Math.round(100.0 * (double)i / (double)j);
            progressListener.progressStagePercentage(k);
        }

    }

    private static void convertRegion(File file, File file2, BiomeSource biomeSource, int i, int j, ProgressListener progressListener) {
        String string = file2.getName();

        try {
            RegionFile regionFile = new RegionFile(file2);
            Throwable var8 = null;

            try {
                RegionFile regionFile2 = new RegionFile(new File(file, string.substring(0, string.length() - ".mcr".length()) + ".mca"));
                Throwable var10 = null;

                try {
                    for(int k = 0; k < 32; ++k) {
                        int m;
                        for(m = 0; m < 32; ++m) {
                            ChunkPos chunkPos = new ChunkPos(k, m);
                            if (regionFile.hasChunk(chunkPos) && !regionFile2.hasChunk(chunkPos)) {
                                CompoundTag compoundTag3;
                                try {
                                    DataInputStream dataInputStream = regionFile.getChunkDataInputStream(chunkPos);
                                    Throwable var16 = null;

                                    try {
                                        if (dataInputStream == null) {
                                            LOGGER.warn((String)"Failed to fetch input stream for chunk {}", (Object)chunkPos);
                                            continue;
                                        }

                                        compoundTag3 = NbtIo.read(dataInputStream);
                                    } catch (Throwable var104) {
                                        var16 = var104;
                                        throw var104;
                                    } finally {
                                        if (dataInputStream != null) {
                                            if (var16 != null) {
                                                try {
                                                    dataInputStream.close();
                                                } catch (Throwable var101) {
                                                    var16.addSuppressed(var101);
                                                }
                                            } else {
                                                dataInputStream.close();
                                            }
                                        }

                                    }
                                } catch (IOException var106) {
                                    LOGGER.warn((String)"Failed to read data for chunk {}", (Object)chunkPos, (Object)var106);
                                    continue;
                                }

                                CompoundTag compoundTag4 = compoundTag3.getCompound("Level");
                                OldChunkStorage.OldLevelChunk oldLevelChunk = OldChunkStorage.load(compoundTag4);
                                CompoundTag compoundTag5 = new CompoundTag();
                                CompoundTag compoundTag6 = new CompoundTag();
                                compoundTag5.put("Level", compoundTag6);
                                OldChunkStorage.convertToAnvilFormat(oldLevelChunk, compoundTag6, biomeSource);
                                DataOutputStream dataOutputStream = regionFile2.getChunkDataOutputStream(chunkPos);
                                Throwable var20 = null;

                                try {
                                    NbtIo.write(compoundTag5, (DataOutput)dataOutputStream);
                                } catch (Throwable var102) {
                                    var20 = var102;
                                    throw var102;
                                } finally {
                                    if (dataOutputStream != null) {
                                        if (var20 != null) {
                                            try {
                                                dataOutputStream.close();
                                            } catch (Throwable var100) {
                                                var20.addSuppressed(var100);
                                            }
                                        } else {
                                            dataOutputStream.close();
                                        }
                                    }

                                }
                            }
                        }

                        m = (int)Math.round(100.0 * (double)(i * 1024) / (double)(j * 1024));
                        int n = (int)Math.round(100.0 * (double)((k + 1) * 32 + i * 1024) / (double)(j * 1024));
                        if (n > m) {
                            progressListener.progressStagePercentage(n);
                        }
                    }
                } catch (Throwable var107) {
                    var10 = var107;
                    throw var107;
                } finally {
                    if (regionFile2 != null) {
                        if (var10 != null) {
                            try {
                                regionFile2.close();
                            } catch (Throwable var99) {
                                var10.addSuppressed(var99);
                            }
                        } else {
                            regionFile2.close();
                        }
                    }

                }
            } catch (Throwable var109) {
                var8 = var109;
                throw var109;
            } finally {
                if (regionFile != null) {
                    if (var8 != null) {
                        try {
                            regionFile.close();
                        } catch (Throwable var98) {
                            var8.addSuppressed(var98);
                        }
                    } else {
                        regionFile.close();
                    }
                }

            }
        } catch (IOException var111) {
            LOGGER.error((String)"Failed to upgrade region file {}", (Object)file2, (Object)var111);
        }

    }

    private static void addRegionFiles(File file, Collection<File> collection) {
        File file2 = new File(file, "region");
        File[] files = file2.listFiles((filex, string) -> {
            return string.endsWith(".mcr");
        });
        if (files != null) {
            Collections.addAll(collection, files);
        }

    }
}

