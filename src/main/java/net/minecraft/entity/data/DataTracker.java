package net.minecraft.entity.data;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.EulerAngle;
import org.apache.commons.lang3.ObjectUtils;

public class DataTracker {
    private final Entity entity;
    private boolean empty = true;
    private static final Map trackedEntities = Maps.newHashMap();
    private final Map entries = Maps.newHashMap();
    private boolean dirty;
    private ReadWriteLock lock = new ReentrantReadWriteLock();

    public DataTracker(Entity var1) {
        this.entity = var1;
    }

    public void track(int var1, Object var2) {
        Integer var3 = (Integer)trackedEntities.get(var2.getClass());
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
        this.empty = false;
    }

    public void addEntry(int var1, int var2) {
        class_879 var3 = new class_879(var2, var1, null);
        this.lock.writeLock().lock();
        this.entries.put(var1, var3);
        this.lock.writeLock().unlock();
        this.empty = false;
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

    public float getFloat(int var1) {
        return (Float)this.method_2706(var1).method_2710();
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
        } catch (Throwable var6) {
            CrashReport var4 = CrashReport.create(var6, "Getting synched entity data");
            CrashReportSection var5 = var4.addElement("Synched entity data");
            var5.add("Data ID", var1);
            throw new CrashException(var4);
        }

        this.lock.readLock().unlock();
        return var2;
    }

    public EulerAngle method_10992(int var1) {
        return (EulerAngle)this.method_2706(var1).method_2710();
    }

    public void setProperty(int var1, Object var2) {
        class_879 var3 = this.method_2706(var1);
        if (ObjectUtils.notEqual(var2, var3.method_2710())) {
            var3.method_2708(var2);
            this.entity.method_8364(var1);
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

    public static void writeData(List var0, PacketByteBuf var1) {
        if (var0 != null) {
            for (class_879 var3 : var0) {
                method_8377(var1, var3);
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
                        var1 = Lists.newArrayList();
                    }

                    var1.add(var3);
                }
            }

            this.lock.readLock().unlock();
        }

        this.dirty = false;
        return var1;
    }

    public void write(PacketByteBuf var1) {
        this.lock.readLock().lock();

        for (class_879 var3 : this.entries.values()) {
            method_8377(var1, var3);
        }

        this.lock.readLock().unlock();
        var1.writeByte(127);
    }

    public List getEntries() {
        ArrayList var1 = null;
        this.lock.readLock().lock();

        for (class_879 var3 : this.entries.values()) {
            if (var1 == null) {
                var1 = Lists.newArrayList();
            }

            var1.add(var3);
        }

        this.lock.readLock().unlock();
        return var1;
    }

    private static void method_8377(PacketByteBuf var0, class_879 var1) {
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
                var0.writeString((String)var1.method_2710());
                break;
            case 5:
                ItemStack var3 = (ItemStack)var1.method_2710();
                var0.writeItemStack(var3);
                break;
            case 6:
                BlockPos var4 = (BlockPos)var1.method_2710();
                var0.writeInt(var4.getX());
                var0.writeInt(var4.getY());
                var0.writeInt(var4.getZ());
                break;
            case 7:
                EulerAngle var5 = (EulerAngle)var1.method_2710();
                var0.writeFloat(var5.getPitch());
                var0.writeFloat(var5.getYaw());
                var0.writeFloat(var5.getRoll());
        }
    }

    public static List deserializePacket(PacketByteBuf var0) {
        ArrayList var1 = null;

        for (byte var2 = var0.readByte(); var2 != 127; var2 = var0.readByte()) {
            if (var1 == null) {
                var1 = Lists.newArrayList();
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
                    var5 = new class_879(var3, var4, var0.readString(32767));
                    break;
                case 5:
                    var5 = new class_879(var3, var4, var0.readItemStack());
                    break;
                case 6:
                    int var6 = var0.readInt();
                    int var7 = var0.readInt();
                    int var8 = var0.readInt();
                    var5 = new class_879(var3, var4, new BlockPos(var6, var7, var8));
                    break;
                case 7:
                    float var9 = var0.readFloat();
                    float var10 = var0.readFloat();
                    float var11 = var0.readFloat();
                    var5 = new class_879(var3, var4, new EulerAngle(var9, var10, var11));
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
                this.entity.method_8364(var3.method_2707());
            }
        }

        this.lock.writeLock().unlock();
        this.dirty = true;
    }

    public boolean isEmpty() {
        return this.empty;
    }

    public void clearDirty() {
        this.dirty = false;
    }

    static {
        trackedEntities.put(Byte.class, 0);
        trackedEntities.put(Short.class, 1);
        trackedEntities.put(Integer.class, 2);
        trackedEntities.put(Float.class, 3);
        trackedEntities.put(String.class, 4);
        trackedEntities.put(ItemStack.class, 5);
        trackedEntities.put(BlockPos.class, 6);
        trackedEntities.put(EulerAngle.class, 7);
    }
}

