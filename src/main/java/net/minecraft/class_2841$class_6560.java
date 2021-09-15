package net.minecraft;

import javax.annotation.Nullable;
import net.minecraft.util.collection.IndexedIterable;
import net.minecraft.util.collection.PackedIntegerArray;
import net.minecraft.world.chunk.Palette;
import net.minecraft.world.chunk.PaletteResizeListener;

record class_2841$class_6560<T>(class_2837$class_6559 comp_72, int comp_73) {
    public class_2841$class_6561<T> method_38305(IndexedIterable<T> indexedIterable, PaletteResizeListener<T> paletteResizeListener, int i, @Nullable long[] ls) {
        class_6490 lvt5 = this.comp_73 == 0 ? new class_6502(i) : new PackedIntegerArray(this.comp_73, i, ls);
        Palette<T> palette = this.comp_72.create(this.comp_73, indexedIterable, paletteResizeListener);
        return new class_2841$class_6561<>(this, lvt5, palette);
    }
}

