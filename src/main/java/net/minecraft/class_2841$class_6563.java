package net.minecraft;

import net.minecraft.util.collection.IndexedIterable;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.chunk.ArrayPalette;
import net.minecraft.world.chunk.BiMapPalette;
import net.minecraft.world.chunk.IdListPalette;

public abstract class class_2841$class_6563 {
    public static final class_2837$class_6559 field_34566 = class_6564::method_38316;
    public static final class_2837$class_6559 field_34567 = ArrayPalette::method_38295;
    public static final class_2837$class_6559 field_34568 = BiMapPalette::method_38287;
    static final class_2837$class_6559 field_34571 = IdListPalette::method_38286;
    public static final class_2841$class_6563 field_34569 = new class_2841$class_6563(4) {
        @Override
        public <A> class_2841$class_6560<A> method_38314(IndexedIterable<A> indexedIterable, int i) {
            return switch (i) {
                case 0 -> new class_2841$class_6560(field_34566, i);
                case 1, 2, 3, 4 -> new class_2841$class_6560(field_34567, 4);
                case 5, 6, 7, 8 -> new class_2841$class_6560(field_34568, i);
                default -> new class_2841$class_6560(class_2841$class_6563.field_34571, MathHelper.log2DeBruijn(indexedIterable.size()));
            };
        }
    };
    public static final class_2841$class_6563 field_34570 = new class_2841$class_6563(2) {
        @Override
        public <A> class_2841$class_6560<A> method_38314(IndexedIterable<A> indexedIterable, int i) {
            return switch (i) {
                case 0 -> new class_2841$class_6560(field_34566, i);
                case 1, 2 -> new class_2841$class_6560(field_34567, i);
                default -> new class_2841$class_6560(class_2841$class_6563.field_34571, MathHelper.log2DeBruijn(indexedIterable.size()));
            };
        }
    };
    private final int field_34572;

    class_2841$class_6563(int i) {
        this.field_34572 = i;
    }

    public int method_38312() {
        return 1 << this.field_34572 * 3;
    }

    public int method_38313(int i, int j, int k) {
        return (j << this.field_34572 | k) << this.field_34572 | i;
    }

    public abstract <A> class_2841$class_6560<A> method_38314(IndexedIterable<A> indexedIterable, int i);

    <A> int method_38315(IndexedIterable<A> indexedIterable, int i) {
        int j = MathHelper.log2DeBruijn(i);
        class_2841$class_6560<A> record = this.method_38314(indexedIterable, j);
        return record.comp_72() == field_34571 ? j : record.comp_73();
    }
}

