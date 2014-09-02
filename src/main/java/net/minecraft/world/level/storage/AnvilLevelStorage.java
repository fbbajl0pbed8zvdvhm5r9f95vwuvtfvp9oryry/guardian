package net.minecraft.world.level.storage;

import com.google.common.collect.Lists;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4705;
import net.minecraft.client.ClientException;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.util.ProgressListener;
import net.minecraft.world.AnvilWorldSaveHandler;
import net.minecraft.world.LayeredBiomeSource;
import net.minecraft.world.SaveHandler;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.SingletonBiomeSource;
import net.minecraft.world.chunk.RegionFileFormat;
import net.minecraft.world.chunk.RegionIo;
import net.minecraft.world.level.LevelGeneratorType;
import net.minecraft.world.level.LevelProperties;
import net.minecraft.world.level.class_1201;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AnvilLevelStorage extends LevelStorage {
    private static final Logger LOGGER = LogManager.getLogger();

    public AnvilLevelStorage(File var1) {
        super(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String getFormat() {
        return "Anvil";
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getLevelList() {
        if (this.file != null && this.file.exists() && this.file.isDirectory()) {
            ArrayList var1 = Lists.newArrayList();
            File[] var2 = this.file.listFiles();

            for (File var6 : var2) {
                if (var6.isDirectory()) {
                    String var7 = var6.getName();
                    LevelProperties var8 = this.getLevelProperties(var7);
                    if (var8 != null && (var8.getVersion() == 19132 || var8.getVersion() == 19133)) {
                        boolean var9 = var8.getVersion() != this.getCurrentVersion();
                        String var10 = var8.getLevelName();
                        if (StringUtils.isEmpty(var10)) {
                            var10 = var7;
                        }

                        long var11 = 0L;
                        var1.add(
                            new LevelSummary(var7, var10, var8.getLastPlayed(), var11, var8.getGamemode(), var9, var8.isHardcore(), var8.areCheatsEnabled())
                        );
                    }
                }
            }

            return var1;
        } else {
            throw new ClientException("Unable to read or access folder where game worlds are saved!");
        }
    }

    protected int getCurrentVersion() {
        return 19133;
    }

    @Override
    public void clearAll() {
        RegionIo.clearRegionFormats();
    }

    @Override
    public SaveHandler createSaveHandler(String var1, boolean var2) {
        return new AnvilWorldSaveHandler(this.file, var1, var2);
    }

    @Override
    public boolean needsConversion(String var1) {
        LevelProperties var2 = this.getLevelProperties(var1);
        return var2 != null && var2.getVersion() != this.getCurrentVersion();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isConvertible(String var1) {
        LevelProperties var2 = this.getLevelProperties(var1);
        return var2 != null && var2.getVersion() == 19132;
    }

    @Override
    public boolean convert(String var1, ProgressListener var2) {
        var2.setProgressPercentage(0);
        ArrayList var3 = Lists.newArrayList();
        ArrayList var4 = Lists.newArrayList();
        ArrayList var5 = Lists.newArrayList();
        File var6 = new File(this.file, var1);
        File var7 = new File(var6, "DIM-1");
        File var8 = new File(var6, "DIM1");
        LOGGER.info("Scanning folders...");
        this.addRegionFiles(var6, var3);
        if (var7.exists()) {
            this.addRegionFiles(var7, var4);
        }

        if (var8.exists()) {
            this.addRegionFiles(var8, var5);
        }

        int var9 = var3.size() + var4.size() + var5.size();
        LOGGER.info("Total conversion count is " + var9);
        LevelProperties var10 = this.getLevelProperties(var1);
        LayeredBiomeSource var11 = null;
        if (var10.getGeneratorType() == LevelGeneratorType.FLAT) {
            var11 = new SingletonBiomeSource(Biome.PLAINS, 0.5F);
        } else {
            var11 = new LayeredBiomeSource(var10.getSeed(), var10.getGeneratorType(), var10.getGeneratorOptions());
        }

        this.convertRegions(new File(var6, "region"), var3, var11, 0, var9, var2);
        this.convertRegions(new File(var7, "region"), var4, new SingletonBiomeSource(Biome.HELL, 0.0F), var3.size(), var9, var2);
        this.convertRegions(new File(var8, "region"), var5, new SingletonBiomeSource(Biome.THE_END, 0.0F), var3.size() + var4.size(), var9, var2);
        var10.setVersion(19133);
        if (var10.getGeneratorType() == LevelGeneratorType.DEFAULT_1_1) {
            var10.setLevelGeneratorType(LevelGeneratorType.DEFAULT);
        }

        this.makeMcrLevelDatBackup(var1);
        SaveHandler var12 = this.createSaveHandler(var1, false);
        var12.saveWorld(var10);
        return true;
    }

    private void makeMcrLevelDatBackup(String var1) {
        File var2 = new File(this.file, var1);
        if (!var2.exists()) {
            LOGGER.warn("Unable to create level.dat_mcr backup");
        } else {
            File var3 = new File(var2, "level.dat");
            if (!var3.exists()) {
                LOGGER.warn("Unable to create level.dat_mcr backup");
            } else {
                File var4 = new File(var2, "level.dat_mcr");
                if (!var3.renameTo(var4)) {
                    LOGGER.warn("Unable to create level.dat_mcr backup");
                }
            }
        }
    }

    private void convertRegions(File var1, Iterable var2, LayeredBiomeSource var3, int var4, int var5, ProgressListener var6) {
        for (File var8 : var2) {
            this.convertRegion(var1, var8, var3, var4, var5, var6);
            var4++;
            int var9 = (int)Math.round(100.0 * var4 / var5);
            var6.setProgressPercentage(var9);
        }
    }

    private void convertRegion(File var1, File var2, LayeredBiomeSource var3, int var4, int var5, ProgressListener var6) {
        try {
            String var7 = var2.getName();
            RegionFileFormat var8 = new RegionFileFormat(var2);
            RegionFileFormat var9 = new RegionFileFormat(new File(var1, var7.substring(0, var7.length() - ".mcr".length()) + ".mca"));

            for (int var10 = 0; var10 < 32; var10++) {
                for (int var11 = 0; var11 < 32; var11++) {
                    if (var8.chunkExists(var10, var11) && !var9.chunkExists(var10, var11)) {
                        DataInputStream var12 = var8.getChunkInputStream(var10, var11);
                        if (var12 == null) {
                            LOGGER.warn("Failed to fetch input stream");
                        } else {
                            NbtCompound var13 = NbtIo.read(var12);
                            var12.close();
                            NbtCompound var14 = var13.getCompound("Level");
                            class_1201 var15 = AlphaChunkIo.method_3955(var14);
                            NbtCompound var16 = new NbtCompound();
                            NbtCompound var17 = new NbtCompound();
                            var16.put("Level", var17);
                            AlphaChunkIo.method_3956(var15, var17, var3);
                            DataOutputStream var18 = var9.getChunkOutputStream(var10, var11);
                            NbtIo.write(var16, var18);
                            var18.close();
                        }
                    }
                }

                int var20 = (int)Math.round(100.0 * (var4 * 1024) / (var5 * 1024));
                int var21 = (int)Math.round(100.0 * ((var10 + 1) * 32 + var4 * 1024) / (var5 * 1024));
                if (var21 > var20) {
                    var6.setProgressPercentage(var21);
                }
            }

            var8.close();
            var9.close();
        } catch (IOException var19) {
            var19.printStackTrace();
        }
    }

    private void addRegionFiles(File var1, Collection var2) {
        File var3 = new File(var1, "region");
        File[] var4 = var3.listFiles(new class_4705(this));
        if (var4 != null) {
            Collections.addAll(var2, var4);
        }
    }
}

