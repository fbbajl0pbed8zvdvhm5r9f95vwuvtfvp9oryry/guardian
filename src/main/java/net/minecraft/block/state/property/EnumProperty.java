package net.minecraft.block.state.property;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import com.google.common.collect.Collections2;
import com.google.common.collect.Lists;
import java.util.Collection;
import java.util.Collections;

public class EnumProperty extends AbstractProperty {
    private final Collection values;

    protected EnumProperty(String var1, Class var2, Collection var3) {
        super(var1, var2);
        this.values = Collections.unmodifiableCollection(var3);
    }

    @Override
    public Collection values() {
        return this.values;
    }

    public static EnumProperty of(String var0, Class var1) {
        return of(var0, var1, Predicates.alwaysTrue());
    }

    public static EnumProperty of(String var0, Class var1, Predicate var2) {
        return of(var0, var1, Collections2.filter(Lists.newArrayList(var1.getEnumConstants()), var2));
    }

    public static EnumProperty of(String var0, Class var1, Enum... var2) {
        return of(var0, var1, Lists.newArrayList(var2));
    }

    public static EnumProperty of(String var0, Class var1, Collection var2) {
        return new EnumProperty(var0, var1, var2);
    }
}

