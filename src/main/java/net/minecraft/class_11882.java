package net.minecraft;

import com.mojang.serialization.MapCodec;
import net.minecraft.text.BlockNbtDataSource;
import net.minecraft.text.EntityNbtDataSource;
import net.minecraft.text.NbtDataSource;
import net.minecraft.text.StorageNbtDataSource;
import net.minecraft.text.TextCodecs;
import net.minecraft.util.dynamic.Codecs;

public class class_11882 {
    private static final Codecs.IdMapper<String, MapCodec<? extends NbtDataSource>> field_62497 = new Codecs.IdMapper<>();
    public static final MapCodec<NbtDataSource> field_62496 = TextCodecs.dispatchingCodec(field_62497, NbtDataSource::method_74066, "source");

    static {
        field_62497.put("entity", EntityNbtDataSource.CODEC);
        field_62497.put("block", BlockNbtDataSource.CODEC);
        field_62497.put("storage", StorageNbtDataSource.CODEC);
    }
}

