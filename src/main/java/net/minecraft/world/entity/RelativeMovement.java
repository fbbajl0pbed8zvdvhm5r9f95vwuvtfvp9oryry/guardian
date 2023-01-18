package net.minecraft.world.entity;

import java.util.EnumSet;
import java.util.Iterator;
import java.util.Set;

public enum RelativeMovement {
    X(0),
    Y(1),
    Z(2),
    Y_ROT(3),
    X_ROT(4);

    public static final Set<RelativeMovement> ALL = Set.of(values());
    public static final Set<RelativeMovement> ROTATION = Set.of(X_ROT, Y_ROT);
    private final int bit;

    private RelativeMovement(int i) {
        this.bit = i;
    }

    private int getMask() {
        return 1 << this.bit;
    }

    private boolean isSet(int i) {
        return (i & this.getMask()) == this.getMask();
    }

    public static Set<RelativeMovement> unpack(int i) {
        Set<RelativeMovement> set = EnumSet.noneOf(RelativeMovement.class);
        RelativeMovement[] var2 = values();
        int var3 = var2.length;

        for(int var4 = 0; var4 < var3; ++var4) {
            RelativeMovement relativeMovement = var2[var4];
            if (relativeMovement.isSet(i)) {
                set.add(relativeMovement);
            }
        }

        return set;
    }

    public static int pack(Set<RelativeMovement> set) {
        int i = 0;

        RelativeMovement relativeMovement;
        for(Iterator var2 = set.iterator(); var2.hasNext(); i |= relativeMovement.getMask()) {
            relativeMovement = (RelativeMovement)var2.next();
        }

        return i;
    }
}

