package net.minecraft.world.level.gameevent;

import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkStatus;

public class DynamicGameEventListener<T extends GameEventListener> {
    private T listener;
    @Nullable
    private SectionPos lastSection;

    public DynamicGameEventListener(T listener) {
        this.listener = listener;
    }

    public void add(ServerLevel level) {
        this.move(level);
    }

    public void updateListener(T listener, @Nullable Level level) {
        T gameEventListener = this.listener;
        if (gameEventListener != listener) {
            if (level instanceof ServerLevel serverLevel) {
                ifChunkExists(serverLevel, this.lastSection, gameEventDispatcher -> gameEventDispatcher.unregister(gameEventListener));
                ifChunkExists(serverLevel, this.lastSection, gameEventDispatcher -> gameEventDispatcher.register(listener));
            }

            this.listener = listener;
        }
    }

    public T getListener() {
        return this.listener;
    }

    public void remove(ServerLevel level) {
        ifChunkExists(level, this.lastSection, gameEventDispatcher -> gameEventDispatcher.unregister(this.listener));
    }

    public void move(ServerLevel level) {
        this.listener.getListenerSource().getPosition(level).map(SectionPos::of).ifPresent(sectionPos -> {
            if (this.lastSection == null || !this.lastSection.equals(sectionPos)) {
                ifChunkExists(level, this.lastSection, gameEventDispatcher -> gameEventDispatcher.unregister(this.listener));
                this.lastSection = sectionPos;
                ifChunkExists(level, this.lastSection, gameEventDispatcher -> gameEventDispatcher.register(this.listener));
            }
        });
    }

    private static void ifChunkExists(LevelReader level, @Nullable SectionPos sectionPos, Consumer<GameEventDispatcher> dispatcherConsumer) {
        if (sectionPos != null) {
            ChunkAccess chunkAccess = level.getChunk(sectionPos.x(), sectionPos.z(), ChunkStatus.FULL, false);
            if (chunkAccess != null) {
                dispatcherConsumer.accept(chunkAccess.getEventDispatcher(sectionPos.y()));
            }
        }
    }
}

