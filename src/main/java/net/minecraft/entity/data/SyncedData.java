package net.minecraft.entity.data;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SyncedData {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Map<Class<? extends Entity>, Integer> ENTITY_IDS = Maps.newHashMap();
    private final Entity entity;
    private final Map<Integer, SyncedData.Entry<?>> entries = Maps.newHashMap();
    private final ReadWriteLock lock = new ReentrantReadWriteLock();
    private boolean empty = true;
    private boolean dirty;

    public SyncedData(Entity entity) {
        this.entity = entity;
    }

    public static <T> DataAttribute<T> registerSerializer(Class<? extends Entity> class_, DataSerializer<T> dataSerializer) {
        if (LOGGER.isDebugEnabled()) {
            try {
                Class<?> class_2 = Class.forName(Thread.currentThread().getStackTrace()[2].getClassName());
                if (!class_2.equals(class_)) {
                    LOGGER.debug("defineId called for: {} from {}", class_, class_2, new RuntimeException());
                }
            } catch (ClassNotFoundException var5) {
            }
        }

        int i;
        if (ENTITY_IDS.containsKey(class_)) {
            i = ENTITY_IDS.get(class_) + 1;
        } else {
            int j = 0;
            Class<?> class_3 = class_;

            while (class_3 != Entity.class) {
                class_3 = class_3.getSuperclass();
                if (ENTITY_IDS.containsKey(class_3)) {
                    j = ENTITY_IDS.get(class_3) + 1;
                    break;
                }
            }

            i = j;
        }

        if (i > 254) {
            throw new IllegalArgumentException("Data value id is too big with " + i + "! (Max is " + 254 + ")");
        }

        ENTITY_IDS.put(class_, i);
        return dataSerializer.createAttribute(i);
    }

    public <T> void register(DataAttribute<T> dataAttribute, T object) {
        int i = dataAttribute.getId();
        if (i > 254) {
            throw new IllegalArgumentException("Data value id is too big with " + i + "! (Max is " + 254 + ")");
        }

        if (this.entries.containsKey(i)) {
            throw new IllegalArgumentException("Duplicate id value for " + i + "!");
        }

        if (DataSerializers.getId(dataAttribute.getSerializer()) < 0) {
            throw new IllegalArgumentException("Unregistered serializer " + dataAttribute.getSerializer() + " for " + i + "!");
        }

        this.addEntry(dataAttribute, object);
    }

    private <T> void addEntry(DataAttribute<T> dataAttribute, T object) {
        SyncedData.Entry<T> entry = new SyncedData.Entry<>(dataAttribute, object);
        this.lock.writeLock().lock();
        this.entries.put(dataAttribute.getId(), entry);
        this.empty = false;
        this.lock.writeLock().unlock();
    }

    private <T> SyncedData.Entry<T> getEntry(DataAttribute<T> dataAttribute) {
        this.lock.readLock().lock();

        SyncedData.Entry<T> entry;
        try {
            entry = (SyncedData.Entry<T>)this.entries.get(dataAttribute.getId());
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.of(throwable, "Getting synched entity data");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Synched entity data");
            crashReportCategory.add("Data ID", dataAttribute);
            throw new CrashException(crashReport);
        } finally {
            this.lock.readLock().unlock();
        }

        return entry;
    }

    public <T> T get(DataAttribute<T> dataAttribute) {
        return this.getEntry(dataAttribute).getValue();
    }

    public <T> void set(DataAttribute<T> dataAttribute, T object) {
        SyncedData.Entry<T> entry = this.getEntry(dataAttribute);
        if (ObjectUtils.notEqual(object, entry.getValue())) {
            entry.setValue(object);
            this.entity.onDataValueChanged(dataAttribute);
            entry.setDirty(true);
            this.dirty = true;
        }
    }

    public boolean isDirty() {
        return this.dirty;
    }

    public static void write(List<SyncedData.Entry<?>> list, PacketByteBuf packetByteBuf) throws IOException {
        if (list != null) {
            int i = 0;

            for (int j = list.size(); i < j; i++) {
                writeEntry(packetByteBuf, list.get(i));
            }
        }

        packetByteBuf.writeByte(255);
    }

    @Nullable
    public List<SyncedData.Entry<?>> collectDirty() {
        List<SyncedData.Entry<?>> list = null;
        if (this.dirty) {
            this.lock.readLock().lock();

            for (SyncedData.Entry<?> entry : this.entries.values()) {
                if (entry.isDirty()) {
                    entry.setDirty(false);
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(entry.copy());
                }
            }

            this.lock.readLock().unlock();
        }

        this.dirty = false;
        return list;
    }

    public void write(PacketByteBuf packetByteBuf) throws IOException {
        this.lock.readLock().lock();

        for (SyncedData.Entry<?> entry : this.entries.values()) {
            writeEntry(packetByteBuf, entry);
        }

        this.lock.readLock().unlock();
        packetByteBuf.writeByte(255);
    }

    @Nullable
    public List<SyncedData.Entry<?>> getAll() {
        List<SyncedData.Entry<?>> list = null;
        this.lock.readLock().lock();

        for (SyncedData.Entry<?> entry : this.entries.values()) {
            if (list == null) {
                list = Lists.newArrayList();
            }

            list.add(entry.copy());
        }

        this.lock.readLock().unlock();
        return list;
    }

    private static <T> void writeEntry(PacketByteBuf packetByteBuf, SyncedData.Entry<T> entry) throws IOException {
        DataAttribute<T> dataAttribute = entry.getAttribute();
        int i = DataSerializers.getId(dataAttribute.getSerializer());
        if (i < 0) {
            throw new EncoderException("Unknown serializer type " + dataAttribute.getSerializer());
        }

        packetByteBuf.writeByte(dataAttribute.getId());
        packetByteBuf.writeVarInt(i);
        dataAttribute.getSerializer().write(packetByteBuf, entry.getValue());
    }

    @Nullable
    public static List<SyncedData.Entry<?>> read(PacketByteBuf packetByteBuf) throws IOException {
        List<SyncedData.Entry<?>> list = null;

        int i;
        while ((i = packetByteBuf.readUnsignedByte()) != 255) {
            if (list == null) {
                list = Lists.newArrayList();
            }

            int j = packetByteBuf.readVarInt();
            DataSerializer<?> dataSerializer = DataSerializers.get(j);
            if (dataSerializer == null) {
                throw new DecoderException("Unknown serializer type " + j);
            }

            list.add(m_34539936(packetByteBuf, i, dataSerializer));
        }

        return list;
    }

    private static <T> SyncedData.Entry<T> m_34539936(PacketByteBuf packetByteBuf, int i, DataSerializer<T> dataSerializer) {
        return new SyncedData.Entry<>(dataSerializer.createAttribute(i), dataSerializer.read(packetByteBuf));
    }

    @Environment(EnvType.CLIENT)
    public void update(List<SyncedData.Entry<?>> list) {
        this.lock.writeLock().lock();

        for (SyncedData.Entry<?> entry : list) {
            SyncedData.Entry<?> entry2 = this.entries.get(entry.getAttribute().getId());
            if (entry2 != null) {
                this.updateValue(entry2, entry);
                this.entity.onDataValueChanged(entry.getAttribute());
            }
        }

        this.lock.writeLock().unlock();
        this.dirty = true;
    }

    @Environment(EnvType.CLIENT)
    private <T> void updateValue(SyncedData.Entry<T> entry, SyncedData.Entry<?> entry2) {
        if (!Objects.equals(entry2.attribute.getSerializer(), entry.attribute.getSerializer())) {
            throw new IllegalStateException(
                String.format(
                    "Invalid entity data item type for field %d on entity %s: old=%s(%s), new=%s(%s)",
                    entry.attribute.getId(),
                    this.entity,
                    entry.value,
                    entry.value.getClass(),
                    entry2.value,
                    entry2.value.getClass()
                )
            );
        }

        entry.setValue((T)entry2.getValue());
    }

    public boolean isEmpty() {
        return this.empty;
    }

    public void markClean() {
        this.dirty = false;
        this.lock.readLock().lock();

        for (SyncedData.Entry<?> entry : this.entries.values()) {
            entry.setDirty(false);
        }

        this.lock.readLock().unlock();
    }

    public static class Entry<T> {
        private final DataAttribute<T> attribute;
        private T value;
        private boolean dirty;

        public Entry(DataAttribute<T> dataAttribute, T object) {
            this.attribute = dataAttribute;
            this.value = object;
            this.dirty = true;
        }

        public DataAttribute<T> getAttribute() {
            return this.attribute;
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

        public SyncedData.Entry<T> copy() {
            return new SyncedData.Entry<>(this.attribute, this.attribute.getSerializer().copy(this.value));
        }
    }
}

