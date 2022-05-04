package net.minecraft.network.syncher;

import java.util.Optional;
import net.minecraft.core.IdMap;
import net.minecraft.network.FriendlyByteBuf;

public interface EntityDataSerializer<T> {
    void write(FriendlyByteBuf var1, T var2);

    T read(FriendlyByteBuf var1);

    default EntityDataAccessor<T> createAccessor(int i) {
        return new EntityDataAccessor(i, this);
    }

    T copy(T var1);

    static <T> EntityDataSerializer<T> simple(final FriendlyByteBuf.Writer<T> writer, final FriendlyByteBuf.Reader<T> reader) {
        return new ForValueType<T>() {
            public void write(FriendlyByteBuf friendlyByteBuf, T object) {
                writer.accept(friendlyByteBuf, object);
            }

            public T read(FriendlyByteBuf friendlyByteBuf) {
                return reader.apply(friendlyByteBuf);
            }
        };
    }

    static <T> EntityDataSerializer<Optional<T>> optional(FriendlyByteBuf.Writer<T> writer, FriendlyByteBuf.Reader<T> reader) {
        return simple(writer.asOptional(), reader.asOptional());
    }

    static <T extends Enum<T>> EntityDataSerializer<T> simpleEnum(Class<T> class_) {
        return simple(FriendlyByteBuf::writeEnum, (friendlyByteBuf) -> {
            return friendlyByteBuf.readEnum(class_);
        });
    }

    static <T> EntityDataSerializer<T> simpleId(IdMap<T> idMap) {
        return simple((friendlyByteBuf, object) -> {
            friendlyByteBuf.writeId(idMap, object);
        }, (friendlyByteBuf) -> {
            return friendlyByteBuf.readById(idMap);
        });
    }

    public interface ForValueType<T> extends EntityDataSerializer<T> {
        default T copy(T object) {
            return object;
        }
    }
}

