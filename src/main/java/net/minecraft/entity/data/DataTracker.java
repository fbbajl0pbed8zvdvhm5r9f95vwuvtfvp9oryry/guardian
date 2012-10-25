package net.minecraft.entity.data;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.math.BlockPos;

public class DataTracker {
    private static final HashMap field_3419 = new HashMap();
    private final Map entries = new HashMap();
    private boolean dirty;
    private ReadWriteLock lock = new ReentrantReadWriteLock();

    public void track(int var1, Object var2) {
        Integer var3 = (Integer)field_3419.get(var2.getClass());
        if (var3 == null) {
            throw new IllegalArgumentException("Unknown data type: " + var2.getClass());
        }

        if (var1 > 31) {
            throw new IllegalArgumentException("Data value id is too big with " + var1 + "! (Max is " + 31 + ")");
        }

        if (this.entries.containsKey(var1)) {
            throw new IllegalArgumentException("Duplicate id value for " + var1 + "!");
        }

        class_879 var4 = new class_879(var3, var1, var2);
        this.lock.writeLock().lock();
        this.entries.put(var1, var4);
        this.lock.writeLock().unlock();
    }

    public void addEntry(int var1, int var2) {
        class_879 var3 = new class_879(var2, var1, null);
        this.lock.writeLock().lock();
        this.entries.put(var1, var3);
        this.lock.writeLock().unlock();
    }

    public byte getByte(int var1) {
        return (Byte)this.method_2706(var1).method_2710();
    }

    public short getShort(int var1) {
        return (Short)this.method_2706(var1).method_2710();
    }

    public int getInt(int var1) {
        return (Integer)this.method_2706(var1).method_2710();
    }

    public String getString(int var1) {
        return (String)this.method_2706(var1).method_2710();
    }

    public ItemStack getStack(int var1) {
        return (ItemStack)this.method_2706(var1).method_2710();
    }

    private class_879 method_2706(int var1) {
        this.lock.readLock().lock();

        class_879 var2;
        try {
            var2 = (class_879)this.entries.get(var1);
        } catch (Throwable var5) {
            CrashReport var4 = new CrashReport("getting synched entity data", var5);
            var4.method_22517("EntityData ID", var1);
            throw new CrashException(var4);
        }

        this.lock.readLock().unlock();
        return var2;
    }

    public void setProperty(int var1, Object var2) {
        class_879 var3 = this.method_2706(var1);
        if (!var2.equals(var3.method_2710())) {
            var3.method_2708(var2);
            var3.method_2709(true);
            this.dirty = true;
        }
    }

    public void markDirty(int var1) {
        class_879.method_4492(this.method_2706(var1), true);
        this.dirty = true;
    }

    public boolean isDirty() {
        return this.dirty;
    }

    public static void method_2699(List var0, DataOutputStream var1) {
        if (var0 != null) {
            for (class_879 var3 : var0) {
                method_2697(var1, var3);
            }
        }

        var1.writeByte(127);
    }

    public List getChangedEntries() {
        ArrayList var1 = null;
        if (this.dirty) {
            this.lock.readLock().lock();

            for (class_879 var3 : this.entries.values()) {
                if (var3.method_2712()) {
                    var3.method_2709(false);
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

    public void method_2696(DataOutputStream var1) {
        this.lock.readLock().lock();

        for (class_879 var3 : this.entries.values()) {
            method_2697(var1, var3);
        }

        this.lock.readLock().unlock();
        var1.writeByte(127);
    }

    public List getEntries() {
        ArrayList var1 = null;
        this.lock.readLock().lock();

        for (class_879 var3 : this.entries.values()) {
            if (var1 == null) {
                var1 = new ArrayList();
            }

            var1.add(var3);
        }

        this.lock.readLock().unlock();
        return var1;
    }

    private static void method_2697(DataOutputStream var0, class_879 var1) {
        int var2 = (var1.method_2711() << 5 | var1.method_2707() & 31) & 0xFF;
        var0.writeByte(var2);
        switch (var1.method_2711()) {
            case 0:
                var0.writeByte((Byte)var1.method_2710());
                break;
            case 1:
                var0.writeShort((Short)var1.method_2710());
                break;
            case 2:
                var0.writeInt((Integer)var1.method_2710());
                break;
            case 3:
                var0.writeFloat((Float)var1.method_2710());
                break;
            case 4:
                Packet.putString((String)var1.method_2710(), var0);
                break;
            case 5:
                ItemStack var4 = (ItemStack)var1.method_2710();
                if (var4 == null) {
                    var0.writeShort(-1);
                } else {
                    var0.writeShort(var4.getItem().id);
                    var0.writeByte(var4.count);
                    var0.writeShort(var4.getData());
                }
                break;
            case 6:
                BlockPos var3 = (BlockPos)var1.method_2710();
                var0.writeInt(var3.x);
                var0.writeInt(var3.y);
                var0.writeInt(var3.z);
        }
    }

    public static List method_2695(DataInputStream var0) {
        ArrayList var1 = null;

        for (byte var2 = var0.readByte(); var2 != 127; var2 = var0.readByte()) {
            if (var1 == null) {
                var1 = new ArrayList();
            }

            int var3 = (var2 & 224) >> 5;
            int var4 = var2 & 31;
            class_879 var5 = null;
            switch (var3) {
                case 0:
                    var5 = new class_879(var3, var4, var0.readByte());
                    break;
                case 1:
                    var5 = new class_879(var3, var4, var0.readShort());
                    break;
                case 2:
                    var5 = new class_879(var3, var4, var0.readInt());
                    break;
                case 3:
                    var5 = new class_879(var3, var4, var0.readFloat());
                    break;
                case 4:
                    var5 = new class_879(var3, var4, Packet.getString(var0, 64));
                    break;
                case 5:
                    short var6 = var0.readShort();
                    if (var6 > -1) {
                        byte var10 = var0.readByte();
                        short var11 = var0.readShort();
                        var5 = new class_879(var3, var4, new ItemStack(var6, var10, var11));
                    } else {
                        var5 = new class_879(var3, var4, null);
                    }
                    break;
                case 6:
                    int var7 = var0.readInt();
                    int var8 = var0.readInt();
                    int var9 = var0.readInt();
                    var5 = new class_879(var3, var4, new BlockPos(var7, var8, var9));
            }

            var1.add(var5);
        }

        return var1;
    }

    @Environment(EnvType.CLIENT)
    public void writeUpdatedEntries(List var1) {
        this.lock.writeLock().lock();

        for (class_879 var3 : var1) {
            class_879 var4 = (class_879)this.entries.get(var3.method_2707());
            if (var4 != null) {
                var4.method_2708(var3.method_2710());
            }
        }

        this.lock.writeLock().unlock();
    }

    static {
        field_3419.put(Byte.class, 0);
        field_3419.put(Short.class, 1);
        field_3419.put(Integer.class, 2);
        field_3419.put(Float.class, 3);
        field_3419.put(String.class, 4);
        field_3419.put(ItemStack.class, 5);
        field_3419.put(BlockPos.class, 6);
    }
}

