package net.minecraft.world.level.entity;

import com.mojang.logging.LogUtils;
import java.util.Collection;
import java.util.Iterator;
import java.util.stream.Stream;
import net.minecraft.util.AbortableIterationConsumer;
import net.minecraft.util.ClassInstanceMultiMap;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.world.phys.AABB;
import org.slf4j.Logger;

public class EntitySection<T extends EntityAccess> {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final ClassInstanceMultiMap<T> storage;
    private Visibility chunkStatus;

    public EntitySection(Class<T> class_, Visibility visibility) {
        this.chunkStatus = visibility;
        this.storage = new ClassInstanceMultiMap(class_);
    }

    public void add(T entityAccess) {
        this.storage.add(entityAccess);
    }

    public boolean remove(T entityAccess) {
        return this.storage.remove(entityAccess);
    }

    public AbortableIterationConsumer.Continuation getEntities(AABB aABB, AbortableIterationConsumer<T> abortableIterationConsumer) {
        Iterator var3 = this.storage.iterator();

        EntityAccess entityAccess;
        do {
            if (!var3.hasNext()) {
                return AbortableIterationConsumer.Continuation.CONTINUE;
            }

            entityAccess = (EntityAccess)var3.next();
        } while(!entityAccess.getBoundingBox().intersects(aABB) || !abortableIterationConsumer.accept(entityAccess).shouldAbort());

        return AbortableIterationConsumer.Continuation.ABORT;
    }

    public <U extends T> AbortableIterationConsumer.Continuation getEntities(EntityTypeTest<T, U> entityTypeTest, AABB aABB, AbortableIterationConsumer<? super U> abortableIterationConsumer) {
        Collection<? extends T> collection = this.storage.find(entityTypeTest.getBaseClass());
        if (collection.isEmpty()) {
            return AbortableIterationConsumer.Continuation.CONTINUE;
        } else {
            Iterator var5 = collection.iterator();

            EntityAccess entityAccess;
            EntityAccess entityAccess2;
            do {
                if (!var5.hasNext()) {
                    return AbortableIterationConsumer.Continuation.CONTINUE;
                }

                entityAccess = (EntityAccess)var5.next();
                entityAccess2 = (EntityAccess)entityTypeTest.tryCast(entityAccess);
            } while(entityAccess2 == null || !entityAccess.getBoundingBox().intersects(aABB) || !abortableIterationConsumer.accept(entityAccess2).shouldAbort());

            return AbortableIterationConsumer.Continuation.ABORT;
        }
    }

    public boolean isEmpty() {
        return this.storage.isEmpty();
    }

    public Stream<T> getEntities() {
        return this.storage.stream();
    }

    public Visibility getStatus() {
        return this.chunkStatus;
    }

    public Visibility updateChunkStatus(Visibility visibility) {
        Visibility visibility2 = this.chunkStatus;
        this.chunkStatus = visibility;
        return visibility2;
    }

    @VisibleForDebug
    public int size() {
        return this.storage.size();
    }
}

