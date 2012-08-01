package net.minecraft.world.chunk;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.lang.ref.Reference;
import java.lang.ref.SoftReference;
import java.util.HashMap;
import java.util.Map;

public class RegionIo {
    private static final Map FORMATS = new HashMap();

    public static synchronized RegionFileFormat create(File var0, int var1, int var2) {
        File var3 = new File(var0, "region");
        File var4 = new File(var3, "r." + (var1 >> 5) + "." + (var2 >> 5) + ".mca");
        Reference var5 = (Reference)FORMATS.get(var4);
        if (var5 != null) {
            RegionFileFormat var6 = (RegionFileFormat)var5.get();
            if (var6 != null) {
                return var6;
            }
        }

        if (!var3.exists()) {
            var3.mkdirs();
        }

        if (FORMATS.size() >= 256) {
            clearRegionFormats();
        }

        RegionFileFormat var7 = new RegionFileFormat(var4);
        FORMATS.put(var4, new SoftReference<>(var7));
        return var7;
    }

    public static synchronized void clearRegionFormats() {
        for (Reference var1 : FORMATS.values()) {
            try {
                RegionFileFormat var2 = (RegionFileFormat)var1.get();
                if (var2 != null) {
                    var2.close();
                }
            } catch (IOException var3) {
                var3.printStackTrace();
            }
        }

        FORMATS.clear();
    }

    public static DataInputStream read(File var0, int var1, int var2) {
        RegionFileFormat var3 = create(var0, var1, var2);
        return var3.getChunkInputStream(var1 & 31, var2 & 31);
    }

    public static DataOutputStream write(File var0, int var1, int var2) {
        RegionFileFormat var3 = create(var0, var1, var2);
        return var3.getChunkOutputStream(var1 & 31, var2 & 31);
    }
}

