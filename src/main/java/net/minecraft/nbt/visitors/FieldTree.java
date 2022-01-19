package net.minecraft.nbt.visitors;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.nbt.TagType;

public record FieldTree(int depth, Map<String, TagType<?>> selectedFields, Map<String, FieldTree> fieldsToRecurse) {
    private FieldTree(int i) {
        this(i, new HashMap(), new HashMap());
    }

    public FieldTree(int i, Map<String, TagType<?>> map, Map<String, FieldTree> map2) {
        this.depth = i;
        this.selectedFields = map;
        this.fieldsToRecurse = map2;
    }

    public static FieldTree createRoot() {
        return new FieldTree(1);
    }

    public void addEntry(FieldSelector fieldSelector) {
        if (this.depth <= fieldSelector.path().size()) {
            ((FieldTree)this.fieldsToRecurse.computeIfAbsent((String)fieldSelector.path().get(this.depth - 1), (string) -> {
                return new FieldTree(this.depth + 1);
            })).addEntry(fieldSelector);
        } else {
            this.selectedFields.put(fieldSelector.name(), fieldSelector.type());
        }

    }

    public boolean isSelected(TagType<?> tagType, String string) {
        return tagType.equals(this.selectedFields().get(string));
    }

    public int depth() {
        return this.depth;
    }

    public Map<String, TagType<?>> selectedFields() {
        return this.selectedFields;
    }

    public Map<String, FieldTree> fieldsToRecurse() {
        return this.fieldsToRecurse;
    }
}

