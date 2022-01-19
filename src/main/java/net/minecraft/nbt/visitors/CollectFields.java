package net.minecraft.nbt.visitors;

import com.google.common.collect.ImmutableSet;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StreamTagVisitor;
import net.minecraft.nbt.TagType;

public class CollectFields extends CollectToTag {
    private int fieldsToGetCount;
    private final Set<TagType<?>> wantedTypes;
    private final Deque<FieldTree> stack = new ArrayDeque();

    public CollectFields(FieldSelector... fieldSelectors) {
        this.fieldsToGetCount = fieldSelectors.length;
        ImmutableSet.Builder<TagType<?>> builder = ImmutableSet.builder();
        FieldTree fieldTree = FieldTree.createRoot();
        FieldSelector[] var4 = fieldSelectors;
        int var5 = fieldSelectors.length;

        for(int var6 = 0; var6 < var5; ++var6) {
            FieldSelector fieldSelector = var4[var6];
            fieldTree.addEntry(fieldSelector);
            builder.add((Object)fieldSelector.type());
        }

        this.stack.push(fieldTree);
        builder.add((Object)CompoundTag.TYPE);
        this.wantedTypes = builder.build();
    }

    public StreamTagVisitor.ValueResult visitRootEntry(TagType<?> tagType) {
        return tagType != CompoundTag.TYPE ? StreamTagVisitor.ValueResult.HALT : super.visitRootEntry(tagType);
    }

    public StreamTagVisitor.EntryResult visitEntry(TagType<?> tagType) {
        FieldTree fieldTree = (FieldTree)this.stack.element();
        if (this.depth() > fieldTree.depth()) {
            return super.visitEntry(tagType);
        } else if (this.fieldsToGetCount <= 0) {
            return StreamTagVisitor.EntryResult.HALT;
        } else {
            return !this.wantedTypes.contains(tagType) ? StreamTagVisitor.EntryResult.SKIP : super.visitEntry(tagType);
        }
    }

    public StreamTagVisitor.EntryResult visitEntry(TagType<?> tagType, String string) {
        FieldTree fieldTree = (FieldTree)this.stack.element();
        if (this.depth() > fieldTree.depth()) {
            return super.visitEntry(tagType, string);
        } else if (fieldTree.selectedFields().remove(string, tagType)) {
            --this.fieldsToGetCount;
            return super.visitEntry(tagType, string);
        } else {
            if (tagType == CompoundTag.TYPE) {
                FieldTree fieldTree2 = (FieldTree)fieldTree.fieldsToRecurse().get(string);
                if (fieldTree2 != null) {
                    this.stack.push(fieldTree2);
                    return super.visitEntry(tagType, string);
                }
            }

            return StreamTagVisitor.EntryResult.SKIP;
        }
    }

    public StreamTagVisitor.ValueResult visitContainerEnd() {
        if (this.depth() == ((FieldTree)this.stack.element()).depth()) {
            this.stack.pop();
        }

        return super.visitContainerEnd();
    }

    public int getMissingFieldCount() {
        return this.fieldsToGetCount;
    }
}

