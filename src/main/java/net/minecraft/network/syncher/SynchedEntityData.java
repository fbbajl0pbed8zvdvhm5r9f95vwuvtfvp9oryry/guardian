package net.minecraft.network.syncher;

import com.mojang.logging.LogUtils;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import org.apache.commons.lang3.ObjectUtils;
import org.slf4j.Logger;

/**
 * Keeps data in sync from server to client for an entity.
 * A maximum of 254 parameters per entity class can be registered. The system then ensures that these values are updated on the client whenever they change on the server.
 * 
 * Use {@link #defineId} to register a piece of data for your entity class.
 * Use {@link #define} during {@link Entity#defineSynchedData} to set the default value for a given parameter.
 */
public class SynchedEntityData {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Object2IntMap<Class<? extends Entity>> ENTITY_ID_POOL = new Object2IntOpenHashMap<>();
    private static final int MAX_ID_VALUE = 254;
    private final Entity entity;
    private final Int2ObjectMap<SynchedEntityData.DataItem<?>> itemsById = new Int2ObjectOpenHashMap<>();
    private final ReadWriteLock lock = new ReentrantReadWriteLock();
    private boolean isDirty;

    public SynchedEntityData(Entity entity) {
        this.entity = entity;
    }

    /**
     * Register a piece of data to be kept in sync for an entity class.
     * This method must be called during a static initializer of an entity class and the first parameter of this method must be that entity class.
     */
    public static <T> EntityDataAccessor<T> defineId(Class<? extends Entity> clazz, EntityDataSerializer<T> serializer) {
        if (LOGGER.isDebugEnabled()) {
            try {
                Class<?> class_ = Class.forName(Thread.currentThread().getStackTrace()[2].getClassName());
                if (!class_.equals(clazz)) {
                    LOGGER.debug("defineId called for: {} from {}", clazz, class_, new RuntimeException());
                }
            } catch (ClassNotFoundException var5) {
            }
        }

        int i;
        if (ENTITY_ID_POOL.containsKey(clazz)) {
            i = ENTITY_ID_POOL.getInt(clazz) + 1;
        } else {
            int j = 0;
            Class<?> class_2 = clazz;

            while (class_2 != Entity.class) {
                class_2 = class_2.getSuperclass();
                if (ENTITY_ID_POOL.containsKey(class_2)) {
                    j = ENTITY_ID_POOL.getInt(class_2) + 1;
                    break;
                }
            }

            i = j;
        }

        if (i > 254) {
            throw new IllegalArgumentException("Data value id is too big with " + i + "! (Max is 254)");
        }

        ENTITY_ID_POOL.put(clazz, i);
        return serializer.createAccessor(i);
    }

    /**
     * Set the default value for a data parameter. Call this during {@link Entity#defineSynchedData}.
     */
    public <T> void define(EntityDataAccessor<T> key, T value) {
        int i = key.getId();
        if (i > 254) {
            throw new IllegalArgumentException("Data value id is too big with " + i + "! (Max is 254)");
        }

        if (this.itemsById.containsKey(i)) {
            throw new IllegalArgumentException("Duplicate id value for " + i + "!");
        }

        if (EntityDataSerializers.getSerializedId(key.getSerializer()) < 0) {
            throw new IllegalArgumentException("Unregistered serializer " + key.getSerializer() + " for " + i + "!");
        }

        this.createDataItem(key, value);
    }

    private <T> void createDataItem(EntityDataAccessor<T> key, T value) {
        SynchedEntityData.DataItem<T> dataItem = new SynchedEntityData.DataItem<>(key, value);
        this.lock.writeLock().lock();
        this.itemsById.put(key.getId(), dataItem);
        this.lock.writeLock().unlock();
    }

    public <T> boolean hasItem(EntityDataAccessor<T> key) {
        return this.itemsById.containsKey(key.getId());
    }

    private <T> SynchedEntityData.DataItem<T> getItem(EntityDataAccessor<T> key) {
        this.lock.readLock().lock();

        SynchedEntityData.DataItem<T> dataItem;
        try {
            dataItem = (SynchedEntityData.DataItem<T>)this.itemsById.get(key.getId());
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.forThrowable(throwable, "Getting synched entity data");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Synched entity data");
            crashReportCategory.setDetail("Data ID", key);
            throw new ReportedException(crashReport);
        } finally {
            this.lock.readLock().unlock();
        }

        return dataItem;
    }

    /**
     * Get the value of the given key for this entity.
     */
    public <T> T get(EntityDataAccessor<T> key) {
        return this.getItem(key).getValue();
    }

    /**
     * Set the value of the given key for this entity.
     */
    public <T> void set(EntityDataAccessor<T> key, T value) {
        this.set(key, value, false);
    }

    public <T> void set(EntityDataAccessor<T> key, T value, boolean force) {
        SynchedEntityData.DataItem<T> dataItem = this.getItem(key);
        if (force || ObjectUtils.notEqual(value, dataItem.getValue())) {
            dataItem.setValue(value);
            this.entity.onSyncedDataUpdated(key);
            dataItem.setDirty(true);
            this.isDirty = true;
        }
    }

    /**
     * Whether any keys have changed since the last synchronization packet to the client.
     */
    public boolean isDirty() {
        return this.isDirty;
    }

    /**
     * Gets all data entries which have changed since the last check and clears their dirty flag.
     */
    @Nullable
    public List<SynchedEntityData.DataValue<?>> packDirty() {
        List<SynchedEntityData.DataValue<?>> list = null;
        if (this.isDirty) {
            this.lock.readLock().lock();

            for (SynchedEntityData.DataItem<?> dataItem : this.itemsById.values()) {
                if (dataItem.isDirty()) {
                    dataItem.setDirty(false);
                    if (list == null) {
                        list = new ArrayList<>();
                    }

                    list.add(dataItem.value());
                }
            }

            this.lock.readLock().unlock();
        }

        this.isDirty = false;
        return list;
    }

    @Nullable
    public List<SynchedEntityData.DataValue<?>> getNonDefaultValues() {
        List<SynchedEntityData.DataValue<?>> list = null;
        this.lock.readLock().lock();

        for (SynchedEntityData.DataItem<?> dataItem : this.itemsById.values()) {
            if (!dataItem.isSetToDefault()) {
                if (list == null) {
                    list = new ArrayList<>();
                }

                list.add(dataItem.value());
            }
        }

        this.lock.readLock().unlock();
        return list;
    }

    /**
     * Updates the data using the given entries. Used on the client when the update packet is received.
     */
    public void assignValues(List<SynchedEntityData.DataValue<?>> entries) {
        this.lock.writeLock().lock();

        try {
            for (SynchedEntityData.DataValue<?> dataValue : entries) {
                SynchedEntityData.DataItem<?> dataItem = this.itemsById.get(dataValue.id);
                if (dataItem != null) {
                    this.assignValue(dataItem, dataValue);
                    this.entity.onSyncedDataUpdated(dataItem.getAccessor());
                }
            }
        } finally {
            this.lock.writeLock().unlock();
        }

        this.entity.onSyncedDataUpdated(entries);
    }

    private <T> void assignValue(SynchedEntityData.DataItem<T> target, SynchedEntityData.DataValue<?> entry) {
        if (!Objects.equals(entry.serializer(), target.accessor.getSerializer())) {
            throw new IllegalStateException(
                String.format(
                    Locale.ROOT,
                    "Invalid entity data item type for field %d on entity %s: old=%s(%s), new=%s(%s)",
                    target.accessor.getId(),
                    this.entity,
                    target.value,
                    target.value.getClass(),
                    entry.value,
                    entry.value.getClass()
                )
            );
        }

        target.setValue((T)entry.value);
    }

    public boolean isEmpty() {
        return this.itemsById.isEmpty();
    }

    public static class DataItem<T> {
        final EntityDataAccessor<T> accessor;
        T value;
        private final T initialValue;
        private boolean dirty;

        public DataItem(EntityDataAccessor<T> accessor, T value) {
            this.accessor = accessor;
            this.initialValue = value;
            this.value = value;
        }

        public EntityDataAccessor<T> getAccessor() {
            return this.accessor;
        }

        public void setValue(T value) {
            this.value = value;
        }

        public T getValue() {
            return this.value;
        }

        public boolean isDirty() {
            return this.dirty;
        }

        public void setDirty(boolean dirty) {
            this.dirty = dirty;
        }

        public boolean isSetToDefault() {
            return this.initialValue.equals(this.value);
        }

        public SynchedEntityData.DataValue<T> value() {
            return SynchedEntityData.DataValue.create(this.accessor, this.value);
        }
    }

    public record DataValue<T>(int id, EntityDataSerializer<T> serializer, T value) {
        public static <T> SynchedEntityData.DataValue<T> create(EntityDataAccessor<T> dataAccessor, T value) {
            EntityDataSerializer<T> entityDataSerializer = dataAccessor.getSerializer();
            return new SynchedEntityData.DataValue<>(dataAccessor.getId(), entityDataSerializer, entityDataSerializer.copy(value));
        }

        public void write(FriendlyByteBuf buffer) {
            int i = EntityDataSerializers.getSerializedId(this.serializer);
            if (i < 0) {
                throw new EncoderException("Unknown serializer type " + this.serializer);
            }

            buffer.writeByte(this.id);
            buffer.writeVarInt(i);
            this.serializer.write(buffer, this.value);
        }

        public static SynchedEntityData.DataValue<?> read(FriendlyByteBuf buffer, int id) {
            int i = buffer.readVarInt();
            EntityDataSerializer<?> entityDataSerializer = EntityDataSerializers.getSerializer(i);
            if (entityDataSerializer == null) {
                throw new DecoderException("Unknown serializer type " + i);
            } else {
                return read(buffer, id, entityDataSerializer);
            }
        }

        private static <T> SynchedEntityData.DataValue<T> read(FriendlyByteBuf buffer, int id, EntityDataSerializer<T> serializer) {
            return new SynchedEntityData.DataValue<>(id, serializer, serializer.read(buffer));
        }
    }
}

