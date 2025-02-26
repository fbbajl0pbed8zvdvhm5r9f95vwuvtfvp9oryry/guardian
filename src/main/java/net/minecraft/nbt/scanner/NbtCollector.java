package net.minecraft.nbt.scanner;

import java.util.ArrayDeque;
import java.util.Deque;
import javax.annotation.Nullable;
import net.minecraft.class_6844$class_10910;
import net.minecraft.class_6844$class_10911;
import net.minecraft.class_6844$class_10912;
import net.minecraft.class_6844$class_10913;
import net.minecraft.nbt.NbtByte;
import net.minecraft.nbt.NbtByteArray;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtDouble;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtEnd;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtInt;
import net.minecraft.nbt.NbtIntArray;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtLong;
import net.minecraft.nbt.NbtLongArray;
import net.minecraft.nbt.NbtShort;
import net.minecraft.nbt.NbtString;
import net.minecraft.nbt.NbtType;

/**
 * An NBT collector scans an NBT structure and builds an object
 * representation out of it.
 */
public class NbtCollector implements NbtScanner {
    private final Deque<class_6844$class_10911> field_58030 = new ArrayDeque<>();

    public NbtCollector() {
        this.field_58030.addLast(new class_6844$class_10913());
    }

    @Nullable
    public NbtElement getRoot() {
        return this.field_58030.getFirst().method_68664();
    }

    protected int getDepth() {
        return this.field_58030.size() - 1;
    }

    private void append(NbtElement nbt) {
        this.field_58030.getLast().method_68666(nbt);
    }

    @Override
    public NbtScanner.Result visitEnd() {
        this.append(NbtEnd.INSTANCE);
        return NbtScanner.Result.CONTINUE;
    }

    @Override
    public NbtScanner.Result visitString(String value) {
        this.append(NbtString.of(value));
        return NbtScanner.Result.CONTINUE;
    }

    @Override
    public NbtScanner.Result visitByte(byte value) {
        this.append(NbtByte.of(value));
        return NbtScanner.Result.CONTINUE;
    }

    @Override
    public NbtScanner.Result visitShort(short value) {
        this.append(NbtShort.of(value));
        return NbtScanner.Result.CONTINUE;
    }

    @Override
    public NbtScanner.Result visitInt(int value) {
        this.append(NbtInt.of(value));
        return NbtScanner.Result.CONTINUE;
    }

    @Override
    public NbtScanner.Result visitLong(long value) {
        this.append(NbtLong.of(value));
        return NbtScanner.Result.CONTINUE;
    }

    @Override
    public NbtScanner.Result visitFloat(float value) {
        this.append(NbtFloat.of(value));
        return NbtScanner.Result.CONTINUE;
    }

    @Override
    public NbtScanner.Result visitDouble(double value) {
        this.append(NbtDouble.of(value));
        return NbtScanner.Result.CONTINUE;
    }

    @Override
    public NbtScanner.Result visitByteArray(byte[] value) {
        this.append(new NbtByteArray(value));
        return NbtScanner.Result.CONTINUE;
    }

    @Override
    public NbtScanner.Result visitIntArray(int[] value) {
        this.append(new NbtIntArray(value));
        return NbtScanner.Result.CONTINUE;
    }

    @Override
    public NbtScanner.Result visitLongArray(long[] value) {
        this.append(new NbtLongArray(value));
        return NbtScanner.Result.CONTINUE;
    }

    @Override
    public NbtScanner.Result visitListMeta(NbtType<?> entryType, int length) {
        return NbtScanner.Result.CONTINUE;
    }

    @Override
    public NbtScanner.NestedResult startListItem(NbtType<?> type, int index) {
        this.pushStack(type);
        return NbtScanner.NestedResult.ENTER;
    }

    @Override
    public NbtScanner.NestedResult visitSubNbtType(NbtType<?> type) {
        return NbtScanner.NestedResult.ENTER;
    }

    @Override
    public NbtScanner.NestedResult startSubNbt(NbtType<?> type, String key) {
        this.field_58030.getLast().method_68665(key);
        this.pushStack(type);
        return NbtScanner.NestedResult.ENTER;
    }

    private void pushStack(NbtType<?> type) {
        if (type == NbtList.TYPE) {
            this.field_58030.addLast(new class_6844$class_10912());
        } else if (type == NbtCompound.TYPE) {
            this.field_58030.addLast(new class_6844$class_10910());
        }
    }

    @Override
    public NbtScanner.Result endNested() {
        class_6844$class_10911 lvt1 = this.field_58030.removeLast();
        NbtElement nbtElement = lvt1.method_68664();
        if (nbtElement != null) {
            this.field_58030.getLast().method_68666(nbtElement);
        }

        return NbtScanner.Result.CONTINUE;
    }

    @Override
    public NbtScanner.Result start(NbtType<?> rootType) {
        this.pushStack(rootType);
        return NbtScanner.Result.CONTINUE;
    }
}

