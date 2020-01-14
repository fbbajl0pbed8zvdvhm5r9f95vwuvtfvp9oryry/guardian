package net.minecraft;

import com.google.common.collect.Maps;
import java.util.Iterator;
import java.util.Map;

class class_3692$class_4747 {
    private long field_21827;
    private long field_21828;
    private final Map<String, class_3692$class_4747> field_21829 = Maps.newHashMap();

    private class_3692$class_4747() {
    }

    public void method_24267(Iterator<String> iterator, long l) {
        this.field_21828 += l;
        if (!iterator.hasNext()) {
            this.field_21827 += l;
        } else {
            this.field_21829.computeIfAbsent(iterator.next(), string -> new class_3692$class_4747()).method_24267(iterator, l);
        }
    }
}

