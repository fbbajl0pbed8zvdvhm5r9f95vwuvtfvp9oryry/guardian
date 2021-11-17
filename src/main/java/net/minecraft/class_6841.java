package net.minecraft;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.ImmutableSet.Builder;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtType;

public class class_6841 extends class_6844 {
    private int field_36258;
    private final Set<NbtType<?>> field_36259;
    private final Deque<class_6841.class_6842> field_36260 = new ArrayDeque<>();

    public class_6841(class_6841.class_6843... records) {
        this.field_36258 = records.length;
        Builder<NbtType<?>> builder = ImmutableSet.builder();
        class_6841.class_6842 record = new class_6841.class_6842(1);

        for (class_6841.class_6843 record2 : records) {
            record.method_39881(record2);
            builder.add(record2.type);
        }

        this.field_36260.push(record);
        builder.add(NbtCompound.TYPE);
        this.field_36259 = builder.build();
    }

    @Override
    public class_6836.class_6838 method_39871(NbtType<?> nbtType) {
        return nbtType != NbtCompound.TYPE ? class_6836.class_6838.HALT : super.method_39871(nbtType);
    }

    @Override
    public class_6836.class_6837 method_39863(NbtType<?> nbtType) {
        class_6841.class_6842 record = this.field_36260.element();
        if (this.method_39888() > record.depth()) {
            return super.method_39863(nbtType);
        } else if (this.field_36258 <= 0) {
            return class_6836.class_6837.HALT;
        } else {
            return !this.field_36259.contains(nbtType) ? class_6836.class_6837.SKIP : super.method_39863(nbtType);
        }
    }

    @Override
    public class_6836.class_6837 method_39865(NbtType<?> nbtType, String string) {
        class_6841.class_6842 record = this.field_36260.element();
        if (this.method_39888() > record.depth()) {
            return super.method_39865(nbtType, string);
        }

        if (record.fieldsToGet.remove(string, nbtType)) {
            this.field_36258--;
            return super.method_39865(nbtType, string);
        }

        if (nbtType == NbtCompound.TYPE) {
            class_6841.class_6842 record2 = record.fieldsToRecurse.get(string);
            if (record2 != null) {
                this.field_36260.push(record2);
                return super.method_39865(nbtType, string);
            }
        }

        return class_6836.class_6837.SKIP;
    }

    @Override
    public class_6836.class_6838 method_39870() {
        if (this.method_39888() == this.field_36260.element().depth()) {
            this.field_36260.pop();
        }

        return super.method_39870();
    }

    public int method_39879() {
        return this.field_36258;
    }

    record class_6842(int depth, Map<String, NbtType<?>> fieldsToGet, Map<String, class_6841.class_6842> fieldsToRecurse) {
        public class_6842(int i) {
            this(i, new HashMap<>(), new HashMap<>());
        }

        public void method_39881(class_6841.class_6843 record) {
            if (this.depth <= record.path.size()) {
                this.fieldsToRecurse.computeIfAbsent(record.path.get(this.depth - 1), string -> new class_6841.class_6842(this.depth + 1)).method_39881(record);
            } else {
                this.fieldsToGet.put(record.name, record.type);
            }
        }
    }

    public record class_6843(List<String> path, NbtType<?> type, String name) {
        public class_6843(NbtType<?> nbtType, String string) {
            this(List.of(), nbtType, string);
        }

        public class_6843(String string, NbtType<?> nbtType, String string2) {
            this(List.of(string), nbtType, string2);
        }

        public class_6843(String string, String string2, NbtType<?> nbtType, String string3) {
            this(List.of(string, string2), nbtType, string3);
        }
    }
}

