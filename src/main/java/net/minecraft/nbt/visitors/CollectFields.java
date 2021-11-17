package net.minecraft.nbt.visitors;

import com.google.common.collect.ImmutableSet;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StreamTagVisitor;
import net.minecraft.nbt.TagType;

public class CollectFields extends CollectToTag {
    private int fieldsToGetCount;
    private final Set<TagType<?>> wantedTypes;
    private final Deque<StackFrame> stack = new ArrayDeque();

    public CollectFields(WantedField... wantedFields) {
        this.fieldsToGetCount = wantedFields.length;
        ImmutableSet.Builder<TagType<?>> builder = ImmutableSet.builder();
        StackFrame stackFrame = new StackFrame(1);
        WantedField[] var4 = wantedFields;
        int var5 = wantedFields.length;

        for(int var6 = 0; var6 < var5; ++var6) {
            WantedField wantedField = var4[var6];
            stackFrame.addEntry(wantedField);
            builder.add((Object)wantedField.type);
        }

        this.stack.push(stackFrame);
        builder.add((Object)CompoundTag.TYPE);
        this.wantedTypes = builder.build();
    }

    public StreamTagVisitor.ValueResult visitRootEntry(TagType<?> tagType) {
        return tagType != CompoundTag.TYPE ? StreamTagVisitor.ValueResult.HALT : super.visitRootEntry(tagType);
    }

    public StreamTagVisitor.EntryResult visitEntry(TagType<?> tagType) {
        StackFrame stackFrame = (StackFrame)this.stack.element();
        if (this.depth() > stackFrame.depth()) {
            return super.visitEntry(tagType);
        } else if (this.fieldsToGetCount <= 0) {
            return StreamTagVisitor.EntryResult.HALT;
        } else {
            return !this.wantedTypes.contains(tagType) ? StreamTagVisitor.EntryResult.SKIP : super.visitEntry(tagType);
        }
    }

    public StreamTagVisitor.EntryResult visitEntry(TagType<?> tagType, String string) {
        StackFrame stackFrame = (StackFrame)this.stack.element();
        if (this.depth() > stackFrame.depth()) {
            return super.visitEntry(tagType, string);
        } else if (stackFrame.fieldsToGet.remove(string, tagType)) {
            --this.fieldsToGetCount;
            return super.visitEntry(tagType, string);
        } else {
            if (tagType == CompoundTag.TYPE) {
                StackFrame stackFrame2 = (StackFrame)stackFrame.fieldsToRecurse.get(string);
                if (stackFrame2 != null) {
                    this.stack.push(stackFrame2);
                    return super.visitEntry(tagType, string);
                }
            }

            return StreamTagVisitor.EntryResult.SKIP;
        }
    }

    public StreamTagVisitor.ValueResult visitContainerEnd() {
        if (this.depth() == ((StackFrame)this.stack.element()).depth()) {
            this.stack.pop();
        }

        return super.visitContainerEnd();
    }

    public int getMissingFieldCount() {
        return this.fieldsToGetCount;
    }

    static record StackFrame(int depth, Map<String, TagType<?>> fieldsToGet, Map<String, StackFrame> fieldsToRecurse) {
        public StackFrame(int i) {
            this(i, new HashMap(), new HashMap());
        }

        private StackFrame(int i, Map<String, TagType<?>> map, Map<String, StackFrame> map2) {
            this.depth = i;
            this.fieldsToGet = map;
            this.fieldsToRecurse = map2;
        }

        public void addEntry(WantedField wantedField) {
            if (this.depth <= wantedField.path.size()) {
                ((StackFrame)this.fieldsToRecurse.computeIfAbsent((String)wantedField.path.get(this.depth - 1), (string) -> {
                    return new StackFrame(this.depth + 1);
                })).addEntry(wantedField);
            } else {
                this.fieldsToGet.put(wantedField.name, wantedField.type);
            }

        }

        public int depth() {
            return this.depth;
        }

        public Map<String, TagType<?>> fieldsToGet() {
            return this.fieldsToGet;
        }

        public Map<String, StackFrame> fieldsToRecurse() {
            return this.fieldsToRecurse;
        }
    }

    public static record WantedField(List<String> path, TagType<?> type, String name) {
        public WantedField(TagType<?> tagType, String string) {
            this(List.of(), tagType, string);
        }

        public WantedField(String string, TagType<?> tagType, String string2) {
            this(List.of(string), tagType, string2);
        }

        public WantedField(String string, String string2, TagType<?> tagType, String string3) {
            this(List.of(string, string2), tagType, string3);
        }

        public WantedField(List<String> list, TagType<?> tagType, String string) {
            this.path = list;
            this.type = tagType;
            this.name = string;
        }

        public List<String> path() {
            return this.path;
        }

        public TagType<?> type() {
            return this.type;
        }

        public String name() {
            return this.name;
        }
    }
}

