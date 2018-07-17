package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.storage.RegionFile;
import net.minecraft.world.dimension.DimensionType;

@Environment(EnvType.CLIENT)
public class C_4786921 {
    private static final Pattern f_8083706 = Pattern.compile("^r\\.(-?[0-9]+)\\.(-?[0-9]+)\\.mca$");
    private final File f_6997575;
    private List<ChunkPos> f_9967997 = Lists.newArrayList();
    private List<ChunkPos> f_0627948 = Lists.newArrayList();
    private List<ChunkPos> f_8115133 = Lists.newArrayList();

    public C_4786921(File file) {
        this.f_6997575 = file;
    }

    public void m_3260371() {
        this.f_9967997 = this.m_8249351(DimensionType.OVERWORLD);
        this.f_0627948 = this.m_8249351(DimensionType.NETHER);
        this.f_8115133 = this.m_8249351(DimensionType.THE_END);
    }

    private List<ChunkPos> m_8249351(DimensionType dimensionType) {
        ArrayList<ChunkPos> arrayList = Lists.newArrayList();
        File file;
        switch (dimensionType) {
            case OVERWORLD:
                file = this.f_6997575;
                break;
            case NETHER:
                file = new File(this.f_6997575, "DIM-1");
                break;
            case THE_END:
                file = new File(this.f_6997575, "DIM1");
                break;
            default:
                return arrayList;
        }

        for (File file5 : this.m_4289579(file)) {
            arrayList.addAll(this.m_5377782(file5));
        }

        return arrayList;
    }

    private List<ChunkPos> m_5377782(File file) {
        List<ChunkPos> list = Lists.newArrayList();
        RegionFile regionFile = null;

        try {
            Matcher matcher = f_8083706.matcher(file.getName());
            if (!matcher.matches()) {
                return list;
            }

            int i = Integer.parseInt(matcher.group(1)) << 5;
            int j = Integer.parseInt(matcher.group(2)) << 5;
            regionFile = new RegionFile(file);

            for (int k = 0; k < 32; k++) {
                for (int l = 0; l < 32; l++) {
                    if (regionFile.doesChunkExist(k, l)) {
                        list.add(new ChunkPos(k + i, l + j));
                    }
                }
            }
        } catch (Throwable throwable) {
            return Lists.newArrayList();
        } finally {
            if (regionFile != null) {
                try {
                    regionFile.close();
                } catch (IOException var17) {
                }
            }
        }

        return list;
    }

    private List<File> m_4289579(File file) {
        File file2 = new File(file, "region");
        File[] files = file2.listFiles((filex, string) -> string.endsWith(".mca"));
        return files != null ? Lists.newArrayList(files) : Lists.newArrayList();
    }

    public List<ChunkPos> m_5105553() {
        return this.f_9967997;
    }

    public List<ChunkPos> m_0019748() {
        return this.f_0627948;
    }

    public List<ChunkPos> m_4203847() {
        return this.f_8115133;
    }
}

