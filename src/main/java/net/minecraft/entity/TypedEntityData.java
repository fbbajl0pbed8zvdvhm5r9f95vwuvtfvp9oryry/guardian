package net.minecraft.entity;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.component.ComponentsAccess;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.Item;
import net.minecraft.item.tooltip.TooltipAppender;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.storage.NbtReadView;
import net.minecraft.storage.NbtWriteView;
import net.minecraft.text.Text;
import net.minecraft.util.ErrorReporter;
import net.minecraft.util.Formatting;
import org.slf4j.Logger;

public final class TypedEntityData<IdType> implements TooltipAppender {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String ID_KEY = "id";
    private final IdType type;
    private final NbtCompound nbt;

    public static <T> Codec<TypedEntityData<T>> createCodec(Codec<T> typeCodec) {
        return RecordCodecBuilder.create(
            instance -> instance.group(
                    typeCodec.fieldOf("id").forGetter((Function<TypedEntityData<T>, T>)(TypedEntityData::getType)),
                    MapCodec.assumeMapUnsafe(NbtComponent.COMPOUND_CODEC).forGetter(TypedEntityData::getNbtWithoutId)
                )
                .apply(instance, (BiFunction<T, NbtCompound, TypedEntityData<T>>)(TypedEntityData::new))
        );
    }

    public static <B extends ByteBuf, T> PacketCodec<B, TypedEntityData<T>> createPacketCodec(PacketCodec<B, T> typePacketCodec) {
        return PacketCodec.tuple(
            typePacketCodec,
            (Function<TypedEntityData<T>, T>)(TypedEntityData::getType),
            PacketCodecs.NBT_COMPOUND,
            TypedEntityData::getNbtWithoutId,
            (BiFunction<T, NbtCompound, TypedEntityData<T>>)(TypedEntityData::new)
        );
    }

    private TypedEntityData(IdType type, NbtCompound nbt) {
        this.type = type;
        this.nbt = stripId(nbt);
    }

    public static <T> TypedEntityData<T> create(T type, NbtCompound nbt) {
        return new TypedEntityData<>(type, nbt);
    }

    private static NbtCompound stripId(NbtCompound nbt) {
        if (nbt.contains("id")) {
            NbtCompound nbtCompound = nbt.copy();
            nbtCompound.remove("id");
            return nbtCompound;
        } else {
            return nbt;
        }
    }

    public IdType getType() {
        return this.type;
    }

    public boolean contains(String key) {
        return this.nbt.contains(key);
    }

    @Override
    public boolean equals(Object other) {
        if (other == this) {
            return true;
        } else {
            return !(other instanceof TypedEntityData<?> typedEntityData)
                ? false
                : this.type == typedEntityData.type && this.method_72539().equals(typedEntityData.method_72539());
        }
    }

    @Override
    public int hashCode() {
        return 31 * this.type.hashCode() + super.hashCode();
    }

    @Override
    public String toString() {
        return this.type + " " + super.toString();
    }

    public void applyToEntity(Entity entity) {
        try (ErrorReporter.Logging logging = new ErrorReporter.Logging(entity.getErrorReporterContext(), LOGGER)) {
            NbtWriteView nbtWriteView = NbtWriteView.create(logging, entity.getRegistryManager());
            entity.writeData(nbtWriteView);
            NbtCompound nbtCompound = nbtWriteView.getNbt();
            UUID uUID = entity.getUuid();
            nbtCompound.copyFrom(this.method_72539());
            entity.readData(NbtReadView.create(logging, entity.getRegistryManager(), nbtCompound));
            entity.setUuid(uUID);
        }
    }

    public boolean applyToBlockEntity(BlockEntity blockEntity, RegistryWrapper.WrapperLookup registryLookup) {
        try (ErrorReporter.Logging logging = new ErrorReporter.Logging(blockEntity.getReporterContext(), LOGGER)) {
            NbtWriteView nbtWriteView = NbtWriteView.create(logging, registryLookup);
            blockEntity.writeComponentlessData(nbtWriteView);
            NbtCompound nbtCompound = nbtWriteView.getNbt();
            NbtCompound nbtCompound2 = nbtCompound.copy();
            nbtCompound.copyFrom(this.method_72539());
            if (!nbtCompound.equals(nbtCompound2)) {
                try {
                    blockEntity.readComponentlessData(NbtReadView.create(logging, registryLookup, nbtCompound));
                    blockEntity.markDirty();
                    return true;
                } catch (Exception exception) {
                    LOGGER.warn("Failed to apply custom data to block entity at {}", blockEntity.getPos(), exception);

                    try {
                        blockEntity.readComponentlessData(NbtReadView.create(logging.makeChild(() -> "(rollback)"), registryLookup, nbtCompound2));
                    } catch (Exception exception2) {
                        LOGGER.warn("Failed to rollback block entity at {} after failure", blockEntity.getPos(), exception2);
                    }
                }
            }

            return false;
        }
    }

    private NbtCompound getNbtWithoutId() {
        return this.nbt;
    }

    @Deprecated
    public NbtCompound method_72539() {
        return this.nbt;
    }

    public NbtCompound copyNbtWithoutId() {
        return this.nbt.copy();
    }

    @Override
    public void appendTooltip(Item.TooltipContext context, Consumer<Text> textConsumer, TooltipType type, ComponentsAccess components) {
        if (this.type.getClass() == EntityType.class) {
            EntityType<?> entityType = (EntityType<?>)this.type;
            if (context.isDifficultyPeaceful() && !entityType.isAllowedInPeaceful()) {
                textConsumer.accept(Text.translatable("item.spawn_egg.peaceful").formatted(Formatting.RED));
            }
        }
    }
}

