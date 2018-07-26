package net.minecraft.unmapped;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import java.io.File;
import java.util.ListIterator;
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
import net.minecraft.world.storage.SavedDataStorage;
import net.minecraft.world.storage.WorldStorage;
import net.minecraft.world.storage.WorldStorageSource;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_7124129 {
    private static final Logger f_4988216 = LogManager.getLogger();
    private static final ThreadFactory f_5377654 = new ThreadFactoryBuilder().setDaemon(true).build();
    private final String f_1001118;
    private final WorldStorage f_9976348;
    private final SavedDataStorage f_7512123;
    private final Thread f_6506523;
    private volatile boolean f_3962746 = true;
    private volatile boolean f_7992842 = false;
    private volatile float f_1272929;
    private volatile float f_5767398;
    private volatile float f_6832444;
    private volatile float f_4395930;
    private volatile int f_5698298;
    private volatile int f_6480378 = 0;
    private volatile int f_8960301 = 0;
    private volatile Text f_8055701 = new TranslatableText("optimizeWorld.stage.counting");

    public C_7124129(String string, WorldStorageSource worldStorageSource, WorldData worldData) {
        this.f_1001118 = worldData.getName();
        this.f_9976348 = worldStorageSource.get(string, null);
        this.f_9976348.saveData(worldData);
        this.f_7512123 = new SavedDataStorage(this.f_9976348);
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
        c_4786921.m_3260371();
        AnvilChunkStorage anvilChunkStorage = new AnvilChunkStorage(file, this.f_9976348.getDataFixer());
        AnvilChunkStorage anvilChunkStorage2 = new AnvilChunkStorage(new File(file, "DIM-1"), this.f_9976348.getDataFixer());
        AnvilChunkStorage anvilChunkStorage3 = new AnvilChunkStorage(new File(file, "DIM1"), this.f_9976348.getDataFixer());
        long l = Utils.getTimeMillis();
        ListIterator<ChunkPos> listIterator = c_4786921.m_5105553().listIterator();
        ListIterator<ChunkPos> listIterator2 = c_4786921.m_0019748().listIterator();
        ListIterator<ChunkPos> listIterator3 = c_4786921.m_4203847().listIterator();
        this.f_5698298 = c_4786921.m_5105553().size() + c_4786921.m_0019748().size() + c_4786921.m_4203847().size();
        float f = this.f_5698298;
        this.f_8055701 = new TranslatableText("optimizeWorld.stage.structures");
        anvilChunkStorage.getDataVersion(DimensionType.OVERWORLD, this.f_7512123);
        anvilChunkStorage2.getDataVersion(DimensionType.NETHER, this.f_7512123);
        anvilChunkStorage3.getDataVersion(DimensionType.THE_END, this.f_7512123);
        this.f_7512123.save();
        this.f_8055701 = new TranslatableText("optimizeWorld.stage.upgrading");

        while (this.f_3962746) {
            boolean bl = false;
            bl |= this.m_1103897(anvilChunkStorage, listIterator, DimensionType.OVERWORLD);
            bl |= this.m_1103897(anvilChunkStorage2, listIterator2, DimensionType.NETHER);
            bl |= this.m_1103897(anvilChunkStorage3, listIterator3, DimensionType.THE_END);
            if (f > 0.0F) {
                this.f_1272929 = listIterator.nextIndex() / f;
                this.f_5767398 = listIterator2.nextIndex() / f;
                this.f_6832444 = listIterator2.nextIndex() / f;
            } else {
                this.f_1272929 = 0.33333334F;
                this.f_5767398 = 0.33333334F;
                this.f_6832444 = 0.33333334F;
            }

            this.f_4395930 = this.f_1272929 + this.f_5767398 + this.f_6832444;
            if (!bl) {
                this.f_3962746 = false;
            }
        }

        this.f_8055701 = new TranslatableText("optimizeWorld.stage.finished");
        l = Utils.getTimeMillis() - l;
        f_4988216.info("World optimizaton finished after {} ms", l);
        anvilChunkStorage.flush();
        anvilChunkStorage2.flush();
        anvilChunkStorage3.flush();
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
    public float m_9241630() {
        return this.f_1272929;
    }

    @Environment(EnvType.CLIENT)
    public float m_1265852() {
        return this.f_5767398;
    }

    @Environment(EnvType.CLIENT)
    public float m_4894882() {
        return this.f_6832444;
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

