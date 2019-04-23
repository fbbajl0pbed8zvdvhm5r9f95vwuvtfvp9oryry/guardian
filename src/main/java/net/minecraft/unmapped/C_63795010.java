package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.ImmutableMap.Builder;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import it.unimi.dsi.fastutil.objects.Object2FloatMap;
import it.unimi.dsi.fastutil.objects.Object2FloatMaps;
import it.unimi.dsi.fastutil.objects.Object2FloatOpenCustomHashMap;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.ListIterator;
import java.util.concurrent.ThreadFactory;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Utils;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.WorldData;
import net.minecraft.world.chunk.storage.RegionFile;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.storage.AlphaWorldStorage;
import net.minecraft.world.storage.SavedDataStorage;
import net.minecraft.world.storage.WorldStorageSource;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_63795010 {
    private static final Logger f_91175281 = LogManager.getLogger();
    private static final ThreadFactory f_90642022 = new ThreadFactoryBuilder().setDaemon(true).build();
    private final String f_15835245;
    private final boolean f_85902812;
    private final AlphaWorldStorage f_36233940;
    private final Thread f_15886208;
    private final File f_94557087;
    private volatile boolean f_98932242 = true;
    private volatile boolean f_27652231;
    private volatile float f_91251397;
    private volatile int f_18627379;
    private volatile int f_81309529;
    private volatile int f_58463210;
    private final Object2FloatMap<DimensionType> f_00646263 = Object2FloatMaps.synchronize(new Object2FloatOpenCustomHashMap<>(Utils.identityStrategy()));
    private volatile Text f_85152595 = new TranslatableText("optimizeWorld.stage.counting");
    private static final Pattern f_68765014 = Pattern.compile("^r\\.(-?[0-9]+)\\.(-?[0-9]+)\\.mca$");
    private final SavedDataStorage f_70966317;

    public C_63795010(String string, WorldStorageSource worldStorageSource, WorldData worldData, boolean bl) {
        this.f_15835245 = worldData.getName();
        this.f_85902812 = bl;
        this.f_36233940 = worldStorageSource.get(string, null);
        this.f_36233940.m_22438379(worldData);
        this.f_70966317 = new SavedDataStorage(new File(DimensionType.OVERWORLD.getDir(this.f_36233940.m_52081685()), "data"), this.f_36233940.m_09353902());
        this.f_94557087 = this.f_36233940.m_52081685();
        this.f_15886208 = f_90642022.newThread(this::m_02910907);
        this.f_15886208.setUncaughtExceptionHandler((thread, throwable) -> {
            f_91175281.error("Error upgrading world", throwable);
            this.f_85152595 = new TranslatableText("optimizeWorld.stage.failed");
        });
        this.f_15886208.start();
    }

    public void m_67141268() {
        this.f_98932242 = false;

        try {
            this.f_15886208.join();
        } catch (InterruptedException var2) {
        }
    }

    private void m_02910907() {
        File file = this.f_36233940.m_52081685();
        this.f_18627379 = 0;
        Builder<DimensionType, ListIterator<ChunkPos>> builder = ImmutableMap.builder();

        for (DimensionType dimensionType : DimensionType.getAll()) {
            List<ChunkPos> list = this.m_32329085(dimensionType);
            builder.put(dimensionType, list.listIterator());
            this.f_18627379 = this.f_18627379 + list.size();
        }

        if (this.f_18627379 == 0) {
            this.f_27652231 = true;
        } else {
            float f = this.f_18627379;
            ImmutableMap<DimensionType, ListIterator<ChunkPos>> immutableMap = builder.build();
            Builder<DimensionType, C_25820614> builder2 = ImmutableMap.builder();

            for (DimensionType dimensionType2 : DimensionType.getAll()) {
                File file2 = dimensionType2.getDir(file);
                builder2.put(dimensionType2, new C_25820614(new File(file2, "region"), this.f_36233940.m_09353902()));
            }

            ImmutableMap<DimensionType, C_25820614> immutableMap2 = builder2.build();
            long l = Utils.getTimeMillis();
            this.f_85152595 = new TranslatableText("optimizeWorld.stage.upgrading");

            while (this.f_98932242) {
                boolean bl = false;
                float g = 0.0F;

                for (DimensionType dimensionType3 : DimensionType.getAll()) {
                    ListIterator<ChunkPos> listIterator = immutableMap.get(dimensionType3);
                    C_25820614 c_25820614 = immutableMap2.get(dimensionType3);
                    if (listIterator.hasNext()) {
                        ChunkPos chunkPos = listIterator.next();
                        boolean bl2 = false;

                        try {
                            NbtCompound nbtCompound = c_25820614.m_46246189(chunkPos);
                            if (nbtCompound != null) {
                                int i = C_25820614.m_22498096(nbtCompound);
                                NbtCompound nbtCompound2 = c_25820614.m_34071739(dimensionType3, () -> this.f_70966317, nbtCompound);
                                boolean bl3 = i < SharedConstants.m_66841122().getWorldVersion();
                                if (this.f_85902812) {
                                    NbtCompound nbtCompound3 = nbtCompound2.getCompound("Level");
                                    bl3 = bl3 || nbtCompound3.contains("Heightmaps");
                                    nbtCompound3.remove("Heightmaps");
                                    bl3 = bl3 || nbtCompound3.contains("isLightOn");
                                    nbtCompound3.remove("isLightOn");
                                }

                                if (bl3) {
                                    c_25820614.m_69077461(chunkPos, nbtCompound2);
                                    bl2 = true;
                                }
                            }
                        } catch (CrashException crashException) {
                            Throwable throwable = crashException.getCause();
                            if (!(throwable instanceof IOException)) {
                                throw crashException;
                            }

                            f_91175281.error("Error upgrading chunk {}", chunkPos, throwable);
                        } catch (IOException iOException) {
                            f_91175281.error("Error upgrading chunk {}", chunkPos, iOException);
                        }

                        if (bl2) {
                            this.f_81309529++;
                        } else {
                            this.f_58463210++;
                        }

                        bl = true;
                    }

                    float h = listIterator.nextIndex() / f;
                    this.f_00646263.put(dimensionType3, h);
                    g += h;
                }

                this.f_91251397 = g;
                if (!bl) {
                    this.f_98932242 = false;
                }
            }

            this.f_85152595 = new TranslatableText("optimizeWorld.stage.finished");

            for (C_25820614 c_258206142 : immutableMap2.values()) {
                try {
                    c_258206142.close();
                } catch (IOException iOException2) {
                    f_91175281.error("Error upgrading chunk", iOException2);
                }
            }

            this.f_70966317.save();
            l = Utils.getTimeMillis() - l;
            f_91175281.info("World optimizaton finished after {} ms", l);
            this.f_27652231 = true;
        }
    }

    private List<ChunkPos> m_32329085(DimensionType dimensionType) {
        File file = dimensionType.getDir(this.f_94557087);
        File file2 = new File(file, "region");
        File[] files = file2.listFiles((filex, string) -> string.endsWith(".mca"));
        if (files == null) {
            return ImmutableList.of();
        }

        List<ChunkPos> list = Lists.newArrayList();

        for (File file3 : files) {
            Matcher matcher = f_68765014.matcher(file3.getName());
            if (matcher.matches()) {
                int i = Integer.parseInt(matcher.group(1)) << 5;
                int j = Integer.parseInt(matcher.group(2)) << 5;

                try (RegionFile regionFile = new RegionFile(file3)) {
                    for (int k = 0; k < 32; k++) {
                        for (int l = 0; l < 32; l++) {
                            ChunkPos chunkPos = new ChunkPos(k + i, l + j);
                            if (regionFile.doesChunkExist(chunkPos)) {
                                list.add(chunkPos);
                            }
                        }
                    }
                } catch (Throwable var28) {
                }
            }
        }

        return list;
    }

    public boolean m_39023156() {
        return this.f_27652231;
    }

    @Environment(EnvType.CLIENT)
    public float m_34939460(DimensionType dimensionType) {
        return this.f_00646263.getFloat(dimensionType);
    }

    @Environment(EnvType.CLIENT)
    public float m_72882516() {
        return this.f_91251397;
    }

    public int m_94735791() {
        return this.f_18627379;
    }

    public int m_63432642() {
        return this.f_81309529;
    }

    public int m_44556679() {
        return this.f_58463210;
    }

    public Text m_25779707() {
        return this.f_85152595;
    }
}

