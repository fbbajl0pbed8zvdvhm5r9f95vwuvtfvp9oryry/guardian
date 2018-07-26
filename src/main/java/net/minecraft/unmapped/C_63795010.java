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

public class C_63795010 {
    private static final Logger f_91175281 = LogManager.getLogger();
    private static final ThreadFactory f_90642022 = new ThreadFactoryBuilder().setDaemon(true).build();
    private final String f_15835245;
    private final WorldStorage f_36233940;
    private final SavedDataStorage f_70966317;
    private final Thread f_15886208;
    private volatile boolean f_98932242 = true;
    private volatile boolean f_27652231 = false;
    private volatile float f_30578621;
    private volatile float f_33865367;
    private volatile float f_13425431;
    private volatile float f_91251397;
    private volatile int f_18627379;
    private volatile int f_81309529 = 0;
    private volatile int f_58463210 = 0;
    private volatile Text f_85152595 = new TranslatableText("optimizeWorld.stage.counting");

    public C_63795010(String string, WorldStorageSource worldStorageSource, WorldData worldData) {
        this.f_15835245 = worldData.getName();
        this.f_36233940 = worldStorageSource.get(string, null);
        this.f_36233940.saveData(worldData);
        this.f_70966317 = new SavedDataStorage(this.f_36233940);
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
        c_98440235.m_88467754();
        AnvilChunkStorage anvilChunkStorage = new AnvilChunkStorage(file, this.f_36233940.getDataFixer());
        AnvilChunkStorage anvilChunkStorage2 = new AnvilChunkStorage(new File(file, "DIM-1"), this.f_36233940.getDataFixer());
        AnvilChunkStorage anvilChunkStorage3 = new AnvilChunkStorage(new File(file, "DIM1"), this.f_36233940.getDataFixer());
        long l = Utils.getTimeMillis();
        ListIterator<ChunkPos> listIterator = c_98440235.m_13522879().listIterator();
        ListIterator<ChunkPos> listIterator2 = c_98440235.m_26147951().listIterator();
        ListIterator<ChunkPos> listIterator3 = c_98440235.m_58497869().listIterator();
        this.f_18627379 = c_98440235.m_13522879().size() + c_98440235.m_26147951().size() + c_98440235.m_58497869().size();
        float f = this.f_18627379;
        this.f_85152595 = new TranslatableText("optimizeWorld.stage.structures");
        anvilChunkStorage.getDataVersion(DimensionType.OVERWORLD, this.f_70966317);
        anvilChunkStorage2.getDataVersion(DimensionType.NETHER, this.f_70966317);
        anvilChunkStorage3.getDataVersion(DimensionType.THE_END, this.f_70966317);
        this.f_70966317.save();
        this.f_85152595 = new TranslatableText("optimizeWorld.stage.upgrading");

        while (this.f_98932242) {
            boolean bl = false;
            bl |= this.m_06843301(anvilChunkStorage, listIterator, DimensionType.OVERWORLD);
            bl |= this.m_06843301(anvilChunkStorage2, listIterator2, DimensionType.NETHER);
            bl |= this.m_06843301(anvilChunkStorage3, listIterator3, DimensionType.THE_END);
            if (f > 0.0F) {
                this.f_30578621 = listIterator.nextIndex() / f;
                this.f_33865367 = listIterator2.nextIndex() / f;
                this.f_13425431 = listIterator2.nextIndex() / f;
            } else {
                this.f_30578621 = 0.33333334F;
                this.f_33865367 = 0.33333334F;
                this.f_13425431 = 0.33333334F;
            }

            this.f_91251397 = this.f_30578621 + this.f_33865367 + this.f_13425431;
            if (!bl) {
                this.f_98932242 = false;
            }
        }

        this.f_85152595 = new TranslatableText("optimizeWorld.stage.finished");
        l = Utils.getTimeMillis() - l;
        f_91175281.info("World optimizaton finished after {} ms", l);
        anvilChunkStorage.flush();
        anvilChunkStorage2.flush();
        anvilChunkStorage3.flush();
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
    public float m_98778909() {
        return this.f_30578621;
    }

    @Environment(EnvType.CLIENT)
    public float m_48745211() {
        return this.f_33865367;
    }

    @Environment(EnvType.CLIENT)
    public float m_41903857() {
        return this.f_13425431;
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

