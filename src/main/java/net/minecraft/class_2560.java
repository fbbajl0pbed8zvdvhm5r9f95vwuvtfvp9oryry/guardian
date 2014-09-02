package net.minecraft;

import com.google.common.base.Predicate;
import com.google.common.collect.Iterators;
import java.util.Iterator;
import java.util.Random;
import net.minecraft.util.math.Direction;

public enum class_2560 implements Predicate, Iterable {
    HORIZONTAL,
    VERTICAL;

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public Direction[] method_10549() {
        switch (this) {
            case HORIZONTAL:
                return new Direction[]{Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
            case VERTICAL:
                return new Direction[]{Direction.UP, Direction.DOWN};
            default:
                throw new Error("Someone's been tampering with the universe!");
        }
    }

    public Direction method_10551(Random var1) {
        Direction[] var2 = this.method_10549();
        return var2[var1.nextInt(var2.length)];
    }

    public boolean apply(Direction var1) {
        return var1 != null && var1.method_10538().method_10547() == this;
    }

    @Override
    public Iterator iterator() {
        return Iterators.forArray(this.method_10549());
    }
}

