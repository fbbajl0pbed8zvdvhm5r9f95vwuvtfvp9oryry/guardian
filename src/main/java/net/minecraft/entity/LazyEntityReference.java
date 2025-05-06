package net.minecraft.entity;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.server.ServerConfigHandler;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.Uuids;
import net.minecraft.world.World;
import net.minecraft.world.entity.EntityQueriable;
import net.minecraft.world.entity.UniquelyIdentifiable;

public final class LazyEntityReference<StoredEntityType extends UniquelyIdentifiable> {
    private static final Codec<? extends LazyEntityReference<?>> CODEC = Uuids.INT_STREAM_CODEC.xmap(LazyEntityReference::new, LazyEntityReference::getUuid);
    private static final PacketCodec<ByteBuf, ? extends LazyEntityReference<?>> PACKET_CODEC = Uuids.PACKET_CODEC
        .xmap(LazyEntityReference::new, LazyEntityReference::getUuid);
    private Either<UUID, StoredEntityType> value;

    public static <Type extends UniquelyIdentifiable> Codec<LazyEntityReference<Type>> createCodec() {
        return (Codec<LazyEntityReference<Type>>)CODEC;
    }

    public static <Type extends UniquelyIdentifiable> PacketCodec<ByteBuf, LazyEntityReference<Type>> createPacketCodec() {
        return (PacketCodec<ByteBuf, LazyEntityReference<Type>>)PACKET_CODEC;
    }

    public LazyEntityReference(StoredEntityType value) {
        this.value = Either.right(value);
    }

    public LazyEntityReference(UUID value) {
        this.value = Either.left(value);
    }

    public UUID getUuid() {
        return this.value.map(uuid -> (UUID)uuid, UniquelyIdentifiable::getUuid);
    }

    @Nullable
    public StoredEntityType resolve(EntityQueriable<? super StoredEntityType> world, Class<StoredEntityType> type) {
        Optional<StoredEntityType> optional = this.value.right();
        if (optional.isPresent()) {
            StoredEntityType uniquelyIdentifiable = optional.get();
            if (!uniquelyIdentifiable.isRemoved()) {
                return uniquelyIdentifiable;
            }

            this.value = Either.left(uniquelyIdentifiable.getUuid());
        }

        Optional<UUID> optional2 = this.value.left();
        if (optional2.isPresent()) {
            StoredEntityType uniquelyIdentifiable2 = this.cast(world.getEntity(optional2.get()), type);
            if (uniquelyIdentifiable2 != null && !uniquelyIdentifiable2.isRemoved()) {
                this.value = Either.right(uniquelyIdentifiable2);
                return uniquelyIdentifiable2;
            }
        }

        return null;
    }

    @Nullable
    private StoredEntityType cast(@Nullable UniquelyIdentifiable entity, Class<StoredEntityType> clazz) {
        return entity != null && clazz.isAssignableFrom(entity.getClass()) ? clazz.cast(entity) : null;
    }

    public boolean uuidEquals(StoredEntityType o) {
        return this.getUuid().equals(o.getUuid());
    }

    public void writeData(WriteView view, String key) {
        view.put(key, Uuids.INT_STREAM_CODEC, this.getUuid());
    }

    public static void writeData(@Nullable LazyEntityReference<?> entityRef, WriteView view, String key) {
        if (entityRef != null) {
            entityRef.writeData(view, key);
        }
    }

    @Nullable
    public static <StoredEntityType extends UniquelyIdentifiable> StoredEntityType resolve(
        @Nullable LazyEntityReference<StoredEntityType> entity, EntityQueriable<? super StoredEntityType> world, Class<StoredEntityType> type
    ) {
        return entity != null ? entity.resolve(world, type) : null;
    }

    @Nullable
    public static <StoredEntityType extends UniquelyIdentifiable> LazyEntityReference<StoredEntityType> fromData(ReadView view, String key) {
        return view.read(key, createCodec()).orElse(null);
    }

    @Nullable
    public static <StoredEntityType extends UniquelyIdentifiable> LazyEntityReference<StoredEntityType> fromDataOrPlayerName(
        ReadView view, String key, World world
    ) {
        Optional<UUID> optional = view.read(key, Uuids.INT_STREAM_CODEC);
        return optional.isPresent()
            ? new LazyEntityReference<>(optional.get())
            : view.getOptionalString(key)
                .map(name -> ServerConfigHandler.getPlayerUuidByName(world.getServer(), name))
                .map(LazyEntityReference::new)
                .orElse(null);
    }

    @Override
    public boolean equals(Object object) {
        return object == this ? true : object instanceof LazyEntityReference<?> lazyEntityReference && this.getUuid().equals(lazyEntityReference.getUuid());
    }

    @Override
    public int hashCode() {
        return this.getUuid().hashCode();
    }
}

