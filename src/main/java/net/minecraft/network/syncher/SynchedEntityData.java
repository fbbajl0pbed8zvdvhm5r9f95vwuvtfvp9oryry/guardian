package net.minecraft.network.syncher;

import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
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
    private static final int EOF_MARKER = 255;
    private static final int MAX_ID_VALUE = 254;
    private final Entity entity;
    private final Int2ObjectMap<SynchedEntityData.DataItem<?>> itemsById = new Int2ObjectOpenHashMap<>();
    private final ReadWriteLock lock = new ReentrantReadWriteLock();
    private boolean isEmpty = true;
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
        this.isEmpty = false;
        this.lock.writeLock().unlock();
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
        SynchedEntityData.DataItem<T> dataItem = this.getItem(key);
        if (ObjectUtils.notEqual(value, dataItem.getValue())) {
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
     * Encode the given data entries into the buffer.
     */
    public static void pack(@Nullable List<SynchedEntityData.DataItem<?>> entries, FriendlyByteBuf buffer) {
        if (entries != null) {
            for (SynchedEntityData.DataItem<?> dataItem : entries) {
                writeDataItem(buffer, dataItem);
            }
        }

        buffer.writeByte(255);
    }

    /**
     * Gets all data entries which have changed since the last check and clears their dirty flag.
     */
    @Nullable
    public List<SynchedEntityData.DataItem<?>> packDirty() {
        List<SynchedEntityData.DataItem<?>> list = null;
        if (this.isDirty) {
            this.lock.readLock().lock();

            for (SynchedEntityData.DataItem<?> dataItem : this.itemsById.values()) {
                if (dataItem.isDirty()) {
                    dataItem.setDirty(false);
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(dataItem.copy());
                }
            }

            this.lock.readLock().unlock();
        }

        this.isDirty = false;
        return list;
    }

    /**
     * Get all values from the data entries.
     */
    @Nullable
    public List<SynchedEntityData.DataItem<?>> getAll() {
        List<SynchedEntityData.DataItem<?>> list = null;
        this.lock.readLock().lock();

        for (SynchedEntityData.DataItem<?> dataItem : this.itemsById.values()) {
            if (list == null) {
                list = Lists.newArrayList();
            }

            list.add(dataItem.copy());
        }

        this.lock.readLock().unlock();
        return list;
    }

    private static <T> void writeDataItem(FriendlyByteBuf buffer, SynchedEntityData.DataItem<T> entry) {
        EntityDataAccessor<T> entityDataAccessor = entry.getAccessor();
        int i = EntityDataSerializers.getSerializedId(entityDataAccessor.getSerializer());
        if (i < 0) {
            throw new EncoderException("Unknown serializer type " + entityDataAccessor.getSerializer());
        }

        buffer.writeByte(entityDataAccessor.getId());
        buffer.writeVarInt(i);
        entityDataAccessor.getSerializer().write(buffer, entry.getValue());
    }

    /**
     * Decode the data written by {@link #pack}.
     */
    @Nullable
    public static List<SynchedEntityData.DataItem<?>> unpack(FriendlyByteBuf buffer) {
        List<SynchedEntityData.DataItem<?>> list = null;

        int i;
        while ((i = buffer.readUnsignedByte()) != 255) {
            if (list == null) {
                list = Lists.newArrayList();
            }

            int j = buffer.readVarInt();
            EntityDataSerializer<?> entityDataSerializer = EntityDataSerializers.getSerializer(j);
            if (entityDataSerializer == null) {
                throw new DecoderException("Unknown serializer type " + j);
            }

            list.add(genericHelper(buffer, i, entityDataSerializer));
        }

        return list;
    }

    private static <T> SynchedEntityData.DataItem<T> genericHelper(FriendlyByteBuf buffer, int id, EntityDataSerializer<T> serializer) {
        return new SynchedEntityData.DataItem<>(serializer.createAccessor(id), serializer.read(buffer));
    }

    /**
     * Updates the data using the given entries. Used on the client when the update packet is received.
     */
    public void assignValues(List<SynchedEntityData.DataItem<?>> entries) {
        this.lock.writeLock().lock();

        try {
            for (SynchedEntityData.DataItem<?> dataItem : entries) {
                SynchedEntityData.DataItem<?> dataItem2 = this.itemsById.get(dataItem.getAccessor().getId());
                if (dataItem2 != null) {
                    this.assignValue(dataItem2, dataItem);
                    this.entity.onSyncedDataUpdated(dataItem.getAccessor());
                }
            }
        } finally {
            this.lock.writeLock().unlock();
        }

        this.isDirty = true;
    }

    private <T> void assignValue(SynchedEntityData.DataItem<T> target, SynchedEntityData.DataItem<?> source) {
        if (!Objects.equals(source.accessor.getSerializer(), target.accessor.getSerializer())) {
            throw new IllegalStateException(
                String.format(
                    Locale.ROOT,
                    "Invalid entity data item type for field %d on entity %s: old=%s(%s), new=%s(%s)",
                    target.accessor.getId(),
                    this.entity,
                    target.value,
                    target.value.getClass(),
                    source.value,
                    source.value.getClass()
                )
            );
        }

        target.setValue((T)source.getValue());
    }

    public boolean isEmpty() {
        return this.isEmpty;
    }

    /**
     * Clears the dirty flag, marking all entries as unchanged.
     */
    public void clearDirty() {
        this.isDirty = false;
        this.lock.readLock().lock();

        for (SynchedEntityData.DataItem<?> dataItem : this.itemsById.values()) {
            dataItem.setDirty(false);
        }

        this.lock.readLock().unlock();
    }

    public static class DataItem<T> {
        final EntityDataAccessor<T> accessor;
        T value;
        private boolean dirty;

        public DataItem(EntityDataAccessor<T> accessor, T value) {
            this.accessor = accessor;
            this.value = value;
            this.dirty = true;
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

        public SynchedEntityData.DataItem<T> copy() {
            return new SynchedEntityData.DataItem<>(this.accessor, this.accessor.getSerializer().copy(this.value));
        }
    }
}

