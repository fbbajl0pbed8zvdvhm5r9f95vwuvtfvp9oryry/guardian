package net.minecraft.world.level.entity;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.stream.Stream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class TransientEntitySectionManager<T extends EntityAccess> {
    private static final Logger LOGGER = LogManager.getLogger();
    private final LevelCallback<T> callbacks;
    private final EntityLookup<T> entityStorage = new EntityLookup();
    private final EntitySectionStorage<T> sectionStorage;
    private final LongSet tickingChunks = new LongOpenHashSet();
    private final LevelEntityGetter<T> entityGetter;

    public TransientEntitySectionManager(Class<T> class_, LevelCallback<T> levelCallback) {
        this.sectionStorage = new EntitySectionStorage(class_, (l) -> {
            return this.tickingChunks.contains(l) ? Visibility.TICKING : Visibility.TRACKED;
        });
        this.callbacks = levelCallback;
        this.entityGetter = new LevelEntityGetterAdapter(this.entityStorage, this.sectionStorage);
    }

    public void startTicking(ChunkPos chunkPos) {
        long l = chunkPos.toLong();
        this.tickingChunks.add(l);
        this.sectionStorage.getExistingSectionsInChunk(l).forEach((entitySection) -> {
            Visibility visibility = entitySection.updateChunkStatus(Visibility.TICKING);
            if (!visibility.isTicking()) {
                Stream var10000 = entitySection.getEntities().filter((entityAccess) -> {
                    return !entityAccess.isAlwaysTicking();
                });
                LevelCallback var10001 = this.callbacks;
                var10000.forEach(var10001::onTickingStart);
            }

        });
    }

    public void stopTicking(ChunkPos chunkPos) {
        long l = chunkPos.toLong();
        this.tickingChunks.remove(l);
        this.sectionStorage.getExistingSectionsInChunk(l).forEach((entitySection) -> {
            Visibility visibility = entitySection.updateChunkStatus(Visibility.TRACKED);
            if (visibility.isTicking()) {
                Stream var10000 = entitySection.getEntities().filter((entityAccess) -> {
                    return !entityAccess.isAlwaysTicking();
                });
                LevelCallback var10001 = this.callbacks;
                var10000.forEach(var10001::onTickingEnd);
            }

        });
    }

    public LevelEntityGetter<T> getEntityGetter() {
        return this.entityGetter;
    }

    public void addEntity(T entityAccess) {
        this.entityStorage.add(entityAccess);
        long l = EntitySectionStorage.entityPosToSectionKey(entityAccess.blockPosition());
        EntitySection<T> entitySection = this.sectionStorage.getOrCreateSection(l);
        entitySection.add(entityAccess);
        entityAccess.setLevelCallback(new Callback(entityAccess, l, entitySection));
        this.callbacks.onCreated(entityAccess);
        this.callbacks.onTrackingStart(entityAccess);
        if (entityAccess.isAlwaysTicking() || entitySection.getStatus().isTicking()) {
            this.callbacks.onTickingStart(entityAccess);
        }

    }

    public int count() {
        return this.entityStorage.count();
    }

    private void removeSectionIfEmpty(long l, EntitySection<T> entitySection) {
        if (entitySection.isEmpty()) {
            this.sectionStorage.remove(l);
        }

    }

    public String gatherStats() {
        return this.entityStorage.count() + "," + this.sectionStorage.count() + "," + this.tickingChunks.size();
    }

    @Environment(EnvType.CLIENT)
    class Callback implements EntityInLevelCallback {
        private final T entity;
        private long currentSectionKey;
        private EntitySection<T> currentSection;

        private Callback(T entityAccess, long l, EntitySection<T> entitySection) {
            this.entity = entityAccess;
            this.currentSectionKey = l;
            this.currentSection = entitySection;
        }

        public void onMove() {
            BlockPos blockPos = this.entity.blockPosition();
            long l = EntitySectionStorage.entityPosToSectionKey(blockPos);
            if (l != this.currentSectionKey) {
                Visibility visibility = this.currentSection.getStatus();
                if (!this.currentSection.remove(this.entity)) {
                    TransientEntitySectionManager.LOGGER.warn((String)"Entity {} wasn't found in section {} (moving to {})", (Object)this.entity, SectionPos.of(this.currentSectionKey), l);
                }

                TransientEntitySectionManager.this.removeSectionIfEmpty(this.currentSectionKey, this.currentSection);
                EntitySection<T> entitySection = TransientEntitySectionManager.this.sectionStorage.getOrCreateSection(l);
                entitySection.add(this.entity);
                this.currentSection = entitySection;
                this.currentSectionKey = l;
                if (!this.entity.isAlwaysTicking()) {
                    boolean bl = visibility.isTicking();
                    boolean bl2 = entitySection.getStatus().isTicking();
                    if (bl && !bl2) {
                        TransientEntitySectionManager.this.callbacks.onTickingEnd(this.entity);
                    } else if (!bl && bl2) {
                        TransientEntitySectionManager.this.callbacks.onTickingStart(this.entity);
                    }
                }
            }

        }

        public void onRemove(Entity.RemovalReason removalReason) {
            if (!this.currentSection.remove(this.entity)) {
                TransientEntitySectionManager.LOGGER.warn((String)"Entity {} wasn't found in section {} (destroying due to {})", (Object)this.entity, SectionPos.of(this.currentSectionKey), removalReason);
            }

            Visibility visibility = this.currentSection.getStatus();
            if (visibility.isTicking() || this.entity.isAlwaysTicking()) {
                TransientEntitySectionManager.this.callbacks.onTickingEnd(this.entity);
            }

            TransientEntitySectionManager.this.callbacks.onTrackingEnd(this.entity);
            TransientEntitySectionManager.this.callbacks.onDestroyed(this.entity);
            TransientEntitySectionManager.this.entityStorage.remove(this.entity);
            this.entity.setLevelCallback(NULL);
            TransientEntitySectionManager.this.removeSectionIfEmpty(this.currentSectionKey, this.currentSection);
        }
    }
}

