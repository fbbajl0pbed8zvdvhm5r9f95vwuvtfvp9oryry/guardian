package net.minecraft.world.chunk;

import com.google.common.collect.Maps;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Map;

public class RegionIo {
    private static final Map FORMATS = Maps.newHashMap();

    public static synchronized RegionFileFormat create(File var0, int var1, int var2) {
        File var3 = new File(var0, "region");
        File var4 = new File(var3, "r." + (var1 >> 5) + "." + (var2 >> 5) + ".mca");
        RegionFileFormat var5 = (RegionFileFormat)FORMATS.get(var4);
        if (var5 != null) {
            return var5;
        }

        if (!var3.exists()) {
            var3.mkdirs();
        }

        if (FORMATS.size() >= 256) {
            clearRegionFormats();
        }

        RegionFileFormat var6 = new RegionFileFormat(var4);
        FORMATS.put(var4, var6);
        return var6;
    }

    public static synchronized void clearRegionFormats() {
        for (RegionFileFormat var1 : FORMATS.values()) {
            try {
                if (var1 != null) {
                    var1.close();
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

