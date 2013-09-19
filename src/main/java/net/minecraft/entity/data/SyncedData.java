package net.minecraft.entity.data;

import java.io.DataInput;
import java.io.DataOutput;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.Vec3i;

public class SyncedData {
    private final Entity entity;
    private boolean empty = true;
    private static final HashMap DATA_TYPES = new HashMap();
    private final Map entries = new HashMap();
    private boolean dirty;
    private ReadWriteLock lock = new ReentrantReadWriteLock();

    public SyncedData(Entity var1) {
        this.entity = var1;
    }

    public void register(int var1, Object var2) {
        Integer var3 = (Integer)DATA_TYPES.get(var2.getClass());
        if (var3 == null) {
            throw new IllegalArgumentException("Unknown data type: " + var2.getClass());
        }

        if (var1 > 31) {
            throw new IllegalArgumentException("Data value id is too big with " + var1 + "! (Max is " + 31 + ")");
        }

        if (this.entries.containsKey(var1)) {
            throw new IllegalArgumentException("Duplicate id value for " + var1 + "!");
        }

        SyncedData__Entry var4 = new SyncedData__Entry(var3, var1, var2);
        this.lock.writeLock().lock();
        this.entries.put(var1, var4);
        this.lock.writeLock().unlock();
        this.empty = false;
    }

    public void add(int var1, int var2) {
        SyncedData__Entry var3 = new SyncedData__Entry(var2, var1, null);
        this.lock.writeLock().lock();
        this.entries.put(var1, var3);
        this.lock.writeLock().unlock();
        this.empty = false;
    }

    public byte getByte(int var1) {
        return (Byte)this.getEntry(var1).getValue();
    }

    public short getShort(int var1) {
        return (Short)this.getEntry(var1).getValue();
    }

    public int getInt(int var1) {
        return (Integer)this.getEntry(var1).getValue();
    }

    public float getFloat(int var1) {
        return (Float)this.getEntry(var1).getValue();
    }

    public String getString(int var1) {
        return (String)this.getEntry(var1).getValue();
    }

    public ItemStack getItem(int var1) {
        return (ItemStack)this.getEntry(var1).getValue();
    }

    private SyncedData__Entry getEntry(int var1) {
        this.lock.readLock().lock();

        SyncedData__Entry var2;
        try {
            var2 = (SyncedData__Entry)this.entries.get(var1);
        } catch (Throwable var6) {
            CrashReport var4 = CrashReport.of(var6, "Getting synched entity data");
            CrashReportCategory var5 = var4.addCategory("Synched entity data");
            var5.add("Data ID", var1);
            throw new CrashException(var4);
        }

        this.lock.readLock().unlock();
        return var2;
    }

    public void update(int var1, Object var2) {
        SyncedData__Entry var3 = this.getEntry(var1);
        if (var2 == null != (var3.getValue() == null) || !var2.equals(var3.getValue())) {
            var3.setValue(var2);
            this.entity.onDataValueChanged(var1);
            var3.setDirty(true);
            this.dirty = true;
        }
    }

    public void markDirty(int var1) {
        SyncedData__Entry.setModified(this.getEntry(var1), true);
        this.dirty = true;
    }

    public boolean isDirty() {
        return this.dirty;
    }

    public static void serialize(List var0, DataOutput var1) {
        if (var0 != null) {
            for (SyncedData__Entry var3 : var0) {
                serialize(var1, var3);
            }
        }

        var1.writeByte(127);
    }

    public List collectDirty() {
        ArrayList var1 = null;
        if (this.dirty) {
            this.lock.readLock().lock();

            for (SyncedData__Entry var3 : this.entries.values()) {
                if (var3.isDirty()) {
                    var3.setDirty(false);
                    if (var1 == null) {
                        var1 = new ArrayList();
                    }

                    var1.add(var3);
                }
            }

            this.lock.readLock().unlock();
        }

        this.dirty = false;
        return var1;
    }

    public void serialize(DataOutput var1) {
        this.lock.readLock().lock();

        for (SyncedData__Entry var3 : this.entries.values()) {
            serialize(var1, var3);
        }

        this.lock.readLock().unlock();
        var1.writeByte(127);
    }

    public List getAll() {
        ArrayList var1 = null;
        this.lock.readLock().lock();

        for (SyncedData__Entry var3 : this.entries.values()) {
            if (var1 == null) {
                var1 = new ArrayList();
            }

            var1.add(var3);
        }

        this.lock.readLock().unlock();
        return var1;
    }

    private static void serialize(DataOutput var0, SyncedData__Entry var1) {
        int var2 = (var1.getType() << 5 | var1.getId() & 31) & 0xFF;
        var0.writeByte(var2);
        switch (var1.getType()) {
            case 0:
                var0.writeByte((Byte)var1.getValue());
                break;
            case 1:
                var0.writeShort((Short)var1.getValue());
                break;
            case 2:
                var0.writeInt((Integer)var1.getValue());
                break;
            case 3:
                var0.writeFloat((Float)var1.getValue());
                break;
            case 4:
                Packet.writeString((String)var1.getValue(), var0);
                break;
            case 5:
                ItemStack var4 = (ItemStack)var1.getValue();
                Packet.writeItem(var4, var0);
                break;
            case 6:
                Vec3i var3 = (Vec3i)var1.getValue();
                var0.writeInt(var3.x);
                var0.writeInt(var3.y);
                var0.writeInt(var3.z);
        }
    }

    public static List deserialize(DataInput var0) {
        ArrayList var1 = null;

        for (byte var2 = var0.readByte(); var2 != 127; var2 = var0.readByte()) {
            if (var1 == null) {
                var1 = new ArrayList();
            }

            int var3 = (var2 & 224) >> 5;
            int var4 = var2 & 31;
            SyncedData__Entry var5 = null;
            switch (var3) {
                case 0:
                    var5 = new SyncedData__Entry(var3, var4, var0.readByte());
                    break;
                case 1:
                    var5 = new SyncedData__Entry(var3, var4, var0.readShort());
                    break;
                case 2:
                    var5 = new SyncedData__Entry(var3, var4, var0.readInt());
                    break;
                case 3:
                    var5 = new SyncedData__Entry(var3, var4, var0.readFloat());
                    break;
                case 4:
                    var5 = new SyncedData__Entry(var3, var4, Packet.readString(var0, 64));
                    break;
                case 5:
                    var5 = new SyncedData__Entry(var3, var4, Packet.readItem(var0));
                    break;
                case 6:
                    int var6 = var0.readInt();
                    int var7 = var0.readInt();
                    int var8 = var0.readInt();
                    var5 = new SyncedData__Entry(var3, var4, new Vec3i(var6, var7, var8));
            }

            var1.add(var5);
        }

        return var1;
    }

    @Environment(EnvType.CLIENT)
    public void update(List var1) {
        this.lock.writeLock().lock();

        for (SyncedData__Entry var3 : var1) {
            SyncedData__Entry var4 = (SyncedData__Entry)this.entries.get(var3.getId());
            if (var4 != null) {
                var4.setValue(var3.getValue());
                this.entity.onDataValueChanged(var3.getId());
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
        DATA_TYPES.put(Vec3i.class, 6);
    }
}

