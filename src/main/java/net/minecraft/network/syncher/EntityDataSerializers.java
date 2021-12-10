package net.minecraft.network.syncher;

import java.util.Optional;
import java.util.OptionalInt;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.Rotations;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CrudeIncrementalIntIdentityHashBiMap;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Registry for {@link EntityDataSerializer}.
 */
public class EntityDataSerializers {
    private static final CrudeIncrementalIntIdentityHashBiMap<EntityDataSerializer<?>> SERIALIZERS = CrudeIncrementalIntIdentityHashBiMap.create(16);
    public static final EntityDataSerializer<Byte> BYTE = new EntityDataSerializer<Byte>() {
        public void write(FriendlyByteBuf buffer, Byte value) {
            buffer.writeByte(value);
        }

        public Byte read(FriendlyByteBuf buffer) {
            return buffer.readByte();
        }

        public Byte copy(Byte value) {
            return value;
        }
    };
    public static final EntityDataSerializer<Integer> INT = new EntityDataSerializer<Integer>() {
        public void write(FriendlyByteBuf buffer, Integer value) {
            buffer.writeVarInt(value);
        }

        public Integer read(FriendlyByteBuf buffer) {
            return buffer.readVarInt();
        }

        public Integer copy(Integer value) {
            return value;
        }
    };
    public static final EntityDataSerializer<Float> FLOAT = new EntityDataSerializer<Float>() {
        public void write(FriendlyByteBuf buffer, Float value) {
            buffer.writeFloat(value);
        }

        public Float read(FriendlyByteBuf buffer) {
            return buffer.readFloat();
        }

        public Float copy(Float value) {
            return value;
        }
    };
    public static final EntityDataSerializer<String> STRING = new EntityDataSerializer<String>() {
        public void write(FriendlyByteBuf buffer, String value) {
            buffer.writeUtf(value);
        }

        public String read(FriendlyByteBuf buffer) {
            return buffer.readUtf();
        }

        public String copy(String value) {
            return value;
        }
    };
    public static final EntityDataSerializer<Component> COMPONENT = new EntityDataSerializer<Component>() {
        public void write(FriendlyByteBuf buffer, Component value) {
            buffer.writeComponent(value);
        }

        public Component read(FriendlyByteBuf buffer) {
            return buffer.readComponent();
        }

        public Component copy(Component value) {
            return value;
        }
    };
    public static final EntityDataSerializer<Optional<Component>> OPTIONAL_COMPONENT = new EntityDataSerializer<Optional<Component>>() {
        public void write(FriendlyByteBuf buffer, Optional<Component> value) {
            if (value.isPresent()) {
                buffer.writeBoolean(true);
                buffer.writeComponent(value.get());
            } else {
                buffer.writeBoolean(false);
            }
        }

        public Optional<Component> read(FriendlyByteBuf buffer) {
            return buffer.readBoolean() ? Optional.of(buffer.readComponent()) : Optional.empty();
        }

        public Optional<Component> copy(Optional<Component> value) {
            return value;
        }
    };
    public static final EntityDataSerializer<ItemStack> ITEM_STACK = new EntityDataSerializer<ItemStack>() {
        public void write(FriendlyByteBuf buffer, ItemStack value) {
            buffer.writeItem(value);
        }

        public ItemStack read(FriendlyByteBuf buffer) {
            return buffer.readItem();
        }

        public ItemStack copy(ItemStack value) {
            return value.copy();
        }
    };
    public static final EntityDataSerializer<Optional<BlockState>> BLOCK_STATE = new EntityDataSerializer<Optional<BlockState>>() {
        public void write(FriendlyByteBuf buffer, Optional<BlockState> value) {
            if (value.isPresent()) {
                buffer.writeVarInt(Block.getId(value.get()));
            } else {
                buffer.writeVarInt(0);
            }
        }

        public Optional<BlockState> read(FriendlyByteBuf buffer) {
            int i = buffer.readVarInt();
            return i == 0 ? Optional.empty() : Optional.of(Block.stateById(i));
        }

        public Optional<BlockState> copy(Optional<BlockState> value) {
            return value;
        }
    };
    public static final EntityDataSerializer<Boolean> BOOLEAN = new EntityDataSerializer<Boolean>() {
        public void write(FriendlyByteBuf buffer, Boolean value) {
            buffer.writeBoolean(value);
        }

        public Boolean read(FriendlyByteBuf buffer) {
            return buffer.readBoolean();
        }

        public Boolean copy(Boolean value) {
            return value;
        }
    };
    public static final EntityDataSerializer<ParticleOptions> PARTICLE = new EntityDataSerializer<ParticleOptions>() {
        public void write(FriendlyByteBuf buffer, ParticleOptions value) {
            buffer.writeVarInt(Registry.PARTICLE_TYPE.getId(value.getType()));
            value.writeToNetwork(buffer);
        }

        public ParticleOptions read(FriendlyByteBuf buffer) {
            return this.readParticle(buffer, (ParticleType<ParticleOptions>)Registry.PARTICLE_TYPE.byId(buffer.readVarInt()));
        }

        private <T extends ParticleOptions> T readParticle(FriendlyByteBuf friendlyByteBuf, ParticleType<T> particleType) {
            return particleType.getDeserializer().fromNetwork(particleType, friendlyByteBuf);
        }

        public ParticleOptions copy(ParticleOptions value) {
            return value;
        }
    };
    public static final EntityDataSerializer<Rotations> ROTATIONS = new EntityDataSerializer<Rotations>() {
        public void write(FriendlyByteBuf buffer, Rotations value) {
            buffer.writeFloat(value.getX());
            buffer.writeFloat(value.getY());
            buffer.writeFloat(value.getZ());
        }

        public Rotations read(FriendlyByteBuf buffer) {
            return new Rotations(buffer.readFloat(), buffer.readFloat(), buffer.readFloat());
        }

        public Rotations copy(Rotations value) {
            return value;
        }
    };
    public static final EntityDataSerializer<BlockPos> BLOCK_POS = new EntityDataSerializer<BlockPos>() {
        public void write(FriendlyByteBuf buffer, BlockPos value) {
            buffer.writeBlockPos(value);
        }

        public BlockPos read(FriendlyByteBuf buffer) {
            return buffer.readBlockPos();
        }

        public BlockPos copy(BlockPos value) {
            return value;
        }
    };
    public static final EntityDataSerializer<Optional<BlockPos>> OPTIONAL_BLOCK_POS = new EntityDataSerializer<Optional<BlockPos>>() {
        public void write(FriendlyByteBuf buffer, Optional<BlockPos> value) {
            buffer.writeBoolean(value.isPresent());
            if (value.isPresent()) {
                buffer.writeBlockPos(value.get());
            }
        }

        public Optional<BlockPos> read(FriendlyByteBuf buffer) {
            return !buffer.readBoolean() ? Optional.empty() : Optional.of(buffer.readBlockPos());
        }

        public Optional<BlockPos> copy(Optional<BlockPos> value) {
            return value;
        }
    };
    public static final EntityDataSerializer<Direction> DIRECTION = new EntityDataSerializer<Direction>() {
        public void write(FriendlyByteBuf buffer, Direction value) {
            buffer.writeEnum(value);
        }

        public Direction read(FriendlyByteBuf buffer) {
            return buffer.readEnum(Direction.class);
        }

        public Direction copy(Direction value) {
            return value;
        }
    };
    public static final EntityDataSerializer<Optional<UUID>> OPTIONAL_UUID = new EntityDataSerializer<Optional<UUID>>() {
        public void write(FriendlyByteBuf buffer, Optional<UUID> value) {
            buffer.writeBoolean(value.isPresent());
            if (value.isPresent()) {
                buffer.writeUUID(value.get());
            }
        }

        public Optional<UUID> read(FriendlyByteBuf buffer) {
            return !buffer.readBoolean() ? Optional.empty() : Optional.of(buffer.readUUID());
        }

        public Optional<UUID> copy(Optional<UUID> value) {
            return value;
        }
    };
    public static final EntityDataSerializer<CompoundTag> COMPOUND_TAG = new EntityDataSerializer<CompoundTag>() {
        public void write(FriendlyByteBuf buffer, CompoundTag value) {
            buffer.writeNbt(value);
        }

        public CompoundTag read(FriendlyByteBuf buffer) {
            return buffer.readNbt();
        }

        public CompoundTag copy(CompoundTag value) {
            return value.copy();
        }
    };
    public static final EntityDataSerializer<VillagerData> VILLAGER_DATA = new EntityDataSerializer<VillagerData>() {
        public void write(FriendlyByteBuf buffer, VillagerData value) {
            buffer.writeVarInt(Registry.VILLAGER_TYPE.getId(value.getType()));
            buffer.writeVarInt(Registry.VILLAGER_PROFESSION.getId(value.getProfession()));
            buffer.writeVarInt(value.getLevel());
        }

        public VillagerData read(FriendlyByteBuf buffer) {
            return new VillagerData(
                Registry.VILLAGER_TYPE.byId(buffer.readVarInt()), Registry.VILLAGER_PROFESSION.byId(buffer.readVarInt()), buffer.readVarInt()
            );
        }

        public VillagerData copy(VillagerData value) {
            return value;
        }
    };
    public static final EntityDataSerializer<OptionalInt> OPTIONAL_UNSIGNED_INT = new EntityDataSerializer<OptionalInt>() {
        public void write(FriendlyByteBuf buffer, OptionalInt value) {
            buffer.writeVarInt(value.orElse(-1) + 1);
        }

        public OptionalInt read(FriendlyByteBuf buffer) {
            int i = buffer.readVarInt();
            return i == 0 ? OptionalInt.empty() : OptionalInt.of(i - 1);
        }

        public OptionalInt copy(OptionalInt value) {
            return value;
        }
    };
    public static final EntityDataSerializer<Pose> POSE = new EntityDataSerializer<Pose>() {
        public void write(FriendlyByteBuf buffer, Pose value) {
            buffer.writeEnum(value);
        }

        public Pose read(FriendlyByteBuf buffer) {
            return buffer.readEnum(Pose.class);
        }

        public Pose copy(Pose value) {
            return value;
        }
    };

    public static void registerSerializer(EntityDataSerializer<?> serializer) {
        SERIALIZERS.add(serializer);
    }

    @Nullable
    public static EntityDataSerializer<?> getSerializer(int id) {
        return SERIALIZERS.byId(id);
    }

    public static int getSerializedId(EntityDataSerializer<?> serializer) {
        return SERIALIZERS.getId(serializer);
    }

    private EntityDataSerializers() {
    }

    static {
        registerSerializer(BYTE);
        registerSerializer(INT);
        registerSerializer(FLOAT);
        registerSerializer(STRING);
        registerSerializer(COMPONENT);
        registerSerializer(OPTIONAL_COMPONENT);
        registerSerializer(ITEM_STACK);
        registerSerializer(BOOLEAN);
        registerSerializer(ROTATIONS);
        registerSerializer(BLOCK_POS);
        registerSerializer(OPTIONAL_BLOCK_POS);
        registerSerializer(DIRECTION);
        registerSerializer(OPTIONAL_UUID);
        registerSerializer(BLOCK_STATE);
        registerSerializer(COMPOUND_TAG);
        registerSerializer(PARTICLE);
        registerSerializer(VILLAGER_DATA);
        registerSerializer(OPTIONAL_UNSIGNED_INT);
        registerSerializer(POSE);
    }
}

