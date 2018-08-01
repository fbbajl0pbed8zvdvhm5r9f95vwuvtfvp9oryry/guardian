package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.ImmutableMap.Builder;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.storage.RegionFile;
import net.minecraft.world.dimension.DimensionType;

public class C_98440235 {
    private static final Pattern f_37762240 = Pattern.compile("^r\\.(-?[0-9]+)\\.(-?[0-9]+)\\.mca$");
    private final File f_48284085;
    private final Map<DimensionType, List<ChunkPos>> f_34541774;

    public C_98440235(File file) {
        this.f_48284085 = file;
        Builder<DimensionType, List<ChunkPos>> builder = ImmutableMap.builder();

        for (DimensionType dimensionType : DimensionType.getAll()) {
            builder.put(dimensionType, this.m_24683223(dimensionType));
        }

        this.f_34541774 = builder.build();
    }

    private List<ChunkPos> m_24683223(DimensionType dimensionType) {
        ArrayList<ChunkPos> arrayList = Lists.newArrayList();
        File file = dimensionType.getDir(this.f_48284085);
        List<File> list = this.m_38525446(file);

        for (File file2 : list) {
            arrayList.addAll(this.m_94406659(file2));
        }

        list.sort(File::compareTo);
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

    public List<ChunkPos> m_56921678(DimensionType dimensionType) {
        return this.f_34541774.get(dimensionType);
    }
}

