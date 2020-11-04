package net.minecraft;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.ModelPart;

@Environment(EnvType.CLIENT)
public class class_5610 {
    private final List<class_5604> field_27728;
    private final class_5603 field_27729;
    private final Map<String, class_5610> field_27730 = Maps.newHashMap();

    class_5610(List<class_5604> list, class_5603 lvt2) {
        this.field_27728 = list;
        this.field_27729 = lvt2;
    }

    public class_5610 method_32117(String string, class_5606 lvt2, class_5603 lvt3) {
        class_5610 lvt4 = new class_5610(lvt2.method_32107(), lvt3);
        class_5610 lvt5 = this.field_27730.put(string, lvt4);
        if (lvt5 != null) {
            lvt4.field_27730.putAll(lvt5.field_27730);
        }

        return lvt4;
    }

    public ModelPart method_32112(int i, int j) {
        Object2ObjectArrayMap<String, ModelPart> object2ObjectArrayMap = this.field_27730
            .entrySet()
            .stream()
            .collect(
                Collectors.toMap(
                    Entry::getKey,
                    entry -> ((class_5610)entry.getValue()).method_32112(i, j),
                    (modelPartx, modelPart2) -> modelPartx,
                    Object2ObjectArrayMap::new
                )
            );
        List<ModelPart.Cuboid> list = this.field_27728.stream().map(lvt2 -> lvt2.method_32093(i, j)).collect(ImmutableList.toImmutableList());
        ModelPart modelPart = new ModelPart(list, object2ObjectArrayMap);
        modelPart.method_32085(this.field_27729);
        return modelPart;
    }

    public class_5610 method_32116(String string) {
        return this.field_27730.get(string);
    }
}

