package net.minecraft.world.level.gameevent;

import java.util.Optional;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkStatus;

public class GameEventListenerRegistrar {
    private final GameEventListener listener;
    @Nullable
    private SectionPos sectionPos;

    public GameEventListenerRegistrar(GameEventListener listener) {
        this.listener = listener;
    }

    public void onListenerRemoved(Level level) {
        this.ifEventDispatcherExists(level, this.sectionPos, dispatcher -> dispatcher.unregister(this.listener));
    }

    public void onListenerMove(Level level) {
        Optional<BlockPos> optional = this.listener.getListenerSource().getPosition(level);
        if (optional.isPresent()) {
            long l = SectionPos.blockToSection(optional.get().asLong());
            if (this.sectionPos == null || this.sectionPos.asLong() != l) {
                SectionPos sectionPos = this.sectionPos;
                this.sectionPos = SectionPos.of(l);
                this.ifEventDispatcherExists(level, sectionPos, dispatcher -> dispatcher.unregister(this.listener));
                this.ifEventDispatcherExists(level, this.sectionPos, dispatcher -> dispatcher.register(this.listener));
            }
        }
    }

    private void ifEventDispatcherExists(Level level, @Nullable SectionPos pos, Consumer<GameEventDispatcher> consumer) {
        if (pos != null) {
            ChunkAccess chunkAccess = level.getChunk(pos.x(), pos.z(), ChunkStatus.FULL, false);
            if (chunkAccess != null) {
                consumer.accept(chunkAccess.getEventDispatcher(pos.y()));
            }
        }
    }
}

