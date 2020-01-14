package net.minecraft;

import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongMaps;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;

class class_3533$class_4746 implements class_4748 {
    private long field_21820;
    private long field_21821;
    private Object2LongOpenHashMap<String> field_21822 = new Object2LongOpenHashMap<>();

    private class_3533$class_4746() {
    }

    @Override
    public long method_24272() {
        return this.field_21820;
    }

    @Override
    public long method_24273() {
        return this.field_21821;
    }

    @Override
    public Object2LongMap<String> method_24274() {
        return Object2LongMaps.unmodifiable(this.field_21822);
    }
}

