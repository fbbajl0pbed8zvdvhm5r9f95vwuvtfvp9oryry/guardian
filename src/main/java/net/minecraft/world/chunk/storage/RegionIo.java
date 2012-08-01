package net.minecraft.world.chunk.storage;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.lang.ref.Reference;
import java.lang.ref.SoftReference;
import java.util.HashMap;
import java.util.Map;

public class RegionIo {
    private static final Map REGION_FILES = new HashMap();

    public static synchronized RegionFile getRegionFile(File var0, int var1, int var2) {
        File var3 = new File(var0, "region");
        File var4 = new File(var3, "r." + (var1 >> 5) + "." + (var2 >> 5) + ".mca");
        Reference var5 = (Reference)REGION_FILES.get(var4);
        if (var5 != null) {
            RegionFile var6 = (RegionFile)var5.get();
            if (var6 != null) {
                return var6;
            }
        }

        if (!var3.exists()) {
            var3.mkdirs();
        }

        if (REGION_FILES.size() >= 256) {
            flush();
        }

        RegionFile var7 = new RegionFile(var4);
        REGION_FILES.put(var4, new SoftReference<>(var7));
        return var7;
    }

    public static synchronized void flush() {
        for (Reference var1 : REGION_FILES.values()) {
            try {
                RegionFile var2 = (RegionFile)var1.get();
                if (var2 != null) {
                    var2.close();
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

