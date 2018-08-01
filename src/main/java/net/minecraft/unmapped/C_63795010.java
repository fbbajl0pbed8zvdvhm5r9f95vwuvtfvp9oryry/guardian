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

public class C_63795010 {
    private static final Logger f_91175281 = LogManager.getLogger();
    private static final ThreadFactory f_90642022 = new ThreadFactoryBuilder().setDaemon(true).build();
    private final String f_15835245;
    private final WorldStorage f_36233940;
    private final DimensionDataStorage f_70966317;
    private final Thread f_15886208;
    private volatile boolean f_98932242 = true;
    private volatile boolean f_27652231 = false;
    private volatile float f_91251397;
    private volatile int f_18627379;
    private volatile int f_81309529 = 0;
    private volatile int f_58463210 = 0;
    private final Object2FloatMap<DimensionType> f_00646263 = Object2FloatMaps.synchronize(new Object2FloatOpenCustomHashMap<>(Utils.identityStrategy()));
    private volatile Text f_85152595 = new TranslatableText("optimizeWorld.stage.counting");

    public C_63795010(String string, WorldStorageSource worldStorageSource, WorldData worldData) {
        this.f_15835245 = worldData.getName();
        this.f_36233940 = worldStorageSource.get(string, null);
        this.f_36233940.saveData(worldData);
        this.f_70966317 = new DimensionDataStorage(this.f_36233940);
        this.f_15886208 = f_90642022.newThread(this::m_02910907);
        this.f_15886208.setUncaughtExceptionHandler(this::m_30955910);
        this.f_15886208.start();
    }

    private void m_30955910(Thread thread, Throwable throwable) {
        f_91175281.error("Error upgrading world", throwable);
        this.f_98932242 = false;
        this.f_85152595 = new TranslatableText("optimizeWorld.stage.failed");
    }

    public void m_67141268() {
        this.f_98932242 = false;

        try {
            this.f_15886208.join();
        } catch (InterruptedException var2) {
        }
    }

    private void m_02910907() {
        File file = this.f_36233940.getDirectory();
        C_98440235 c_98440235 = new C_98440235(file);
        Builder<DimensionType, AnvilChunkStorage> builder = ImmutableMap.builder();

        for (DimensionType dimensionType : DimensionType.getAll()) {
            builder.put(dimensionType, new AnvilChunkStorage(dimensionType.getDir(file), this.f_36233940.getDataFixer()));
        }

        Map<DimensionType, AnvilChunkStorage> map = builder.build();
        long l = Utils.getTimeMillis();
        this.f_18627379 = 0;
        Builder<DimensionType, ListIterator<ChunkPos>> builder2 = ImmutableMap.builder();

        for (DimensionType dimensionType2 : DimensionType.getAll()) {
            List<ChunkPos> list = c_98440235.m_56921678(dimensionType2);
            builder2.put(dimensionType2, list.listIterator());
            this.f_18627379 = this.f_18627379 + list.size();
        }

        ImmutableMap<DimensionType, ListIterator<ChunkPos>> immutableMap = builder2.build();
        float f = this.f_18627379;
        this.f_85152595 = new TranslatableText("optimizeWorld.stage.structures");

        for (Entry<DimensionType, AnvilChunkStorage> entry : map.entrySet()) {
            entry.getValue().getDataVersion(entry.getKey(), this.f_70966317);
        }

        this.f_70966317.save();
        this.f_85152595 = new TranslatableText("optimizeWorld.stage.upgrading");
        if (f <= 0.0F) {
            for (DimensionType dimensionType3 : DimensionType.getAll()) {
                this.f_00646263.put(dimensionType3, 1.0F / map.size());
            }
        }

        while (this.f_98932242) {
            boolean bl = false;
            float g = 0.0F;

            for (DimensionType dimensionType4 : DimensionType.getAll()) {
                ListIterator<ChunkPos> listIterator = immutableMap.get(dimensionType4);
                bl |= this.m_06843301(map.get(dimensionType4), listIterator, dimensionType4);
                if (f > 0.0F) {
                    float h = listIterator.nextIndex() / f;
                    this.f_00646263.put(dimensionType4, h);
                    g += h;
                }
            }

            this.f_91251397 = g;
            if (!bl) {
                this.f_98932242 = false;
            }
        }

        this.f_85152595 = new TranslatableText("optimizeWorld.stage.finished");
        l = Utils.getTimeMillis() - l;
        f_91175281.info("World optimizaton finished after {} ms", l);
        map.values().forEach(AnvilChunkStorage::flush);
        this.f_70966317.save();
        this.f_36233940.forceSave();
        this.f_27652231 = true;
    }

    private boolean m_06843301(AnvilChunkStorage anvilChunkStorage, ListIterator<ChunkPos> listIterator, DimensionType dimensionType) {
        if (listIterator.hasNext()) {
            boolean bl;
            synchronized (anvilChunkStorage) {
                bl = anvilChunkStorage.upgradeChunk(listIterator.next(), dimensionType, this.f_70966317);
            }

            if (bl) {
                this.f_81309529++;
            } else {
                this.f_58463210++;
            }

            return true;
        } else {
            return false;
        }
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

    @Environment(EnvType.CLIENT)
    public String m_14874332() {
        return this.f_15835245;
    }
}

