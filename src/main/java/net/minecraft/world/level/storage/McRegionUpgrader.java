package net.minecraft.world.level.storage;

import com.google.common.collect.Lists;
import java.io.DataInput;
import java.io.DataInputStream;
import java.io.DataOutput;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryReadOps;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.ProgressListener;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.DataPackConfig;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.biome.OverworldBiomeSource;
import net.minecraft.world.level.chunk.storage.OldChunkStorage;
import net.minecraft.world.level.chunk.storage.RegionFile;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class McRegionUpgrader {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final String MCREGION_EXTENSION = ".mcr";

    static boolean convertLevel(LevelStorageSource.LevelStorageAccess levelStorageAccess, ProgressListener progressListener) {
        progressListener.progressStagePercentage(0);
        List<File> list = Lists.newArrayList();
        List<File> list2 = Lists.newArrayList();
        List<File> list3 = Lists.newArrayList();
        File file = levelStorageAccess.getDimensionPath(Level.OVERWORLD);
        File file2 = levelStorageAccess.getDimensionPath(Level.NETHER);
        File file3 = levelStorageAccess.getDimensionPath(Level.END);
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
        RegistryAccess.RegistryHolder registryHolder = RegistryAccess.builtin();
        RegistryReadOps<Tag> registryReadOps = RegistryReadOps.createAndLoad(NbtOps.INSTANCE, (ResourceManager)ResourceManager.Empty.INSTANCE, registryHolder);
        WorldData worldData = levelStorageAccess.getDataTag(registryReadOps, DataPackConfig.DEFAULT);
        long l = worldData != null ? worldData.worldGenSettings().seed() : 0L;
        Registry<Biome> registry = registryHolder.registryOrThrow(Registry.BIOME_REGISTRY);
        Object biomeSource2;
        if (worldData != null && worldData.worldGenSettings().isFlatWorld()) {
            biomeSource2 = new FixedBiomeSource((Biome)registry.getOrThrow(Biomes.PLAINS));
        } else {
            biomeSource2 = new OverworldBiomeSource(l, false, false, registry);
        }

        convertRegions(registryHolder, new File(file, "region"), list, (BiomeSource)biomeSource2, 0, i, progressListener);
        convertRegions(registryHolder, new File(file2, "region"), list2, new FixedBiomeSource((Biome)registry.getOrThrow(Biomes.NETHER_WASTES)), list.size(), i, progressListener);
        convertRegions(registryHolder, new File(file3, "region"), list3, new FixedBiomeSource((Biome)registry.getOrThrow(Biomes.THE_END)), list.size() + list2.size(), i, progressListener);
        makeMcrLevelDatBackup(levelStorageAccess);
        levelStorageAccess.saveDataTag(registryHolder, worldData);
        return true;
    }

    private static void makeMcrLevelDatBackup(LevelStorageSource.LevelStorageAccess levelStorageAccess) {
        File file = levelStorageAccess.getLevelPath(LevelResource.LEVEL_DATA_FILE).toFile();
        if (!file.exists()) {
            LOGGER.warn("Unable to create level.dat_mcr backup");
        } else {
            File file2 = new File(file.getParent(), "level.dat_mcr");
            if (!file.renameTo(file2)) {
                LOGGER.warn("Unable to create level.dat_mcr backup");
            }

        }
    }

    private static void convertRegions(RegistryAccess.RegistryHolder registryHolder, File file, Iterable<File> iterable, BiomeSource biomeSource, int i, int j, ProgressListener progressListener) {
        Iterator var7 = iterable.iterator();

        while(var7.hasNext()) {
            File file2 = (File)var7.next();
            convertRegion(registryHolder, file, file2, biomeSource, i, j, progressListener);
            ++i;
            int k = (int)Math.round(100.0 * (double)i / (double)j);
            progressListener.progressStagePercentage(k);
        }

    }

    private static void convertRegion(RegistryAccess.RegistryHolder registryHolder, File file, File file2, BiomeSource biomeSource, int i, int j, ProgressListener progressListener) {
        String string = file2.getName();

        try {
            RegionFile regionFile = new RegionFile(file2, file, true);

            try {
                String var10005 = string.substring(0, string.length() - ".mcr".length());
                RegionFile regionFile2 = new RegionFile(new File(file, var10005 + ".mca"), file, true);

                try {
                    for(int k = 0; k < 32; ++k) {
                        int m;
                        for(m = 0; m < 32; ++m) {
                            ChunkPos chunkPos = new ChunkPos(k, m);
                            if (regionFile.hasChunk(chunkPos) && !regionFile2.hasChunk(chunkPos)) {
                                CompoundTag compoundTag3;
                                try {
                                    label141: {
                                        DataInputStream dataInputStream = regionFile.getChunkDataInputStream(chunkPos);

                                        label142: {
                                            try {
                                                if (dataInputStream == null) {
                                                    LOGGER.warn((String)"Failed to fetch input stream for chunk {}", (Object)chunkPos);
                                                    break label142;
                                                }

                                                compoundTag3 = NbtIo.read((DataInput)dataInputStream);
                                            } catch (Throwable var26) {
                                                if (dataInputStream != null) {
                                                    try {
                                                        dataInputStream.close();
                                                    } catch (Throwable var24) {
                                                        var26.addSuppressed(var24);
                                                    }
                                                }

                                                throw var26;
                                            }

                                            if (dataInputStream != null) {
                                                dataInputStream.close();
                                            }
                                            break label141;
                                        }

                                        if (dataInputStream != null) {
                                            dataInputStream.close();
                                        }
                                        continue;
                                    }
                                } catch (IOException var27) {
                                    LOGGER.warn((String)"Failed to read data for chunk {}", (Object)chunkPos, (Object)var27);
                                    continue;
                                }

                                CompoundTag compoundTag4 = compoundTag3.getCompound("Level");
                                OldChunkStorage.OldLevelChunk oldLevelChunk = OldChunkStorage.load(compoundTag4);
                                CompoundTag compoundTag5 = new CompoundTag();
                                CompoundTag compoundTag6 = new CompoundTag();
                                compoundTag5.put("Level", compoundTag6);
                                OldChunkStorage.convertToAnvilFormat(registryHolder, oldLevelChunk, compoundTag6, biomeSource);
                                DataOutputStream dataOutputStream = regionFile2.getChunkDataOutputStream(chunkPos);

                                try {
                                    NbtIo.write(compoundTag5, (DataOutput)dataOutputStream);
                                } catch (Throwable var25) {
                                    if (dataOutputStream != null) {
                                        try {
                                            dataOutputStream.close();
                                        } catch (Throwable var23) {
                                            var25.addSuppressed(var23);
                                        }
                                    }

                                    throw var25;
                                }

                                if (dataOutputStream != null) {
                                    dataOutputStream.close();
                                }
                            }
                        }

                        m = (int)Math.round(100.0 * (double)(i * 1024) / (double)(j * 1024));
                        int n = (int)Math.round(100.0 * (double)((k + 1) * 32 + i * 1024) / (double)(j * 1024));
                        if (n > m) {
                            progressListener.progressStagePercentage(n);
                        }
                    }
                } catch (Throwable var28) {
                    try {
                        regionFile2.close();
                    } catch (Throwable var22) {
                        var28.addSuppressed(var22);
                    }

                    throw var28;
                }

                regionFile2.close();
            } catch (Throwable var29) {
                try {
                    regionFile.close();
                } catch (Throwable var21) {
                    var29.addSuppressed(var21);
                }

                throw var29;
            }

            regionFile.close();
        } catch (IOException var30) {
            LOGGER.error((String)"Failed to upgrade region file {}", (Object)file2, (Object)var30);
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

