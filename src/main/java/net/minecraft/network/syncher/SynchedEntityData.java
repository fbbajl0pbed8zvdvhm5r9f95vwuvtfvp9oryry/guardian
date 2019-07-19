package net.minecraft.network.syncher;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SynchedEntityData {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Map<Class<? extends Entity>, Integer> ENTITY_ID_POOL = Maps.newHashMap();
    private final Entity entity;
    private final Map<Integer, DataItem<?>> itemsById = Maps.newHashMap();
    private final ReadWriteLock lock = new ReentrantReadWriteLock();
    private boolean isEmpty = true;
    private boolean isDirty;

    public SynchedEntityData(Entity entity) {
        this.entity = entity;
    }

    public static <T> EntityDataAccessor<T> defineId(Class<? extends Entity> class_, EntityDataSerializer<T> entityDataSerializer) {
        if (LOGGER.isDebugEnabled()) {
            try {
                Class<?> class_2 = Class.forName(Thread.currentThread().getStackTrace()[2].getClassName());
                if (!class_2.equals(class_)) {
                    LOGGER.debug((String)"defineId called for: {} from {}", (Object)class_, class_2, new RuntimeException());
                }
            } catch (ClassNotFoundException var5) {
            }
        }

        int k;
        if (ENTITY_ID_POOL.containsKey(class_)) {
            k = (Integer)ENTITY_ID_POOL.get(class_) + 1;
        } else {
            int j = 0;
            Class<?> class_3 = class_;

            while(class_3 != Entity.class) {
                class_3 = class_3.getSuperclass();
                if (ENTITY_ID_POOL.containsKey(class_3)) {
                    j = (Integer)ENTITY_ID_POOL.get(class_3) + 1;
                    break;
                }
            }

            k = j;
        }

        if (k > 254) {
            throw new IllegalArgumentException("Data value id is too big with " + k + "! (Max is " + 254 + ")");
        } else {
            ENTITY_ID_POOL.put(class_, k);
            return entityDataSerializer.createAccessor(k);
        }
    }

    public <T> void define(EntityDataAccessor<T> entityDataAccessor, T object) {
        int i = entityDataAccessor.getId();
        if (i > 254) {
            throw new IllegalArgumentException("Data value id is too big with " + i + "! (Max is " + 254 + ")");
        } else if (this.itemsById.containsKey(i)) {
            throw new IllegalArgumentException("Duplicate id value for " + i + "!");
        } else if (EntityDataSerializers.getSerializedId(entityDataAccessor.getSerializer()) < 0) {
            throw new IllegalArgumentException("Unregistered serializer " + entityDataAccessor.getSerializer() + " for " + i + "!");
        } else {
            this.createDataItem(entityDataAccessor, object);
        }
    }

    private <T> void createDataItem(EntityDataAccessor<T> entityDataAccessor, T object) {
        DataItem<T> dataItem = new DataItem(entityDataAccessor, object);
        this.lock.writeLock().lock();
        this.itemsById.put(entityDataAccessor.getId(), dataItem);
        this.isEmpty = false;
        this.lock.writeLock().unlock();
    }

    private <T> DataItem<T> getItem(EntityDataAccessor<T> entityDataAccessor) {
        this.lock.readLock().lock();

        DataItem dataItem;
        try {
            dataItem = (DataItem)this.itemsById.get(entityDataAccessor.getId());
        } catch (Throwable var9) {
            CrashReport crashReport = CrashReport.forThrowable(var9, "Getting synched entity data");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Synched entity data");
            crashReportCategory.setDetail("Data ID", (Object)entityDataAccessor);
            throw new ReportedException(crashReport);
        } finally {
            this.lock.readLock().unlock();
        }

        return dataItem;
    }

    public <T> T get(EntityDataAccessor<T> entityDataAccessor) {
        return this.getItem(entityDataAccessor).getValue();
    }

    public <T> void set(EntityDataAccessor<T> entityDataAccessor, T object) {
        DataItem<T> dataItem = this.getItem(entityDataAccessor);
        if (ObjectUtils.notEqual(object, dataItem.getValue())) {
            dataItem.setValue(object);
            this.entity.onSyncedDataUpdated(entityDataAccessor);
            dataItem.setDirty(true);
            this.isDirty = true;
        }

    }

    public boolean isDirty() {
        return this.isDirty;
    }

    public static void pack(List<DataItem<?>> list, FriendlyByteBuf friendlyByteBuf) throws IOException {
        if (list != null) {
            int i = 0;

            for(int j = list.size(); i < j; ++i) {
                writeDataItem(friendlyByteBuf, (DataItem)list.get(i));
            }
        }

        friendlyByteBuf.writeByte(255);
    }

    @Nullable
    public List<DataItem<?>> packDirty() {
        List<DataItem<?>> list = null;
        if (this.isDirty) {
            this.lock.readLock().lock();
            Iterator var2 = this.itemsById.values().iterator();

            while(var2.hasNext()) {
                DataItem<?> dataItem = (DataItem)var2.next();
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

    public void packAll(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.lock.readLock().lock();
        Iterator var2 = this.itemsById.values().iterator();

        while(var2.hasNext()) {
            DataItem<?> dataItem = (DataItem)var2.next();
            writeDataItem(friendlyByteBuf, dataItem);
        }

        this.lock.readLock().unlock();
        friendlyByteBuf.writeByte(255);
    }

    @Nullable
    public List<DataItem<?>> getAll() {
        List<DataItem<?>> list = null;
        this.lock.readLock().lock();

        DataItem dataItem;
        for(Iterator var2 = this.itemsById.values().iterator(); var2.hasNext(); list.add(dataItem.copy())) {
            dataItem = (DataItem)var2.next();
            if (list == null) {
                list = Lists.newArrayList();
            }
        }

        this.lock.readLock().unlock();
        return list;
    }

    private static <T> void writeDataItem(FriendlyByteBuf friendlyByteBuf, DataItem<T> dataItem) throws IOException {
        EntityDataAccessor<T> entityDataAccessor = dataItem.getAccessor();
        int i = EntityDataSerializers.getSerializedId(entityDataAccessor.getSerializer());
        if (i < 0) {
            throw new EncoderException("Unknown serializer type " + entityDataAccessor.getSerializer());
        } else {
            friendlyByteBuf.writeByte(entityDataAccessor.getId());
            friendlyByteBuf.writeVarInt(i);
            entityDataAccessor.getSerializer().write(friendlyByteBuf, dataItem.getValue());
        }
    }

    @Nullable
    public static List<DataItem<?>> unpack(FriendlyByteBuf friendlyByteBuf) throws IOException {
        List<DataItem<?>> list = null;

        short i;
        while((i = friendlyByteBuf.readUnsignedByte()) != 255) {
            if (list == null) {
                list = Lists.newArrayList();
            }

            int j = friendlyByteBuf.readVarInt();
            EntityDataSerializer<?> entityDataSerializer = EntityDataSerializers.getSerializer(j);
            if (entityDataSerializer == null) {
                throw new DecoderException("Unknown serializer type " + j);
            }

            list.add(genericHelper(friendlyByteBuf, i, entityDataSerializer));
        }

        return list;
    }

    private static <T> DataItem<T> genericHelper(FriendlyByteBuf friendlyByteBuf, int i, EntityDataSerializer<T> entityDataSerializer) {
        return new DataItem(entityDataSerializer.createAccessor(i), entityDataSerializer.read(friendlyByteBuf));
    }

    @Environment(EnvType.CLIENT)
    public void assignValues(List<DataItem<?>> list) {
        this.lock.writeLock().lock();
        Iterator var2 = list.iterator();

        while(var2.hasNext()) {
            DataItem<?> dataItem = (DataItem)var2.next();
            DataItem<?> dataItem2 = (DataItem)this.itemsById.get(dataItem.getAccessor().getId());
            if (dataItem2 != null) {
                this.assignValue(dataItem2, dataItem);
                this.entity.onSyncedDataUpdated(dataItem.getAccessor());
            }
        }

        this.lock.writeLock().unlock();
        this.isDirty = true;
    }

    @Environment(EnvType.CLIENT)
    private <T> void assignValue(DataItem<T> dataItem, DataItem<?> dataItem2) {
        if (!Objects.equals(dataItem2.accessor.getSerializer(), dataItem.accessor.getSerializer())) {
            throw new IllegalStateException(String.format("Invalid entity data item type for field %d on entity %s: old=%s(%s), new=%s(%s)", dataItem.accessor.getId(), this.entity, dataItem.value, dataItem.value.getClass(), dataItem2.value, dataItem2.value.getClass()));
        } else {
            dataItem.setValue(dataItem2.getValue());
        }
    }

    public boolean isEmpty() {
        return this.isEmpty;
    }

    public void clearDirty() {
        this.isDirty = false;
        this.lock.readLock().lock();
        Iterator var1 = this.itemsById.values().iterator();

        while(var1.hasNext()) {
            DataItem<?> dataItem = (DataItem)var1.next();
            dataItem.setDirty(false);
        }

        this.lock.readLock().unlock();
    }

    public static class DataItem<T> {
        private final EntityDataAccessor<T> accessor;
        private T value;
        private boolean dirty;

        public DataItem(EntityDataAccessor<T> entityDataAccessor, T object) {
            this.accessor = entityDataAccessor;
            this.value = object;
            this.dirty = true;
        }

        public EntityDataAccessor<T> getAccessor() {
            return this.accessor;
        }

        public void setValue(T object) {
            this.value = object;
        }

        public T getValue() {
            return this.value;
        }

        public boolean isDirty() {
            return this.dirty;
        }

        public void setDirty(boolean bl) {
            this.dirty = bl;
        }

        public DataItem<T> copy() {
            return new DataItem(this.accessor, this.accessor.getSerializer().copy(this.value));
        }
    }
}

