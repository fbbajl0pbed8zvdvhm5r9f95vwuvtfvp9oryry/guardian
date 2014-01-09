package net.minecraft.world.chunk.storage;

import com.google.common.collect.Maps;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Map;

public class RegionIo {
    private static final Map REGION_FILES = Maps.newHashMap();

    public static synchronized RegionFile getRegionFile(File var0, int var1, int var2) {
        File var3 = new File(var0, "region");
        File var4 = new File(var3, "r." + (var1 >> 5) + "." + (var2 >> 5) + ".mca");
        RegionFile var5 = (RegionFile)REGION_FILES.get(var4);
        if (var5 != null) {
            return var5;
        }

        if (!var3.exists()) {
            var3.mkdirs();
        }

        if (REGION_FILES.size() >= 256) {
            flush();
        }

        RegionFile var6 = new RegionFile(var4);
        REGION_FILES.put(var4, var6);
        return var6;
    }

    public static synchronized void flush() {
        for (RegionFile var1 : REGION_FILES.values()) {
            try {
                if (var1 != null) {
                    var1.close();
                }
            } catch (IOException var3) {
                var3.printStackTrace();
            }
        }

        REGION_FILES.clear();
    }

    public static DataInputStream getChunkInputStream(File var0, int var1, int var2) {
        RegionFile var3 = getRegionFile(var0, var1, var2);
        return var3.getChunkInputStream(var1 & 31, var2 & 31);
    }

    public static DataOutputStream getChunkOutputStream(File var0, int var1, int var2) {
        RegionFile var3 = getRegionFile(var0, var1, var2);
        return var3.getChunkOutputStream(var1 & 31, var2 & 31);
    }
}

