package net.minecraft.world.entity;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.players.OldUsersConverter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.UUIDLookup;
import net.minecraft.world.level.entity.UniquelyIdentifyable;

public class EntityReference<StoredEntityType extends UniquelyIdentifyable> {
    private Either<UUID, StoredEntityType> entity;

    public static <Type extends UniquelyIdentifyable> Codec<EntityReference<Type>> codec() {
        return UUIDUtil.CODEC.xmap(EntityReference::new, EntityReference::getUUID);
    }

    public static <Type extends UniquelyIdentifyable> StreamCodec<ByteBuf, EntityReference<Type>> streamCodec() {
        return UUIDUtil.STREAM_CODEC.map(EntityReference::new, EntityReference::getUUID);
    }

    public EntityReference(StoredEntityType uniquelyIdentifyable) {
        this.entity = Either.right(uniquelyIdentifyable);
    }

    public EntityReference(UUID uUID) {
        this.entity = Either.left(uUID);
    }

    public UUID getUUID() {
        return this.entity.map(uUID -> (UUID)uUID, UniquelyIdentifyable::getUUID);
    }

    @Nullable
    public StoredEntityType getEntity(UUIDLookup<? super StoredEntityType> uUIDLookup, Class<StoredEntityType> class_) {
        Optional<StoredEntityType> optional = this.entity.right();
        if (optional.isPresent()) {
            StoredEntityType uniquelyIdentifyable = optional.get();
            if (!uniquelyIdentifyable.isRemoved()) {
                return uniquelyIdentifyable;
            }

            this.entity = Either.left(uniquelyIdentifyable.getUUID());
        }

        Optional<UUID> optional2 = this.entity.left();
        if (optional2.isPresent()) {
            StoredEntityType uniquelyIdentifyable2 = this.resolve(uUIDLookup.getEntity(optional2.get()), class_);
            if (uniquelyIdentifyable2 != null && !uniquelyIdentifyable2.isRemoved()) {
                this.entity = Either.right(uniquelyIdentifyable2);
                return uniquelyIdentifyable2;
            }
        }

        return null;
    }

    @Nullable
    private StoredEntityType resolve(@Nullable UniquelyIdentifyable uniquelyIdentifyable, Class<StoredEntityType> class_) {
        return uniquelyIdentifyable != null && class_.isAssignableFrom(uniquelyIdentifyable.getClass()) ? class_.cast(uniquelyIdentifyable) : null;
    }

    public boolean matches(StoredEntityType uniquelyIdentifyable) {
        return this.getUUID().equals(uniquelyIdentifyable.getUUID());
    }

    public void store(CompoundTag compoundTag, String string) {
        compoundTag.putUUID(string, this.getUUID());
    }

    @Nullable
    public static <StoredEntityType extends UniquelyIdentifyable> StoredEntityType get(
        @Nullable EntityReference<StoredEntityType> entityReference, UUIDLookup<? super StoredEntityType> uUIDLookup, Class<StoredEntityType> class_
    ) {
        return entityReference != null ? entityReference.getEntity(uUIDLookup, class_) : null;
    }

    @Nullable
    public static <StoredEntityType extends UniquelyIdentifyable> EntityReference<StoredEntityType> read(CompoundTag compoundTag, String string) {
        return compoundTag.hasUUID(string) ? new EntityReference<>(compoundTag.getUUID(string)) : null;
    }

    @Nullable
    public static <StoredEntityType extends UniquelyIdentifyable> EntityReference<StoredEntityType> readWithOldOwnerConversion(
        CompoundTag compoundTag, String string, Level level
    ) {
        if (compoundTag.hasUUID(string)) {
            return read(compoundTag, string);
        }

        String string2 = compoundTag.getString(string);
        UUID uUID = OldUsersConverter.convertMobOwnerIfNecessary(level.getServer(), string2);
        return uUID != null ? new EntityReference<>(uUID) : null;
    }
}

