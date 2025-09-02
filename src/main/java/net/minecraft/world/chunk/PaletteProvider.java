package net.minecraft.world.chunk;

import net.minecraft.class_11895;
import net.minecraft.util.collection.IndexedIterable;
import net.minecraft.util.math.MathHelper;

/**
 * A palette provider determines what type of palette to choose given the
 * bits used to represent each element. In addition, it controls how the
 * data in the serialized container is read based on the palette given.
 */
public abstract class PaletteProvider<T> {
    private static final Palette.Factory SINGULAR = SingularPalette::create;
    private static final Palette.Factory ARRAY = ArrayPalette::create;
    private static final Palette.Factory BI_MAP = BiMapPalette::create;
    static final class_11895 field_62438 = new class_11895.DataProvider(SINGULAR, 0);
    static final class_11895 field_62439 = new class_11895.DataProvider(ARRAY, 1);
    static final class_11895 field_62440 = new class_11895.DataProvider(ARRAY, 2);
    static final class_11895 field_62441 = new class_11895.DataProvider(ARRAY, 3);
    static final class_11895 field_62442 = new class_11895.DataProvider(ARRAY, 4);
    static final class_11895 field_62443 = new class_11895.DataProvider(BI_MAP, 5);
    static final class_11895 field_62444 = new class_11895.DataProvider(BI_MAP, 6);
    static final class_11895 field_62445 = new class_11895.DataProvider(BI_MAP, 7);
    static final class_11895 field_62446 = new class_11895.DataProvider(BI_MAP, 8);
    private final IndexedIterable<T> field_62542;
    private final IdListPalette<T> field_62543;
    protected final int field_62541;
    private final int field_62544;
    private final int field_62545;

    PaletteProvider(IndexedIterable<T> indexedIterable, int i) {
        this.field_62542 = indexedIterable;
        this.field_62543 = new IdListPalette<>(indexedIterable);
        this.field_62541 = method_74167(indexedIterable.size());
        this.field_62544 = i;
        this.field_62545 = 1 << i * 3;
    }

    public static <T> PaletteProvider<T> method_74162(IndexedIterable<T> indexedIterable) {
        return new PaletteProvider<T>(indexedIterable, 4) {
            @Override
            public class_11895 createDataProvider(int i) {
                return switch (i) {
                    case 0 -> PaletteProvider.field_62438;
                    case 1, 2, 3, 4 -> PaletteProvider.field_62442;
                    case 5 -> PaletteProvider.field_62443;
                    case 6 -> PaletteProvider.field_62444;
                    case 7 -> PaletteProvider.field_62445;
                    case 8 -> PaletteProvider.field_62446;
                    default -> new class_11895.class_11896(this.field_62541, i);
                };
            }
        };
    }

    public static <T> PaletteProvider<T> method_74165(IndexedIterable<T> indexedIterable) {
        return new PaletteProvider<T>(indexedIterable, 2) {
            @Override
            public class_11895 createDataProvider(int i) {
                return switch (i) {
                    case 0 -> PaletteProvider.field_62438;
                    case 1 -> PaletteProvider.field_62439;
                    case 2 -> PaletteProvider.field_62440;
                    case 3 -> PaletteProvider.field_62441;
                    default -> new class_11895.class_11896(this.field_62541, i);
                };
            }
        };
    }

    public int method_74161() {
        return this.field_62545;
    }

    /**
     * {@return the index of an object in the storage given its x, y, z coordinates}
     * 
     * @param x the x coordinate
     * @param y the y coordinate
     * @param z the z coordinate
     */
    public int computeIndex(int x, int y, int z) {
        return (y << this.field_62544 | z) << this.field_62544 | x;
    }

    public IndexedIterable<T> method_74163() {
        return this.field_62542;
    }

    public IdListPalette<T> method_74166() {
        return this.field_62543;
    }

    /**
     * Creates a data provider that is suitable to represent objects with
     * {@code bits} size in the storage.
     * 
     * @return the data provider
     */
    protected abstract class_11895 createDataProvider(int i);

    protected class_11895 method_74164(int i) {
        int j = method_74167(i);
        return this.createDataProvider(j);
    }

    private static int method_74167(int i) {
        return MathHelper.ceilLog2(i);
    }
}

