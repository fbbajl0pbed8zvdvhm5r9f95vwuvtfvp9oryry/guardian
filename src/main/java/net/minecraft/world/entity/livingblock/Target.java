package net.minecraft.world.entity.livingblock;

import io.netty.buffer.ByteBuf;
import java.util.function.IntFunction;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public interface Target {
    Target NONE = new Target() {
        @Override
        public @Nullable Vec3 resolvePosition(final Level level) {
            return null;
        }

        @Override
        public double distance() {
            return 0.0;
        }

        @Override
        public Target.Type type() {
            return Target.Type.NONE;
        }
    };
    StreamCodec<ByteBuf, Target> STREAM_CODEC = Target.Type.STREAM_CODEC.dispatch(Target::type, Target.Type::streamCodec);

    @Nullable Vec3 resolvePosition(Level level);

    double distance();

    default boolean clearWhenNear() {
        return true;
    }

    Target.Type type();

    static Target near(final Vec3 position, final double distance) {
        return new Target.PositionTarget(position, distance);
    }

    static Target exactlyAt(final Vec3 position) {
        return near(position, 1.0E-6);
    }

    static Target nearEntity(final @Nullable Entity entity, final double distance) {
        return entity == null ? NONE : new Target.EntityTarget(EntityReference.of(entity), distance, true);
    }

    static Target followingEntity(final @Nullable Entity entity, final double distance) {
        return entity == null ? NONE : new Target.EntityTarget(EntityReference.of(entity), distance, false);
    }

    static Target exactlyAtEntity(final @Nullable Entity entity) {
        return nearEntity(entity, 1.0E-6);
    }

    record EntityTarget(EntityReference<Entity> entityReference, double distance, boolean clearWhenNear) implements Target {
        public static final StreamCodec<ByteBuf, Target.EntityTarget> STREAM_CODEC = StreamCodec.composite(
            EntityReference.streamCodec(),
            Target.EntityTarget::entityReference,
            ByteBufCodecs.DOUBLE,
            Target.EntityTarget::distance,
            ByteBufCodecs.BOOL,
            Target.EntityTarget::clearWhenNear,
            Target.EntityTarget::new
        );

        @Override
        public @Nullable Vec3 resolvePosition(final Level level) {
            Entity entity = this.entityReference.getEntity(level, Entity.class);
            return entity != null ? entity.position() : null;
        }

        @Override
        public Target.Type type() {
            return Target.Type.ENTITY;
        }
    }

    record PositionTarget(Vec3 position, double distance) implements Target {
        public static final StreamCodec<ByteBuf, Target.PositionTarget> STREAM_CODEC = StreamCodec.composite(
            Vec3.STREAM_CODEC, Target.PositionTarget::position, ByteBufCodecs.DOUBLE, Target.PositionTarget::distance, Target.PositionTarget::new
        );

        @Override
        public Vec3 resolvePosition(final Level level) {
            return this.position;
        }

        @Override
        public Target.Type type() {
            return Target.Type.POSITION;
        }
    }

    enum Type {
        NONE(StreamCodec.unit(Target.NONE)),
        POSITION(Target.PositionTarget.STREAM_CODEC),
        ENTITY(Target.EntityTarget.STREAM_CODEC);

        public static final IntFunction<Target.Type> BY_ID = ByIdMap.continuous(Enum::ordinal, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        public static final StreamCodec<ByteBuf, Target.Type> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, Enum::ordinal);
        private final StreamCodec<ByteBuf, ? extends Target> streamCodec;

        Type(final StreamCodec<ByteBuf, ? extends Target> streamCodec) {
            this.streamCodec = streamCodec;
        }

        public StreamCodec<ByteBuf, ? extends Target> streamCodec() {
            return this.streamCodec;
        }
    }
}

