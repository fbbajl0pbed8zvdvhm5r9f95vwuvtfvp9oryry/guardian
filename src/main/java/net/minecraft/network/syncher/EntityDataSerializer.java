package net.minecraft.network.syncher;

import java.util.Optional;
import net.minecraft.core.IdMap;
import net.minecraft.network.FriendlyByteBuf;

/**
 * Handles encoding and decoding of data for {@link SynchedEntityData}.
 * Note that mods cannot add new serializers, because this is not a managed registry and the serializer ID is limited to 16.
 */
public interface EntityDataSerializer<T> {
    void write(FriendlyByteBuf buffer, T value);

    T read(FriendlyByteBuf buffer);

    default EntityDataAccessor<T> createAccessor(int id) {
        return new EntityDataAccessor<>(id, this);
    }

    T copy(T value);

    static <T> EntityDataSerializer<T> simple(final FriendlyByteBuf.Writer<T> valueWriter, final FriendlyByteBuf.Reader<T> valueReader) {
        return new EntityDataSerializer.ForValueType<T>() {
            @Override
            public void write(FriendlyByteBuf buffer, T value) {
                valueWriter.accept(buffer, value);
            }

            @Override
            public T read(FriendlyByteBuf buffer) {
                return valueReader.apply(buffer);
            }
        };
    }

    static <T> EntityDataSerializer<Optional<T>> optional(FriendlyByteBuf.Writer<T> valueWriter, FriendlyByteBuf.Reader<T> valueReader) {
        return simple(valueWriter.asOptional(), valueReader.asOptional());
    }

    static <T extends Enum<T>> EntityDataSerializer<T> simpleEnum(Class<T> enumType) {
        return simple(FriendlyByteBuf::writeEnum, friendlyByteBuf -> friendlyByteBuf.readEnum(enumType));
    }

    static <T> EntityDataSerializer<T> simpleId(IdMap<T> map) {
        return simple((friendlyByteBuf, object) -> friendlyByteBuf.writeId(map, (T)object), friendlyByteBuf -> friendlyByteBuf.readById(map));
    }

    interface ForValueType<T> extends EntityDataSerializer<T> {
        @Override
        default T copy(T value) {
            return value;
        }
    }
}

