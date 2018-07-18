package net.minecraft.unmapped;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import java.io.File;
import java.util.List;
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
    private final WorldStorage f_9976348;
    private final SavedDataStorage f_7512123;
    private final Thread f_6506523;
    private boolean f_3962746 = true;
    private boolean f_7992842 = false;
    private float f_1272929;
    private float f_5767398;
    private float f_6832444;
    private int f_5311588;
    private int f_6183242;
    private int f_6469306;
    private float f_4395930;
    private int f_5698298;
    private int f_6480378 = 0;
    private int f_8960301 = 0;
    private Text f_8055701 = new TranslatableText("optimizeWorld.stage.counting");
    private final String f_1001118;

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
        List<ChunkPos> list = c_4786921.m_5105553();
        List<ChunkPos> list2 = c_4786921.m_0019748();
        List<ChunkPos> list3 = c_4786921.m_4203847();
        this.f_5698298 = c_4786921.m_5105553().size() + c_4786921.m_0019748().size() + c_4786921.m_4203847().size();
        float f = list.size() + list2.size() + list3.size();
        this.f_8055701 = new TranslatableText("optimizeWorld.stage.upgrading");

        while (this.f_3962746) {
            boolean bl = false;
            if (this.f_5311588 < list.size()) {
                if (anvilChunkStorage.upgradeChunk(list.get(this.f_5311588++), DimensionType.OVERWORLD, this.f_7512123)) {
                    this.f_6480378++;
                } else {
                    this.f_8960301++;
                }

                bl = true;
            }

            if (this.f_6183242 < list2.size()) {
                if (anvilChunkStorage2.upgradeChunk(list2.get(this.f_6183242++), DimensionType.NETHER, this.f_7512123)) {
                    this.f_6480378++;
                } else {
                    this.f_8960301++;
                }

                bl = true;
            }

            if (this.f_6469306 < list3.size()) {
                if (anvilChunkStorage3.upgradeChunk(list3.get(this.f_6469306++), DimensionType.THE_END, this.f_7512123)) {
                    this.f_6480378++;
                } else {
                    this.f_8960301++;
                }

                bl = true;
            }

            if (f > 0.0F) {
                this.f_1272929 = this.f_5311588 / f;
                this.f_5767398 = this.f_6183242 / f;
                this.f_6832444 = this.f_6469306 / f;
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

