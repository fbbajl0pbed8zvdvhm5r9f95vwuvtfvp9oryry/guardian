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
public class C_98440235 {
    private static final Pattern f_37762240 = Pattern.compile("^r\\.(-?[0-9]+)\\.(-?[0-9]+)\\.mca$");
    private final File f_48284085;
    private List<ChunkPos> f_78953721 = Lists.newArrayList();
    private List<ChunkPos> f_72402491 = Lists.newArrayList();
    private List<ChunkPos> f_27336715 = Lists.newArrayList();

    public C_98440235(File file) {
        this.f_48284085 = file;
    }

    public void m_88467754() {
        this.f_78953721 = this.m_24683223(DimensionType.OVERWORLD);
        this.f_72402491 = this.m_24683223(DimensionType.NETHER);
        this.f_27336715 = this.m_24683223(DimensionType.THE_END);
    }

    private List<ChunkPos> m_24683223(DimensionType dimensionType) {
        ArrayList<ChunkPos> arrayList = Lists.newArrayList();
        File file;
        switch (dimensionType) {
            case OVERWORLD:
                file = this.f_48284085;
                break;
            case NETHER:
                file = new File(this.f_48284085, "DIM-1");
                break;
            case THE_END:
                file = new File(this.f_48284085, "DIM1");
                break;
            default:
                return arrayList;
        }

        for (File file5 : this.m_38525446(file)) {
            arrayList.addAll(this.m_94406659(file5));
        }

        return arrayList;
    }

    private List<ChunkPos> m_94406659(File file) {
        List<ChunkPos> list = Lists.newArrayList();
        RegionFile regionFile = null;

        try {
            Matcher matcher = f_37762240.matcher(file.getName());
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

    private List<File> m_38525446(File file) {
        File file2 = new File(file, "region");
        File[] files = file2.listFiles((filex, string) -> string.endsWith(".mca"));
        return files != null ? Lists.newArrayList(files) : Lists.newArrayList();
    }

    public List<ChunkPos> m_13522879() {
        return this.f_78953721;
    }

    public List<ChunkPos> m_26147951() {
        return this.f_72402491;
    }

    public List<ChunkPos> m_58497869() {
        return this.f_27336715;
    }
}

