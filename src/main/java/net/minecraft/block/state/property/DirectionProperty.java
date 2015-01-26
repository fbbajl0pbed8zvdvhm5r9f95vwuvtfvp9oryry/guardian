package net.minecraft.block.state.property;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import com.google.common.collect.Collections2;
import com.google.common.collect.Lists;
import java.util.Collection;
import net.minecraft.util.math.Direction;

public class DirectionProperty extends EnumProperty<Direction> {
    protected DirectionProperty(String string, Collection<Direction> collection) {
        super(string, Direction.class, collection);
    }

    public static DirectionProperty of(String string) {
        return of(string, Predicates.alwaysTrue());
    }

    public static DirectionProperty of(String string, Predicate<Direction> predicate) {
        return of(string, Collections2.filter(Lists.newArrayList(Direction.values()), predicate));
    }

    public static DirectionProperty of(String string, Collection<Direction> collection) {
        return new DirectionProperty(string, collection);
    }
}

