package net.minecraft.block.state.property;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import com.google.common.collect.Collections2;
import com.google.common.collect.Lists;
import java.util.Collection;
import net.minecraft.util.math.Direction;

public class DirectionProperty extends EnumProperty {
    protected DirectionProperty(String var1, Collection var2) {
        super(var1, Direction.class, var2);
    }

    public static DirectionProperty of(String var0) {
        return of(var0, Predicates.alwaysTrue());
    }

    public static DirectionProperty of(String var0, Predicate var1) {
        return of(var0, Collections2.filter(Lists.newArrayList(Direction.values()), var1));
    }

    public static DirectionProperty of(String var0, Collection var1) {
        return new DirectionProperty(var0, var1);
    }
}

