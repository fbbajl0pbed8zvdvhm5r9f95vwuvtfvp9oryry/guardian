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

public class C_7124129 {
    private static final Logger f_4988216 = LogManager.getLogger();
    private static final ThreadFactory f_5377654 = new ThreadFactoryBuilder().setDaemon(true).build();
    private final String f_1001118;
    private final boolean f_3172588;
    private final AlphaWorldStorage f_9976348;
    private final Thread f_6506523;
    private final File f_4847616;
    private volatile boolean f_3962746 = true;
    private volatile boolean f_7992842;
    private volatile float f_4395930;
    private volatile int f_5698298;
    private volatile int f_6480378;
    private volatile int f_8960301;
    private final Object2FloatMap<DimensionType> f_6384815 = Object2FloatMaps.synchronize(new Object2FloatOpenCustomHashMap<>(Utils.identityStrategy()));
    private volatile Text f_8055701 = new TranslatableText("optimizeWorld.stage.counting");
    private static final Pattern f_7204483 = Pattern.compile("^r\\.(-?[0-9]+)\\.(-?[0-9]+)\\.mca$");
    private final SavedDataStorage f_7512123;

    public C_7124129(String string, WorldStorageSource worldStorageSource, WorldData worldData, boolean bl) {
        this.f_1001118 = worldData.getName();
        this.f_3172588 = bl;
        this.f_9976348 = worldStorageSource.get(string, null);
        this.f_9976348.m_6356619(worldData);
        this.f_7512123 = new SavedDataStorage(new File(DimensionType.OVERWORLD.getDir(this.f_9976348.m_5319974()), "data"), this.f_9976348.m_4633164());
        this.f_4847616 = this.f_9976348.m_5319974();
        this.f_6506523 = f_5377654.newThread(this::m_4270658);
        this.f_6506523.setUncaughtExceptionHandler((thread, throwable) -> {
            f_4988216.error("Error upgrading world", throwable);
            this.f_8055701 = new TranslatableText("optimizeWorld.stage.failed");
        });
        this.f_6506523.start();
    }

    public void m_6518870() {
        this.f_3962746 = false;

        try {
            this.f_6506523.join();
        } catch (InterruptedException var2) {
        }
    }

    private void m_4270658() {
        File file = this.f_9976348.m_5319974();
        this.f_5698298 = 0;
        Builder<DimensionType, ListIterator<ChunkPos>> builder = ImmutableMap.builder();

        for (DimensionType dimensionType : DimensionType.getAll()) {
            List<ChunkPos> list = this.m_1275652(dimensionType);
            builder.put(dimensionType, list.listIterator());
            this.f_5698298 = this.f_5698298 + list.size();
        }

        if (this.f_5698298 == 0) {
            this.f_7992842 = true;
        } else {
            float f = this.f_5698298;
            ImmutableMap<DimensionType, ListIterator<ChunkPos>> immutableMap = builder.build();
            Builder<DimensionType, C_5798871> builder2 = ImmutableMap.builder();

            for (DimensionType dimensionType2 : DimensionType.getAll()) {
                File file2 = dimensionType2.getDir(file);
                builder2.put(dimensionType2, new C_5798871(new File(file2, "region"), this.f_9976348.m_4633164()));
            }

            ImmutableMap<DimensionType, C_5798871> immutableMap2 = builder2.build();
            long l = Utils.getTimeMillis();
            this.f_8055701 = new TranslatableText("optimizeWorld.stage.upgrading");

            while (this.f_3962746) {
                boolean bl = false;
                float g = 0.0F;

                for (DimensionType dimensionType3 : DimensionType.getAll()) {
                    ListIterator<ChunkPos> listIterator = immutableMap.get(dimensionType3);
                    C_5798871 c_5798871 = immutableMap2.get(dimensionType3);
                    if (listIterator.hasNext()) {
                        ChunkPos chunkPos = listIterator.next();
                        boolean bl2 = false;

                        try {
                            NbtCompound nbtCompound = c_5798871.m_3127405(chunkPos);
                            if (nbtCompound != null) {
                                int i = C_5798871.m_4726830(nbtCompound);
                                NbtCompound nbtCompound2 = c_5798871.m_7550732(dimensionType3, () -> this.f_7512123, nbtCompound);
                                boolean bl3 = i < SharedConstants.m_0171173().getWorldVersion();
                                if (this.f_3172588) {
                                    NbtCompound nbtCompound3 = nbtCompound2.getCompound("Level");
                                    bl3 = bl3 || nbtCompound3.contains("Heightmaps");
                                    nbtCompound3.remove("Heightmaps");
                                    bl3 = bl3 || nbtCompound3.contains("isLightOn");
                                    nbtCompound3.remove("isLightOn");
                                }

                                if (bl3) {
                                    c_5798871.m_2859614(chunkPos, nbtCompound2);
                                    bl2 = true;
                                }
                            }
                        } catch (CrashException crashException) {
                            Throwable throwable = crashException.getCause();
                            if (!(throwable instanceof IOException)) {
                                throw crashException;
                            }

                            f_4988216.error("Error upgrading chunk {}", chunkPos, throwable);
                        } catch (IOException iOException) {
                            f_4988216.error("Error upgrading chunk {}", chunkPos, iOException);
                        }

                        if (bl2) {
                            this.f_6480378++;
                        } else {
                            this.f_8960301++;
                        }

                        bl = true;
                    }

                    float h = listIterator.nextIndex() / f;
                    this.f_6384815.put(dimensionType3, h);
                    g += h;
                }

                this.f_4395930 = g;
                if (!bl) {
                    this.f_3962746 = false;
                }
            }

            this.f_8055701 = new TranslatableText("optimizeWorld.stage.finished");

            for (C_5798871 c_57988712 : immutableMap2.values()) {
                try {
                    c_57988712.close();
                } catch (IOException iOException2) {
                    f_4988216.error("Error upgrading chunk", iOException2);
                }
            }

            this.f_7512123.save();
            l = Utils.getTimeMillis() - l;
            f_4988216.info("World optimizaton finished after {} ms", l);
            this.f_7992842 = true;
        }
    }

    private List<ChunkPos> m_1275652(DimensionType dimensionType) {
        File file = dimensionType.getDir(this.f_4847616);
        File file2 = new File(file, "region");
        File[] files = file2.listFiles((filex, string) -> string.endsWith(".mca"));
        if (files == null) {
            return ImmutableList.of();
        }

        List<ChunkPos> list = Lists.newArrayList();

        for (File file3 : files) {
            Matcher matcher = f_7204483.matcher(file3.getName());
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

    public boolean m_2641793() {
        return this.f_7992842;
    }

    @Environment(EnvType.CLIENT)
    public float m_6665550(DimensionType dimensionType) {
        return this.f_6384815.getFloat(dimensionType);
    }

    @Environment(EnvType.CLIENT)
    public float m_3941893() {
        return this.f_4395930;
    }

    public int m_2904849() {
        return this.f_5698298;
    }

    public int m_1405742() {
        return this.f_6480378;
    }

    public int m_8557384() {
        return this.f_8960301;
    }

    public Text m_5775778() {
        return this.f_8055701;
    }
}

