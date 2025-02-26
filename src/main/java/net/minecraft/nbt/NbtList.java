package net.minecraft.nbt;

import com.google.common.annotations.VisibleForTesting;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.nbt.scanner.NbtScanner;
import net.minecraft.nbt.visitor.NbtElementVisitor;
import net.minecraft.nbt.visitor.StringNbtWriter;

/**
 * Represents a mutable NBT list. Its type is {@value NbtElement#LIST_TYPE}.
 * <p>
 * An NBT list holds values of the same {@linkplain NbtElement#getType NBT type}.
 * The {@linkplain AbstractNbtList#getHeldType NBT type} of an NBT list is determined
 * once its first element is inserted; empty NBT lists return {@link NbtElement#END_TYPE}
 * as their held {@linkplain AbstractNbtList#getHeldType NBT type}.
 * 
 * <p>To get values from this list, use methods with type names, such as
 * {@link #getInt(int)}. Where applicable, these methods return Java types (e.g. {@code int},
 * {@code long[]}) instead of {@link NbtElement} subclasses. If type mismatch occurs or
 * the index is out of bounds, it returns the default value for that type instead of
 * throwing or returning {@code null}.
 * 
 * <p>Unlike {@link NbtCompound}, there is no Java type-based adder, and numeric value
 * getters will not try to cast the values.
 */
public final class NbtList extends AbstractList<NbtElement> implements AbstractNbtList {
    private static final String field_57977 = "";
    private static final int SIZE = 36;
    public static final NbtType<NbtList> TYPE = new NbtType.OfVariableSize<NbtList>() {
        public NbtList read(DataInput dataInput, NbtSizeTracker nbtSizeTracker) throws IOException {
            nbtSizeTracker.pushStack();

            try {
                return readList(dataInput, nbtSizeTracker);
            } finally {
                nbtSizeTracker.popStack();
            }
        }

        private static NbtList readList(DataInput input, NbtSizeTracker tracker) throws IOException {
            tracker.add(36L);
            byte b = input.readByte();
            int i = input.readInt();
            if (b == 0 && i > 0) {
                throw new InvalidNbtException("Missing type on ListTag");
            }

            tracker.add(4L, i);
            NbtType<?> nbtType = NbtTypes.byId(b);
            NbtList nbtList = new NbtList(new ArrayList<>(i));

            for (int j = 0; j < i; j++) {
                nbtList.method_68580(nbtType.read(input, tracker));
            }

            return nbtList;
        }

        @Override
        public NbtScanner.Result doAccept(DataInput input, NbtScanner visitor, NbtSizeTracker tracker) throws IOException {
            tracker.pushStack();

            try {
                return scanList(input, visitor, tracker);
            } finally {
                tracker.popStack();
            }
        }

        private static NbtScanner.Result scanList(DataInput input, NbtScanner visitor, NbtSizeTracker tracker) throws IOException {
            tracker.add(36L);
            NbtType<?> nbtType = NbtTypes.byId(input.readByte());
            int i = input.readInt();
            switch (visitor.visitListMeta(nbtType, i)) {
                case HALT:
                    return NbtScanner.Result.HALT;
                case BREAK:
                    nbtType.skip(input, i, tracker);
                    return visitor.endNested();
                default:
                    tracker.add(4L, i);
                    int j = 0;

                    while (true) {
                        label41: {
                            if (j < i) {
                                switch (visitor.startListItem(nbtType, j)) {
                                    case HALT:
                                        return NbtScanner.Result.HALT;
                                    case BREAK:
                                        nbtType.skip(input, tracker);
                                        break;
                                    case SKIP:
                                        nbtType.skip(input, tracker);
                                        break label41;
                                    default:
                                        switch (nbtType.doAccept(input, visitor, tracker)) {
                                            case HALT:
                                                return NbtScanner.Result.HALT;
                                            case BREAK:
                                                break;
                                            default:
                                                break label41;
                                        }
                                }
                            }

                            int k = i - 1 - j;
                            if (k > 0) {
                                nbtType.skip(input, k, tracker);
                            }

                            return visitor.endNested();
                        }

                        j++;
                    }
            }
        }

        @Override
        public void skip(DataInput input, NbtSizeTracker tracker) throws IOException {
            tracker.pushStack();

            try {
                NbtType<?> nbtType = NbtTypes.byId(input.readByte());
                int i = input.readInt();
                nbtType.skip(input, i, tracker);
            } finally {
                tracker.popStack();
            }
        }

        @Override
        public String getCrashReportName() {
            return "LIST";
        }

        @Override
        public String getCommandFeedbackName() {
            return "TAG_List";
        }
    };
    private final List<NbtElement> value;

    public NbtList() {
        this(new ArrayList<>());
    }

    NbtList(List<NbtElement> list) {
        this.value = list;
    }

    private static NbtElement method_68579(NbtCompound nbtCompound) {
        if (nbtCompound.getSize() == 1) {
            NbtElement nbtElement = nbtCompound.get("");
            if (nbtElement != null) {
                return nbtElement;
            }
        }

        return nbtCompound;
    }

    private static boolean method_68583(NbtCompound nbtCompound) {
        return nbtCompound.getSize() == 1 && nbtCompound.contains("");
    }

    private static NbtElement method_68573(byte b, NbtElement nbtElement) {
        if (b != 10) {
            return nbtElement;
        } else {
            return nbtElement instanceof NbtCompound nbtCompound && !method_68583(nbtCompound) ? nbtCompound : method_68584(nbtElement);
        }
    }

    private static NbtCompound method_68584(NbtElement nbtElement) {
        return new NbtCompound(Map.of("", nbtElement));
    }

    @Override
    public void write(DataOutput output) throws IOException {
        byte b = this.method_68587();
        output.writeByte(b);
        output.writeInt(this.value.size());

        for (NbtElement nbtElement : this.value) {
            method_68573(b, nbtElement).write(output);
        }
    }

    @VisibleForTesting
    byte method_68587() {
        byte b = NbtElement.END_TYPE;

        for (NbtElement nbtElement : this.value) {
            byte c = nbtElement.getType();
            if (b == 0) {
                b = c;
            } else if (b != c) {
                return 10;
            }
        }

        return b;
    }

    public void method_68580(NbtElement nbtElement) {
        if (nbtElement instanceof NbtCompound nbtCompound) {
            this.add(method_68579(nbtCompound));
        } else {
            this.add(nbtElement);
        }
    }

    @Override
    public int getSizeInBytes() {
        int i = 36;
        i += 4 * this.value.size();

        for (NbtElement nbtElement : this.value) {
            i += nbtElement.getSizeInBytes();
        }

        return i;
    }

    @Override
    public byte getType() {
        return NbtElement.LIST_TYPE;
    }

    @Override
    public NbtType<NbtList> getNbtType() {
        return TYPE;
    }

    @Override
    public String toString() {
        StringNbtWriter stringNbtWriter = new StringNbtWriter();
        stringNbtWriter.visitList(this);
        return stringNbtWriter.method_68659();
    }

    public NbtElement remove(int i) {
        return this.value.remove(i);
    }

    @Override
    public boolean isEmpty() {
        return this.value.isEmpty();
    }

    /**
     * {@return the compound at {@code index}, or an empty compound if the index is out
     * of bounds or if this is not a list of compounds}
     */
    public Optional<NbtCompound> getCompound(int index) {
        return this.method_68590(index) instanceof NbtCompound nbtCompound ? Optional.of(nbtCompound) : Optional.empty();
    }

    public NbtCompound method_68582(int i) {
        return this.getCompound(i).orElseGet(NbtCompound::new);
    }

    /**
     * {@return the list at {@code index}, or an empty list if the index is out
     * of bounds or if this is not a list of lists}
     */
    public Optional<NbtList> getList(int index) {
        return this.method_68590(index) instanceof NbtList nbtList ? Optional.of(nbtList) : Optional.empty();
    }

    public NbtList method_68588(int i) {
        return this.getList(i).orElseGet(NbtList::new);
    }

    /**
     * {@return the short at {@code index}, or {@code 0} if the index is out of bounds
     * or if this is not a list of shorts}
     */
    public Optional<Short> getShort(int index) {
        return this.method_68591(index).flatMap(NbtElement::method_68601);
    }

    public short method_68578(int i, short s) {
        return this.method_68590(i) instanceof AbstractNbtNumber abstractNbtNumber ? abstractNbtNumber.shortValue() : s;
    }

    /**
     * {@return the integer at {@code index}, or {@code 0} if the index is out of bounds
     * or if this is not a list of integers}
     */
    public Optional<Integer> getInt(int index) {
        return this.method_68591(index).flatMap(NbtElement::method_68602);
    }

    public int method_68576(int i, int j) {
        return this.method_68590(i) instanceof AbstractNbtNumber abstractNbtNumber ? abstractNbtNumber.intValue() : j;
    }

    /**
     * {@return the int array at {@code index}, or an empty int array if the index is
     * out of bounds or if this is not a list of int arrays}
     * 
     * @apiNote Modifying the returned array also modifies the NBT int array.
     */
    public Optional<int[]> getIntArray(int index) {
        return this.method_68590(index) instanceof NbtIntArray nbtIntArray ? Optional.of(nbtIntArray.getIntArray()) : Optional.empty();
    }

    /**
     * {@return the long array at {@code index}, or an empty int array if the index is
     * out of bounds or if this is not a list of long arrays}
     * 
     * @apiNote Modifying the returned array also modifies the NBT long array.
     */
    public Optional<long[]> getLongArray(int index) {
        return this.method_68590(index) instanceof NbtLongArray nbtLongArray ? Optional.of(nbtLongArray.getLongArray()) : Optional.empty();
    }

    /**
     * {@return the double at {@code index}, or {@code 0.0} if the index is out of bounds
     * or if this is not a list of doubles}
     */
    public Optional<Double> getDouble(int index) {
        return this.method_68591(index).flatMap(NbtElement::method_68605);
    }

    public double method_68574(int i, double d) {
        return this.method_68590(i) instanceof AbstractNbtNumber abstractNbtNumber ? abstractNbtNumber.doubleValue() : d;
    }

    /**
     * {@return the float at {@code index}, or {@code 0.0f} if the index is out of bounds
     * or if this is not a list of floats}
     */
    public Optional<Float> getFloat(int index) {
        return this.method_68591(index).flatMap(NbtElement::method_68604);
    }

    public float method_68575(int i, float f) {
        return this.method_68590(i) instanceof AbstractNbtNumber abstractNbtNumber ? abstractNbtNumber.floatValue() : f;
    }

    /**
     * {@return the stringified value at {@code index}, or an empty string if the index
     * is out of bounds}
     * 
     * <p>Unlike other getters, this works with any type, not just {@link NbtString}.
     */
    public Optional<String> getString(int index) {
        return this.method_68591(index).flatMap(NbtElement::method_68658);
    }

    public String method_68577(int i, String string) {
        return this.method_68590(i) instanceof NbtString(String var8) ? var8 : string;
    }

    @Nullable
    private NbtElement method_68590(int i) {
        return i >= 0 && i < this.value.size() ? this.value.get(i) : null;
    }

    private Optional<NbtElement> method_68591(int i) {
        return Optional.ofNullable(this.method_68590(i));
    }

    @Override
    public int size() {
        return this.value.size();
    }

    public NbtElement get(int i) {
        return this.value.get(i);
    }

    public NbtElement set(int i, NbtElement nbtElement) {
        return this.value.set(i, nbtElement);
    }

    public void add(int i, NbtElement nbtElement) {
        this.value.add(i, nbtElement);
    }

    @Override
    public boolean setElement(int index, NbtElement element) {
        this.value.set(index, element);
        return true;
    }

    @Override
    public boolean addElement(int index, NbtElement element) {
        this.value.add(index, element);
        return true;
    }

    public NbtList copy() {
        List<NbtElement> list = new ArrayList<>(this.value.size());

        for (NbtElement nbtElement : this.value) {
            list.add(nbtElement.copy());
        }

        return new NbtList(list);
    }

    @Override
    public Optional<NbtList> method_68592() {
        return Optional.of(this);
    }

    @Override
    public boolean equals(Object o) {
        return this == o ? true : o instanceof NbtList && Objects.equals(this.value, ((NbtList)o).value);
    }

    @Override
    public int hashCode() {
        return this.value.hashCode();
    }

    @Override
    public Stream<NbtElement> stream() {
        return super.stream();
    }

    public Stream<NbtCompound> method_68589() {
        return this.stream().mapMulti((nbtElement, consumer) -> {
            if (nbtElement instanceof NbtCompound nbtCompound) {
                consumer.accept(nbtCompound);
            }
        });
    }

    @Override
    public void accept(NbtElementVisitor visitor) {
        visitor.visitList(this);
    }

    @Override
    public void clear() {
        this.value.clear();
    }

    @Override
    public NbtScanner.Result doAccept(NbtScanner visitor) {
        byte b = this.method_68587();
        switch (visitor.visitListMeta(NbtTypes.byId(b), this.value.size())) {
            case HALT:
                return NbtScanner.Result.HALT;
            case BREAK:
                return visitor.endNested();
            default:
                int i = 0;

                while (i < this.value.size()) {
                    NbtElement nbtElement = method_68573(b, this.value.get(i));
                    switch (visitor.startListItem(nbtElement.getNbtType(), i)) {
                        case HALT:
                            return NbtScanner.Result.HALT;
                        case BREAK:
                            return visitor.endNested();
                        default:
                            switch (nbtElement.doAccept(visitor)) {
                                case HALT:
                                    return NbtScanner.Result.HALT;
                                case BREAK:
                                    return visitor.endNested();
                            }
                        case SKIP:
                            i++;
                    }
                }

                return visitor.endNested();
        }
    }
}

