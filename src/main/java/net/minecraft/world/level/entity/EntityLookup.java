package net.minecraft.world.level.entity;

import com.google.common.collect.Iterables;
import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EntityLookup<T extends EntityAccess> {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Int2ObjectMap<T> byId = new Int2ObjectLinkedOpenHashMap();
    private final Map<UUID, T> byUuid = Maps.newHashMap();

    public <U extends T> void getEntities(EntityTypeTest<T, U> entityTypeTest, Consumer<U> consumer) {
        ObjectIterator var3 = this.byId.values().iterator();

        while(var3.hasNext()) {
            T entityAccess = (EntityAccess)var3.next();
            U entityAccess2 = (EntityAccess)entityTypeTest.tryCast(entityAccess);
            if (entityAccess2 != null) {
                consumer.accept(entityAccess2);
            }
        }

    }

    public Iterable<T> getAllEntities() {
        return Iterables.unmodifiableIterable((Iterable)this.byId.values());
    }

    public void add(T entityAccess) {
        UUID uUID = entityAccess.getUUID();
        if (this.byUuid.containsKey(uUID)) {
            LOGGER.warn((String)"Duplicate entity UUID {}: {}", (Object)uUID, (Object)entityAccess);
        } else {
            this.byUuid.put(uUID, entityAccess);
            this.byId.put(entityAccess.getId(), entityAccess);
        }
    }

    public void remove(T entityAccess) {
        this.byUuid.remove(entityAccess.getUUID());
        this.byId.remove(entityAccess.getId());
    }

    @Nullable
    public T getEntity(int i) {
        return (EntityAccess)this.byId.get(i);
    }

    @Nullable
    public T getEntity(UUID uUID) {
        return (EntityAccess)this.byUuid.get(uUID);
    }

    public int count() {
        return this.byUuid.size();
    }
}

