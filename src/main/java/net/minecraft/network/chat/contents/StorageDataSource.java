package net.minecraft.network.chat.contents;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

public record StorageDataSource(ResourceLocation id) implements DataSource {
    public static final MapCodec<StorageDataSource> SUB_CODEC = RecordCodecBuilder.mapCodec((instance) -> {
        return instance.group(ResourceLocation.CODEC.fieldOf("storage").forGetter(StorageDataSource::id)).apply(instance, (Function)(StorageDataSource::new));
    });
    public static final DataSource.Type<StorageDataSource> TYPE;

    public StorageDataSource(ResourceLocation resourceLocation) {
        this.id = resourceLocation;
    }

    public Stream<CompoundTag> getData(CommandSourceStack commandSourceStack) {
        CompoundTag compoundTag = commandSourceStack.getServer().getCommandStorage().get(this.id);
        return Stream.of(compoundTag);
    }

    public DataSource.Type<?> type() {
        return TYPE;
    }

    public String toString() {
        return "storage=" + this.id;
    }

    public ResourceLocation id() {
        return this.id;
    }

    static {
        TYPE = new DataSource.Type(SUB_CODEC, "storage");
    }
}

