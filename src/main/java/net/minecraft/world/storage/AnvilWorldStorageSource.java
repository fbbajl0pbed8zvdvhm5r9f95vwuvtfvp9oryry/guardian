package net.minecraft.world.storage;

import com.google.common.collect.Lists;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FilenameFilter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.datafix.DataFixerUpper;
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
import net.minecraft.world.chunk.storage.RegionIo;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.gen.chunk.ChunkGeneratorType;
import net.minecraft.world.storage.exception.WorldStorageException;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AnvilWorldStorageSource extends AlphaWorldStorageSource {
    private static final Logger LOGGER = LogManager.getLogger();

    public AnvilWorldStorageSource(Path path, Path path2, DataFixerUpper dataFixerUpper) {
        super(path, path2, dataFixerUpper);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String getName() {
        return "Anvil";
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List<WorldSaveInfo> getAll() throws WorldStorageException {
        if (!Files.isDirectory(this.dir)) {
            throw new WorldStorageException(new TranslatableText("selectWorld.load_folder_access").getString());
        }

        List<WorldSaveInfo> list = Lists.newArrayList();
        File[] files = this.dir.toFile().listFiles();

        for (File file : files) {
            if (file.isDirectory()) {
                String string = file.getName();
                WorldData worldData = this.getData(string);
                if (worldData != null && (worldData.getVersion() == 19132 || worldData.getVersion() == 19133)) {
                    boolean bl = worldData.getVersion() != this.getVersion();
                    String string2 = worldData.getName();
                    if (StringUtils.isEmpty(string2)) {
                        string2 = string;
                    }

                    long l = 0L;
                    list.add(new WorldSaveInfo(worldData, string, string2, 0L, bl));
                }
            }
        }

        return list;
    }

    protected int getVersion() {
        return 19133;
    }

    @Override
    public WorldStorage get(String string, @Nullable MinecraftServer minecraftServer) {
        return new AnvilWorldStorage(this.dir.toFile(), string, minecraftServer, this.datafixer);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void flush() {
        RegionIo.flush();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isConvertible(String string) {
        WorldData worldData = this.getData(string);
        return worldData != null && worldData.getVersion() == 19132;
    }

    @Override
    public boolean needsConversion(String string) {
        WorldData worldData = this.getData(string);
        return worldData != null && worldData.getVersion() != this.getVersion();
    }

    @Override
    public boolean convert(String string, ProgressListener progressListener) {
        progressListener.progressStagePercentage(0);
        List<File> list = Lists.newArrayList();
        List<File> list2 = Lists.newArrayList();
        List<File> list3 = Lists.newArrayList();
        File file = new File(this.dir.toFile(), string);
        File file2 = new File(file, "DIM-1");
        File file3 = new File(file, "DIM1");
        LOGGER.info("Scanning folders...");
        this.collectRegionFiles(file, list);
        if (file2.exists()) {
            this.collectRegionFiles(file2, list2);
        }

        if (file3.exists()) {
            this.collectRegionFiles(file3, list3);
        }

        int i = list.size() + list2.size() + list3.size();
        LOGGER.info("Total conversion count is {}", i);
        WorldData worldData = this.getData(string);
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

        this.convertRegionsToAnvil(new File(file, "region"), list, biomeSource, 0, i, progressListener);
        this.convertRegionsToAnvil(
            new File(file2, "region"), list2, biomeSourceType.create(biomeSourceType.createSettings().setBiome(Biomes.HELL)), list.size(), i, progressListener
        );
        this.convertRegionsToAnvil(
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

        this.createRegionDataBackup(string);
        WorldStorage worldStorage = this.get(string, null);
        worldStorage.saveData(worldData);
        return true;
    }

    private void createRegionDataBackup(String string) {
        File file = new File(this.dir.toFile(), string);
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

    private void convertRegionsToAnvil(File file, Iterable<File> iterable, BiomeSource biomeSource, int i, int j, ProgressListener progressListener) {
        for (File file2 : iterable) {
            this.convertRegionToAnvil(file, file2, biomeSource, i, j, progressListener);
            i++;
            int k = (int)Math.round(100.0 * i / j);
            progressListener.progressStagePercentage(k);
        }
    }

    private void convertRegionToAnvil(File file, File file2, BiomeSource biomeSource, int i, int j, ProgressListener progressListener) {
        try {
            String string = file2.getName();
            RegionFile regionFile = new RegionFile(file2);
            RegionFile regionFile2 = new RegionFile(new File(file, string.substring(0, string.length() - ".mcr".length()) + ".mca"));

            for (int k = 0; k < 32; k++) {
                for (int l = 0; l < 32; l++) {
                    if (regionFile.hasChunkData(k, l) && !regionFile2.hasChunkData(k, l)) {
                        DataInputStream dataInputStream = regionFile.getChunkInputStream(k, l);
                        if (dataInputStream == null) {
                            LOGGER.warn("Failed to fetch input stream");
                        } else {
                            NbtCompound nbtCompound = NbtIo.read(dataInputStream);
                            dataInputStream.close();
                            NbtCompound nbtCompound2 = nbtCompound.getCompound("Level");
                            RegionChunkConverter.RegionChunk regionChunk = RegionChunkConverter.loadChunk(nbtCompound2);
                            NbtCompound nbtCompound3 = new NbtCompound();
                            NbtCompound nbtCompound4 = new NbtCompound();
                            nbtCompound3.put("Level", nbtCompound4);
                            RegionChunkConverter.convertChunkToAnvil(regionChunk, nbtCompound4, biomeSource);
                            DataOutputStream dataOutputStream = regionFile2.getChunkOutputStream(k, l);
                            NbtIo.write(nbtCompound3, dataOutputStream);
                            dataOutputStream.close();
                        }
                    }
                }

                int m = (int)Math.round(100.0 * (i * 1024) / (j * 1024));
                int n = (int)Math.round(100.0 * ((k + 1) * 32 + i * 1024) / (j * 1024));
                if (n > m) {
                    progressListener.progressStagePercentage(n);
                }
            }

            regionFile.close();
            regionFile2.close();
        } catch (IOException iOException) {
            iOException.printStackTrace();
        }
    }

    private void collectRegionFiles(File file, Collection<File> collection) {
        File file2 = new File(file, "region");
        File[] files = file2.listFiles(new FilenameFilter() {
            @Override
            public boolean accept(File file, String string) {
                return string.endsWith(".mcr");
            }
        });
        if (files != null) {
            Collections.addAll(collection, files);
        }
    }
}

