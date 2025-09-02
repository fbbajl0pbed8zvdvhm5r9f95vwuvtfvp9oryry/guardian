package net.minecraft;

import java.util.List;
import net.minecraft.world.chunk.Palette;
import net.minecraft.world.chunk.PaletteProvider;

public interface class_11895 {
    boolean method_74151();

    int bitsInMemory();

    int bitsInStorage();

    <T> Palette<T> method_74152(PaletteProvider<T> paletteProvider, List<T> list);

    /**
     * A palette data provider constructs an empty data for a paletted
     * container given a palette provider and a desired entry size in bits.
     */
    record DataProvider(Palette.Factory factory, int bits) implements class_11895 {
        @Override
        public boolean method_74151() {
            return false;
        }

        @Override
        public <T> Palette<T> method_74152(PaletteProvider<T> paletteProvider, List<T> list) {
            return this.factory.create(this.bits, list);
        }

        @Override
        public int bitsInMemory() {
            return this.bits;
        }

        @Override
        public int bitsInStorage() {
            return this.bits;
        }
    }

    record class_11896(int bitsInMemory, int bitsInStorage) implements class_11895 {
        @Override
        public boolean method_74151() {
            return true;
        }

        @Override
        public <T> Palette<T> method_74152(PaletteProvider<T> paletteProvider, List<T> list) {
            return paletteProvider.method_74166();
        }
    }
}

