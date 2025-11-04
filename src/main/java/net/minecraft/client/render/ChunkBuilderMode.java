package net.minecraft.client.render;

import com.mojang.serialization.Codec;
import java.util.function.IntFunction;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;
import net.minecraft.util.function.ValueLists;

@Environment(EnvType.CLIENT)
public enum ChunkBuilderMode {
    NONE(0, "options.prioritizeChunkUpdates.none"),
    PLAYER_AFFECTED(1, "options.prioritizeChunkUpdates.byPlayer"),
    NEARBY(2, "options.prioritizeChunkUpdates.nearby");

    private static final IntFunction<ChunkBuilderMode> field_64425 = ValueLists.createIndexToValueFunction(
        chunkBuilderMode -> chunkBuilderMode.id, values(), ValueLists.OutOfBoundsHandling.WRAP
    );
    public static final Codec<ChunkBuilderMode> field_64424 = Codec.INT.xmap(field_64425::apply, chunkBuilderMode -> chunkBuilderMode.id);
    private final int id;
    private final Text field_64426;

    ChunkBuilderMode(final int id, final String name) {
        this.id = id;
        this.field_64426 = Text.translatable(name);
    }

    public Text method_76535() {
        return this.field_64426;
    }
}

