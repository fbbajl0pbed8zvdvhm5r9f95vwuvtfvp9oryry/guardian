package net.minecraft.network.chat.contents;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.arguments.coordinates.Coordinates;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;

public record BlockDataSource(String posPattern, @Nullable Coordinates compiledPos) implements DataSource {
    public static final MapCodec<BlockDataSource> SUB_CODEC = RecordCodecBuilder.mapCodec((instance) -> {
        return instance.group(Codec.STRING.fieldOf("block").forGetter(BlockDataSource::posPattern)).apply(instance, (Function)(BlockDataSource::new));
    });
    public static final DataSource.Type<BlockDataSource> TYPE;

    public BlockDataSource(String string) {
        this(string, compilePos(string));
    }

    public BlockDataSource(String string, @Nullable Coordinates coordinates) {
        this.posPattern = string;
        this.compiledPos = coordinates;
    }

    @Nullable
    private static Coordinates compilePos(String string) {
        try {
            return BlockPosArgument.blockPos().parse(new StringReader(string));
        } catch (CommandSyntaxException var2) {
            return null;
        }
    }

    public Stream<CompoundTag> getData(CommandSourceStack commandSourceStack) {
        if (this.compiledPos != null) {
            ServerLevel serverLevel = commandSourceStack.getLevel();
            BlockPos blockPos = this.compiledPos.getBlockPos(commandSourceStack);
            if (serverLevel.isLoaded(blockPos)) {
                BlockEntity blockEntity = serverLevel.getBlockEntity(blockPos);
                if (blockEntity != null) {
                    return Stream.of(blockEntity.saveWithFullMetadata());
                }
            }
        }

        return Stream.empty();
    }

    public DataSource.Type<?> type() {
        return TYPE;
    }

    public String toString() {
        return "block=" + this.posPattern;
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else {
            boolean var10000;
            if (object instanceof BlockDataSource) {
                BlockDataSource blockDataSource = (BlockDataSource)object;
                if (this.posPattern.equals(blockDataSource.posPattern)) {
                    var10000 = true;
                    return var10000;
                }
            }

            var10000 = false;
            return var10000;
        }
    }

    public int hashCode() {
        return this.posPattern.hashCode();
    }

    public String posPattern() {
        return this.posPattern;
    }

    @Nullable
    public Coordinates compiledPos() {
        return this.compiledPos;
    }

    static {
        TYPE = new DataSource.Type(SUB_CODEC, "block");
    }
}

