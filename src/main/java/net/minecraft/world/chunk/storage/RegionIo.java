package net.minecraft.world.chunk.storage;

import com.google.common.collect.Maps;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Map;
import javax.annotation.Nullable;

public class RegionIo {
    private static final Map<File, RegionFile> REGION_FILES = Maps.newHashMap();

    public static synchronized RegionFile getRegionFile(File file, int i, int j) {
        File file2 = new File(file, "region");
        File file3 = new File(file2, "r." + (i >> 5) + "." + (j >> 5) + ".mca");
        RegionFile regionFile = REGION_FILES.get(file3);
        if (regionFile != null) {
            return regionFile;
        }

        if (!file2.exists()) {
            file2.mkdirs();
        }

        if (REGION_FILES.size() >= 256) {
            flush();
        }

        RegionFile regionFile2 = new RegionFile(file3);
        REGION_FILES.put(file3, regionFile2);
        return regionFile2;
    }

    public static synchronized RegionFile getRegionFileIfWorldExists(File file, int i, int j) {
        File file2 = new File(file, "region");
        File file3 = new File(file2, "r." + (i >> 5) + "." + (j >> 5) + ".mca");
        RegionFile regionFile = REGION_FILES.get(file3);
        if (regionFile != null) {
            return regionFile;
        }

        if (file2.exists() && file3.exists()) {
            if (REGION_FILES.size() >= 256) {
                flush();
            }

            RegionFile regionFile2 = new RegionFile(file3);
            REGION_FILES.put(file3, regionFile2);
            return regionFile2;
        } else {
            return null;
        }
    }

    public static synchronized void flush() {
        for (RegionFile regionFile : REGION_FILES.values()) {
            try {
                if (regionFile != null) {
                    regionFile.close();
                }
            } catch (IOException iOException) {
                iOException.printStackTrace();
            }
        }

        REGION_FILES.clear();
    }

    @Nullable
    public static DataInputStream getChunkInputStream(File file, int i, int j) {
        RegionFile regionFile = getRegionFile(file, i, j);
        return regionFile.getChunkInputStream(i & 31, j & 31);
    }

    @Nullable
    public static DataOutputStream getChunkOutputStream(File file, int i, int j) {
        RegionFile regionFile = getRegionFile(file, i, j);
        return regionFile.getChunkOutputStream(i & 31, j & 31);
    }

    public static boolean hasChunkData(File file, int i, int j) {
        RegionFile regionFile = getRegionFileIfWorldExists(file, i, j);
        return regionFile != null ? regionFile.hasChunkData(i & 31, j & 31) : false;
    }
}

