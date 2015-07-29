package net.minecraft.entity.data;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Rotation;
import org.apache.commons.lang3.ObjectUtils;

public class SyncedData {
    private final Entity entity;
    private boolean empty = true;
    private static final Map<Class<?>, Integer> DATA_TYPES = Maps.newHashMap();
    private final Map<Integer, SyncedData.Entry> entries = Maps.newHashMap();
    private boolean dirty;
    private final ReadWriteLock lock = new ReentrantReadWriteLock();
    private static final Map<Class<? extends Entity>, Integer> ENTITY_IDS = Maps.newHashMap();

    public SyncedData(Entity entity) {
        this.entity = entity;
    }

    public static int registerEntity(Class<? extends Entity> class_) {
        int i;
        if (ENTITY_IDS.containsKey(class_)) {
            i = ENTITY_IDS.get(class_) + 1;
        } else {
            int j = 0;
            Class<?> class_2 = class_;

            while (class_2 != Entity.class) {
                class_2 = class_2.getSuperclass();
                if (ENTITY_IDS.containsKey(class_2)) {
                    j = ENTITY_IDS.get(class_2) + 1;
                    break;
                }
            }

            i = j;
        }

        if (i > 31) {
            throw new IllegalArgumentException("Data value id is too big with " + i + "! (Max is " + 31 + ")");
        }

        ENTITY_IDS.put(class_, i);
        return i;
    }

    public <T> void register(int i, T object) {
        if (i > 31) {
            throw new IllegalArgumentException("Data value id is too big with " + i + "! (Max is " + 31 + ")");
        }

        Integer integer = DATA_TYPES.get(object.getClass());
        if (integer == null) {
            throw new IllegalArgumentException("Unknown data type: " + object.getClass());
        }

        if (i > 31) {
            throw new IllegalArgumentException("Data value id is too big with " + i + "! (Max is " + 31 + ")");
        }

        if (this.entries.containsKey(i)) {
            throw new IllegalArgumentException("Duplicate id value for " + i + "!");
        }

        this.add(i, integer, object);
    }

    public void register(int i, int j) {
        if (i > 31) {
            throw new IllegalArgumentException("Data value id is too big with " + i + "! (Max is " + 31 + ")");
        }

        this.add(i, j, null);
    }

    private void add(int i, int j, Object object) {
        SyncedData.Entry entry = new SyncedData.Entry(j, i, object);
        this.lock.writeLock().lock();
        this.entries.put(i, entry);
        this.lock.writeLock().unlock();
        this.empty = false;
    }

    public byte getByte(int i) {
        return (Byte)this.getEntry(i).getValue();
    }

    public short getShort(int i) {
        return (Short)this.getEntry(i).getValue();
    }

    public int getInt(int i) {
        return (Integer)this.getEntry(i).getValue();
    }

    public float getFloat(int i) {
        return (Float)this.getEntry(i).getValue();
    }

    public String getString(int i) {
        return (String)this.getEntry(i).getValue();
    }

    public ItemStack getItem(int i) {
        return (ItemStack)this.getEntry(i).getValue();
    }

    private SyncedData.Entry getEntry(int i) {
        this.lock.readLock().lock();

        SyncedData.Entry entry;
        try {
            entry = this.entries.get(i);
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.of(throwable, "Getting synched entity data");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Synched entity data");
            crashReportCategory.add("Data ID", i);
            throw new CrashException(crashReport);
        }

        this.lock.readLock().unlock();
        return entry;
    }

    public BlockPos getBlockPos(int i) {
        return (BlockPos)this.getEntry(i).getValue();
    }

    public Rotation getRotation(int i) {
        return (Rotation)this.getEntry(i).getValue();
    }

    public <T> void update(int i, T object) {
        SyncedData.Entry entry = this.getEntry(i);
        if (ObjectUtils.notEqual(object, entry.getValue())) {
            entry.setValue(object);
            this.entity.onDataValueChanged(i);
            entry.setDirty(true);
            this.dirty = true;
        }
    }

    public void markDirty(int i) {
        this.getEntry(i).dirty = true;
        this.dirty = true;
    }

    public boolean isDirty() {
        return this.dirty;
    }

    public static void write(List<SyncedData.Entry> list, PacketByteBuf packetByteBuf) throws IOException {
        if (list != null) {
            for (SyncedData.Entry entry : list) {
                writeEntry(packetByteBuf, entry);
            }
        }

        packetByteBuf.writeByte(127);
    }

    public List<SyncedData.Entry> collectDirty() {
        List<SyncedData.Entry> list = null;
        if (this.dirty) {
            this.lock.readLock().lock();

            for (SyncedData.Entry entry : this.entries.values()) {
                if (entry.isDirty()) {
                    entry.setDirty(false);
                    if (list == null) {
                        list = Lists.newArrayList();
                    }

                    list.add(entry);
                }
            }

            this.lock.readLock().unlock();
        }

        this.dirty = false;
        return list;
    }

    public void write(PacketByteBuf packetByteBuf) throws IOException {
        this.lock.readLock().lock();

        for (SyncedData.Entry entry : this.entries.values()) {
            writeEntry(packetByteBuf, entry);
        }

        this.lock.readLock().unlock();
        packetByteBuf.writeByte(127);
    }

    public List<SyncedData.Entry> getAll() {
        List<SyncedData.Entry> list = null;
        this.lock.readLock().lock();

        for (SyncedData.Entry entry : this.entries.values()) {
            if (list == null) {
                list = Lists.newArrayList();
            }

            list.add(entry);
        }

        this.lock.readLock().unlock();
        return list;
    }

    private static void writeEntry(PacketByteBuf packetByteBuf, SyncedData.Entry entry) throws IOException {
        int i = (entry.getType() << 5 | entry.getId() & 31) & 0xFF;
        packetByteBuf.writeByte(i);
        switch (entry.getType()) {
            case 0:
                packetByteBuf.writeByte((Byte)entry.getValue());
                break;
            case 1:
                packetByteBuf.writeShort((Short)entry.getValue());
                break;
            case 2:
                packetByteBuf.writeInt((Integer)entry.getValue());
                break;
            case 3:
                packetByteBuf.writeFloat((Float)entry.getValue());
                break;
            case 4:
                packetByteBuf.writeString((String)entry.getValue());
                break;
            case 5:
                ItemStack itemStack = (ItemStack)entry.getValue();
                packetByteBuf.writeItem(itemStack);
                break;
            case 6:
                BlockPos blockPos = (BlockPos)entry.getValue();
                packetByteBuf.writeInt(blockPos.getX());
                packetByteBuf.writeInt(blockPos.getY());
                packetByteBuf.writeInt(blockPos.getZ());
                break;
            case 7:
                Rotation rotation = (Rotation)entry.getValue();
                packetByteBuf.writeFloat(rotation.getPitch());
                packetByteBuf.writeFloat(rotation.getYaw());
                packetByteBuf.writeFloat(rotation.getRoll());
        }
    }

    public static List<SyncedData.Entry> read(PacketByteBuf packetByteBuf) throws IOException {
        List<SyncedData.Entry> list = null;

        for (int i = packetByteBuf.readByte(); i != 127; i = packetByteBuf.readByte()) {
            if (list == null) {
                list = Lists.newArrayList();
            }

            int j = (i & 224) >> 5;
            int k = i & 31;
            SyncedData.Entry entry = null;
            switch (j) {
                case 0:
                    entry = new SyncedData.Entry(j, k, packetByteBuf.readByte());
                    break;
                case 1:
                    entry = new SyncedData.Entry(j, k, packetByteBuf.readShort());
                    break;
                case 2:
                    entry = new SyncedData.Entry(j, k, packetByteBuf.readInt());
                    break;
                case 3:
                    entry = new SyncedData.Entry(j, k, packetByteBuf.readFloat());
                    break;
                case 4:
                    entry = new SyncedData.Entry(j, k, packetByteBuf.readString(32767));
                    break;
                case 5:
                    entry = new SyncedData.Entry(j, k, packetByteBuf.readItem());
                    break;
                case 6:
                    int l = packetByteBuf.readInt();
                    int m = packetByteBuf.readInt();
                    int n = packetByteBuf.readInt();
                    entry = new SyncedData.Entry(j, k, new BlockPos(l, m, n));
                    break;
                case 7:
                    float f = packetByteBuf.readFloat();
                    float g = packetByteBuf.readFloat();
                    float h = packetByteBuf.readFloat();
                    entry = new SyncedData.Entry(j, k, new Rotation(f, g, h));
            }

            list.add(entry);
        }

        return list;
    }

    @Environment(EnvType.CLIENT)
    public void update(List<SyncedData.Entry> list) {
        this.lock.writeLock().lock();

        for (SyncedData.Entry entry : list) {
            SyncedData.Entry entry2 = this.entries.get(entry.getId());
            if (entry2 != null) {
                entry2.setValue(entry.getValue());
                this.entity.onDataValueChanged(entry.getId());
            }
        }

        this.lock.writeLock().unlock();
        this.dirty = true;
    }

    public boolean isEmpty() {
        return this.empty;
    }

    public void markClean() {
        this.dirty = false;
    }

    static {
        DATA_TYPES.put(Byte.class, 0);
        DATA_TYPES.put(Short.class, 1);
        DATA_TYPES.put(Integer.class, 2);
        DATA_TYPES.put(Float.class, 3);
        DATA_TYPES.put(String.class, 4);
        DATA_TYPES.put(ItemStack.class, 5);
        DATA_TYPES.put(BlockPos.class, 6);
        DATA_TYPES.put(Rotation.class, 7);
    }

    public static class Entry {
        private final int type;
        private final int id;
        private Object value;
        private boolean dirty;

        public Entry(int i, int j, Object object) {
            this.id = j;
            this.value = object;
            this.type = i;
            this.dirty = true;
        }

        public int getId() {
            return this.id;
        }

        public void setValue(Object object) {
            this.value = object;
        }

        public Object getValue() {
            return this.value;
        }

        public int getType() {
            return this.type;
        }

        public boolean isDirty() {
            return this.dirty;
        }

        public void setDirty(boolean bl) {
            this.dirty = bl;
        }
    }
}

