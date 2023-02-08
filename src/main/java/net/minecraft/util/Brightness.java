package net.minecraft.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;

public record Brightness(int block, int sky) {
    public static final Codec<Integer> LIGHT_VALUE_CODEC = ExtraCodecs.intRange(0, 15);
    public static final Codec<Brightness> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(LIGHT_VALUE_CODEC.fieldOf("block").forGetter(Brightness::block), LIGHT_VALUE_CODEC.fieldOf("sky").forGetter(Brightness::sky)).apply(instance, (BiFunction)(Brightness::new));
    });
    public static Brightness FULL_BRIGHT = new Brightness(15, 15);

    public Brightness(int i, int j) {
        this.block = i;
        this.sky = j;
    }

    public int pack() {
        return this.block << 4 | this.sky << 20;
    }

    public static Brightness unpack(int i) {
        int j = i >> 4 & '\uffff';
        int k = i >> 20 & '\uffff';
        return new Brightness(j, k);
    }

    public int block() {
        return this.block;
    }

    public int sky() {
        return this.sky;
    }
}

