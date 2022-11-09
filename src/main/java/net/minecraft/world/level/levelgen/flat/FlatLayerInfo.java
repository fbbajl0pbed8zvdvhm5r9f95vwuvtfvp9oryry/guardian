package net.minecraft.world.level.levelgen.flat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;

public class FlatLayerInfo {
    public static final Codec<FlatLayerInfo> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Codec.intRange(0, DimensionType.Y_SIZE).fieldOf("height").forGetter(FlatLayerInfo::getHeight), BuiltInRegistries.BLOCK.byNameCodec().fieldOf("block").orElse(Blocks.AIR).forGetter((flatLayerInfo) -> {
            return flatLayerInfo.getBlockState().getBlock();
        })).apply(instance, (BiFunction)(FlatLayerInfo::new));
    });
    private final Block block;
    private final int height;

    public FlatLayerInfo(int i, Block block) {
        this.height = i;
        this.block = block;
    }

    public int getHeight() {
        return this.height;
    }

    public BlockState getBlockState() {
        return this.block.defaultBlockState();
    }

    public String toString() {
        String var10000 = this.height != 1 ? this.height + "*" : "";
        return var10000 + BuiltInRegistries.BLOCK.getKey(this.block);
    }
}

