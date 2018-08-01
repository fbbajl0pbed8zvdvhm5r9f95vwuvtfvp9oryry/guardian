package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import it.unimi.dsi.fastutil.objects.Object2FloatMap;
import it.unimi.dsi.fastutil.objects.Object2FloatMaps;
import it.unimi.dsi.fastutil.objects.Object2FloatOpenCustomHashMap;
import java.io.File;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ThreadFactory;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Utils;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.WorldData;
import net.minecraft.world.chunk.storage.AnvilChunkStorage;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.storage.DimensionDataStorage;
import net.minecraft.world.storage.WorldStorage;
import net.minecraft.world.storage.WorldStorageSource;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_7124129 {
    private static final Logger f_4988216 = LogManager.getLogger();
    private static final ThreadFactory f_5377654 = new ThreadFactoryBuilder().setDaemon(true).build();
    private final String f_1001118;
    private final WorldStorage f_9976348;
    private final DimensionDataStorage f_7512123;
    private final Thread f_6506523;
    private volatile boolean f_3962746 = true;
    private volatile boolean f_7992842 = false;
    private volatile float f_4395930;
    private volatile int f_5698298;
    private volatile int f_6480378 = 0;
    private volatile int f_8960301 = 0;
    private final Object2FloatMap<DimensionType> f_6384815 = Object2FloatMaps.synchronize(new Object2FloatOpenCustomHashMap<>(Utils.identityStrategy()));
    private volatile Text f_8055701 = new TranslatableText("optimizeWorld.stage.counting");

    public C_7124129(String string, WorldStorageSource worldStorageSource, WorldData worldData) {
        this.f_1001118 = worldData.getName();
        this.f_9976348 = worldStorageSource.get(string, null);
        this.f_9976348.saveData(worldData);
        this.f_7512123 = new DimensionDataStorage(this.f_9976348);
        this.f_6506523 = f_5377654.newThread(this::m_4270658);
        this.f_6506523.setUncaughtExceptionHandler(this::m_2534439);
        this.f_6506523.start();
    }

    private void m_2534439(Thread thread, Throwable throwable) {
        f_4988216.error("Error upgrading world", throwable);
        this.f_3962746 = false;
        this.f_8055701 = new TranslatableText("optimizeWorld.stage.failed");
    }

    public void m_6518870() {
        this.f_3962746 = false;

        try {
            this.f_6506523.join();
        } catch (InterruptedException var2) {
        }
    }

    private void m_4270658() {
        File file = this.f_9976348.getDirectory();
        C_4786921 c_4786921 = new C_4786921(file);
        Builder<DimensionType, AnvilChunkStorage> builder = ImmutableMap.builder();

        for (DimensionType dimensionType : DimensionType.getAll()) {
            builder.put(dimensionType, new AnvilChunkStorage(dimensionType.getDir(file), this.f_9976348.getDataFixer()));
        }

        Map<DimensionType, AnvilChunkStorage> map = builder.build();
        long l = Utils.getTimeMillis();
        this.f_5698298 = 0;
        Builder<DimensionType, ListIterator<ChunkPos>> builder2 = ImmutableMap.builder();

        for (DimensionType dimensionType2 : DimensionType.getAll()) {
            List<ChunkPos> list = c_4786921.m_2729506(dimensionType2);
            builder2.put(dimensionType2, list.listIterator());
            this.f_5698298 = this.f_5698298 + list.size();
        }

        ImmutableMap<DimensionType, ListIterator<ChunkPos>> immutableMap = builder2.build();
        float f = this.f_5698298;
        this.f_8055701 = new TranslatableText("optimizeWorld.stage.structures");

        for (Entry<DimensionType, AnvilChunkStorage> entry : map.entrySet()) {
            entry.getValue().getDataVersion(entry.getKey(), this.f_7512123);
        }

        this.f_7512123.save();
        this.f_8055701 = new TranslatableText("optimizeWorld.stage.upgrading");
        if (f <= 0.0F) {
            for (DimensionType dimensionType3 : DimensionType.getAll()) {
                this.f_6384815.put(dimensionType3, 1.0F / map.size());
            }
        }

        while (this.f_3962746) {
            boolean bl = false;
            float g = 0.0F;

            for (DimensionType dimensionType4 : DimensionType.getAll()) {
                ListIterator<ChunkPos> listIterator = immutableMap.get(dimensionType4);
                bl |= this.m_1103897(map.get(dimensionType4), listIterator, dimensionType4);
                if (f > 0.0F) {
                    float h = listIterator.nextIndex() / f;
                    this.f_6384815.put(dimensionType4, h);
                    g += h;
                }
            }

            this.f_4395930 = g;
            if (!bl) {
                this.f_3962746 = false;
            }
        }

        this.f_8055701 = new TranslatableText("optimizeWorld.stage.finished");
        l = Utils.getTimeMillis() - l;
        f_4988216.info("World optimizaton finished after {} ms", l);
        map.values().forEach(AnvilChunkStorage::flush);
        this.f_7512123.save();
        this.f_9976348.forceSave();
        this.f_7992842 = true;
    }

    private boolean m_1103897(AnvilChunkStorage anvilChunkStorage, ListIterator<ChunkPos> listIterator, DimensionType dimensionType) {
        if (listIterator.hasNext()) {
            boolean bl;
            synchronized (anvilChunkStorage) {
                bl = anvilChunkStorage.upgradeChunk(listIterator.next(), dimensionType, this.f_7512123);
            }

            if (bl) {
                this.f_6480378++;
            } else {
                this.f_8960301++;
            }

            return true;
        } else {
            return false;
        }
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

    @Environment(EnvType.CLIENT)
    public String m_2632896() {
        return this.f_1001118;
    }
}

