package net.minecraft.client.world;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2474;
import net.minecraft.class_2475;
import net.minecraft.client.render.BlockBufferBuilderStorage;

@Environment(EnvType.CLIENT)
public class ChunkBuilder {
    private final BuiltChunk builtChunk;
    private final ReentrantLock lock = new ReentrantLock();
    private final List tasks = Lists.newArrayList();
    private final class_2475 field_11022;
    private BlockBufferBuilderStorage renderLaterBuffers;
    private ChunkAssemblyHelper chunkAssemblyHelper;
    private class_2474 field_11025 = class_2474.PENDING;
    private boolean field_11026;

    public ChunkBuilder(BuiltChunk var1, class_2475 var2) {
        this.builtChunk = var1;
        this.field_11022 = var2;
    }

    public class_2474 method_10110() {
        return this.field_11025;
    }

    public BuiltChunk getBuiltChunk() {
        return this.builtChunk;
    }

    public ChunkAssemblyHelper getChunkAssemblyHelper() {
        return this.chunkAssemblyHelper;
    }

    public void setChunkAssemblyHelper(ChunkAssemblyHelper var1) {
        this.chunkAssemblyHelper = var1;
    }

    public BlockBufferBuilderStorage getRenderLaterBuffers() {
        return this.renderLaterBuffers;
    }

    public void setRenderLayerBuffers(BlockBufferBuilderStorage var1) {
        this.renderLaterBuffers = var1;
    }

    public void method_10112(class_2474 var1) {
        this.lock.lock();

        try {
            this.field_11025 = var1;
        } finally {
            this.lock.unlock();
        }
    }

    public void method_10118() {
        this.lock.lock();

        try {
            if (this.field_11022 == class_2475.REBUILD_CHUNK && this.field_11025 != class_2474.DONE) {
                this.builtChunk.method_10162(true);
            }

            this.field_11026 = true;
            this.field_11025 = class_2474.DONE;

            for (Runnable var2 : this.tasks) {
                var2.run();
            }
        } finally {
            this.lock.unlock();
        }
    }

    public void method_10114(Runnable var1) {
        this.lock.lock();

        try {
            this.tasks.add(var1);
            if (this.field_11026) {
                var1.run();
            }
        } finally {
            this.lock.unlock();
        }
    }

    public ReentrantLock getLock() {
        return this.lock;
    }

    public class_2475 method_10120() {
        return this.field_11022;
    }

    public boolean method_10121() {
        return this.field_11026;
    }
}

