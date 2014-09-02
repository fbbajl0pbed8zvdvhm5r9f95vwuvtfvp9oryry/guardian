package net.minecraft.state.property;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import com.google.common.collect.Collections2;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.Map;
import net.minecraft.util.StringIdentifiable;

public class EnumProperty extends AbstractProperty {
    private final ImmutableSet values;
    private final Map byName = Maps.newHashMap();

    protected EnumProperty(String var1, Class var2, Collection var3) {
        super(var1, var2);
        this.values = ImmutableSet.copyOf(var3);

        for (Enum var5 : var3) {
            String var6 = ((StringIdentifiable)var5).asString();
            if (this.byName.containsKey(var6)) {
                throw new IllegalArgumentException("Multiple values have the same name '" + var6 + "'");
            }

            this.byName.put(var6, var5);
        }
    }

    @Override
    public Collection getValues() {
        return this.values;
    }

    public String name(Enum var1) {
        return ((StringIdentifiable)var1).asString();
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

