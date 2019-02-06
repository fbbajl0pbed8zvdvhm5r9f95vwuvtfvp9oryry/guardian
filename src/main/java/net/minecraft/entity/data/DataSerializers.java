package net.minecraft.entity.data;

import java.util.Optional;
import java.util.OptionalInt;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.Text;
import net.minecraft.unmapped.C_56505508;
import net.minecraft.util.CrudeIncrementalIntIdentityHashMap;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Rotation;
import net.minecraft.util.registry.Registry;

public class DataSerializers {
    private static final CrudeIncrementalIntIdentityHashMap<DataSerializer<?>> SERIALIZERS = new CrudeIncrementalIntIdentityHashMap<>(16);
    public static final DataSerializer<Byte> BYTE = new DataSerializer<Byte>() {
        public void write(PacketByteBuf packetByteBuf, Byte byte_) {
            packetByteBuf.writeByte(byte_);
        }

        public Byte read(PacketByteBuf packetByteBuf) {
            return packetByteBuf.readByte();
        }

        @Override
        public DataAttribute<Byte> createAttribute(int i) {
            return new DataAttribute<>(i, this);
        }

        public Byte copy(Byte byte_) {
            return byte_;
        }
    };
    public static final DataSerializer<Integer> INTEGER = new DataSerializer<Integer>() {
        public void write(PacketByteBuf packetByteBuf, Integer integer) {
            packetByteBuf.writeVarInt(integer);
        }

        public Integer read(PacketByteBuf packetByteBuf) {
            return packetByteBuf.readVarInt();
        }

        @Override
        public DataAttribute<Integer> createAttribute(int i) {
            return new DataAttribute<>(i, this);
        }

        public Integer copy(Integer integer) {
            return integer;
        }
    };
    public static final DataSerializer<Float> FLOAT = new DataSerializer<Float>() {
        public void write(PacketByteBuf packetByteBuf, Float float_) {
            packetByteBuf.writeFloat(float_);
        }

        public Float read(PacketByteBuf packetByteBuf) {
            return packetByteBuf.readFloat();
        }

        @Override
        public DataAttribute<Float> createAttribute(int i) {
            return new DataAttribute<>(i, this);
        }

        public Float copy(Float float_) {
            return float_;
        }
    };
    public static final DataSerializer<String> STRING = new DataSerializer<String>() {
        public void write(PacketByteBuf packetByteBuf, String string) {
            packetByteBuf.writeString(string);
        }

        public String read(PacketByteBuf packetByteBuf) {
            return packetByteBuf.readString(32767);
        }

        @Override
        public DataAttribute<String> createAttribute(int i) {
            return new DataAttribute<>(i, this);
        }

        public String copy(String string) {
            return string;
        }
    };
    public static final DataSerializer<Text> TEXT = new DataSerializer<Text>() {
        public void write(PacketByteBuf packetByteBuf, Text text) {
            packetByteBuf.writeText(text);
        }

        public Text read(PacketByteBuf packetByteBuf) {
            return packetByteBuf.readText();
        }

        @Override
        public DataAttribute<Text> createAttribute(int i) {
            return new DataAttribute<>(i, this);
        }

        public Text copy(Text text) {
            return text.deepCopy();
        }
    };
    public static final DataSerializer<Optional<Text>> OPTIONAL_TEXT_SERIALIZER = new DataSerializer<Optional<Text>>() {
        public void write(PacketByteBuf packetByteBuf, Optional<Text> optional) {
            if (optional.isPresent()) {
                packetByteBuf.writeBoolean(true);
                packetByteBuf.writeText(optional.get());
            } else {
                packetByteBuf.writeBoolean(false);
            }
        }

        public Optional<Text> read(PacketByteBuf packetByteBuf) {
            return packetByteBuf.readBoolean() ? Optional.of(packetByteBuf.readText()) : Optional.empty();
        }

        @Override
        public DataAttribute<Optional<Text>> createAttribute(int i) {
            return new DataAttribute<>(i, this);
        }

        public Optional<Text> copy(Optional<Text> optional) {
            return optional.isPresent() ? Optional.of(optional.get().deepCopy()) : Optional.empty();
        }
    };
    public static final DataSerializer<ItemStack> ITEM_STACK = new DataSerializer<ItemStack>() {
        public void write(PacketByteBuf packetByteBuf, ItemStack itemStack) {
            packetByteBuf.writeItem(itemStack);
        }

        public ItemStack read(PacketByteBuf packetByteBuf) {
            return packetByteBuf.readItem();
        }

        @Override
        public DataAttribute<ItemStack> createAttribute(int i) {
            return new DataAttribute<>(i, this);
        }

        public ItemStack copy(ItemStack itemStack) {
            return itemStack.copy();
        }
    };
    public static final DataSerializer<Optional<BlockState>> OPTIONAL_BLOCK_STATE = new DataSerializer<Optional<BlockState>>() {
        public void write(PacketByteBuf packetByteBuf, Optional<BlockState> optional) {
            if (optional.isPresent()) {
                packetByteBuf.writeVarInt(Block.serialize(optional.get()));
            } else {
                packetByteBuf.writeVarInt(0);
            }
        }

        public Optional<BlockState> read(PacketByteBuf packetByteBuf) {
            int i = packetByteBuf.readVarInt();
            return i == 0 ? Optional.empty() : Optional.of(Block.deserialize(i));
        }

        @Override
        public DataAttribute<Optional<BlockState>> createAttribute(int i) {
            return new DataAttribute<>(i, this);
        }

        public Optional<BlockState> copy(Optional<BlockState> optional) {
            return optional;
        }
    };
    public static final DataSerializer<Boolean> BOOLEAN = new DataSerializer<Boolean>() {
        public void write(PacketByteBuf packetByteBuf, Boolean boolean_) {
            packetByteBuf.writeBoolean(boolean_);
        }

        public Boolean read(PacketByteBuf packetByteBuf) {
            return packetByteBuf.readBoolean();
        }

        @Override
        public DataAttribute<Boolean> createAttribute(int i) {
            return new DataAttribute<>(i, this);
        }

        public Boolean copy(Boolean boolean_) {
            return boolean_;
        }
    };
    public static final DataSerializer<ParticleOptions> PARTICLE_OPTIONS_SERIALIZER = new DataSerializer<ParticleOptions>() {
        public void write(PacketByteBuf packetByteBuf, ParticleOptions particleOptions) {
            packetByteBuf.writeVarInt(Registry.PARTICLE_TYPE.getId((ParticleType<? extends ParticleOptions>)particleOptions.getType()));
            particleOptions.write(packetByteBuf);
        }

        public ParticleOptions read(PacketByteBuf packetByteBuf) {
            return this.m_18070134(packetByteBuf, Registry.PARTICLE_TYPE.get(packetByteBuf.readVarInt()));
        }

        private <T extends ParticleOptions> T m_18070134(PacketByteBuf packetByteBuf, ParticleType<T> particleType) {
            return particleType.getDeserializer().fromPacket(particleType, packetByteBuf);
        }

        @Override
        public DataAttribute<ParticleOptions> createAttribute(int i) {
            return new DataAttribute<>(i, this);
        }

        public ParticleOptions copy(ParticleOptions particleOptions) {
            return particleOptions;
        }
    };
    public static final DataSerializer<Rotation> ROTATION = new DataSerializer<Rotation>() {
        public void write(PacketByteBuf packetByteBuf, Rotation rotation) {
            packetByteBuf.writeFloat(rotation.getPitch());
            packetByteBuf.writeFloat(rotation.getYaw());
            packetByteBuf.writeFloat(rotation.getRoll());
        }

        public Rotation read(PacketByteBuf packetByteBuf) {
            return new Rotation(packetByteBuf.readFloat(), packetByteBuf.readFloat(), packetByteBuf.readFloat());
        }

        @Override
        public DataAttribute<Rotation> createAttribute(int i) {
            return new DataAttribute<>(i, this);
        }

        public Rotation copy(Rotation rotation) {
            return rotation;
        }
    };
    public static final DataSerializer<BlockPos> BLOCK_POS = new DataSerializer<BlockPos>() {
        public void write(PacketByteBuf packetByteBuf, BlockPos blockPos) {
            packetByteBuf.writeBlockPos(blockPos);
        }

        public BlockPos read(PacketByteBuf packetByteBuf) {
            return packetByteBuf.readBlockPos();
        }

        @Override
        public DataAttribute<BlockPos> createAttribute(int i) {
            return new DataAttribute<>(i, this);
        }

        public BlockPos copy(BlockPos blockPos) {
            return blockPos;
        }
    };
    public static final DataSerializer<Optional<BlockPos>> OPTIONAL_BLOCK_POS = new DataSerializer<Optional<BlockPos>>() {
        public void write(PacketByteBuf packetByteBuf, Optional<BlockPos> optional) {
            packetByteBuf.writeBoolean(optional.isPresent());
            if (optional.isPresent()) {
                packetByteBuf.writeBlockPos(optional.get());
            }
        }

        public Optional<BlockPos> read(PacketByteBuf packetByteBuf) {
            return !packetByteBuf.readBoolean() ? Optional.empty() : Optional.of(packetByteBuf.readBlockPos());
        }

        @Override
        public DataAttribute<Optional<BlockPos>> createAttribute(int i) {
            return new DataAttribute<>(i, this);
        }

        public Optional<BlockPos> copy(Optional<BlockPos> optional) {
            return optional;
        }
    };
    public static final DataSerializer<Direction> DIRECTION = new DataSerializer<Direction>() {
        public void write(PacketByteBuf packetByteBuf, Direction direction) {
            packetByteBuf.writeEnum(direction);
        }

        public Direction read(PacketByteBuf packetByteBuf) {
            return packetByteBuf.readEnum(Direction.class);
        }

        @Override
        public DataAttribute<Direction> createAttribute(int i) {
            return new DataAttribute<>(i, this);
        }

        public Direction copy(Direction direction) {
            return direction;
        }
    };
    public static final DataSerializer<Optional<UUID>> UUID = new DataSerializer<Optional<UUID>>() {
        public void write(PacketByteBuf packetByteBuf, Optional<UUID> optional) {
            packetByteBuf.writeBoolean(optional.isPresent());
            if (optional.isPresent()) {
                packetByteBuf.writeUuid(optional.get());
            }
        }

        public Optional<UUID> read(PacketByteBuf packetByteBuf) {
            return !packetByteBuf.readBoolean() ? Optional.empty() : Optional.of(packetByteBuf.readUuid());
        }

        @Override
        public DataAttribute<Optional<UUID>> createAttribute(int i) {
            return new DataAttribute<>(i, this);
        }

        public Optional<UUID> copy(Optional<UUID> optional) {
            return optional;
        }
    };
    public static final DataSerializer<NbtCompound> NBT_COMPOUND = new DataSerializer<NbtCompound>() {
        public void write(PacketByteBuf packetByteBuf, NbtCompound nbtCompound) {
            packetByteBuf.writeNbtCompound(nbtCompound);
        }

        public NbtCompound read(PacketByteBuf packetByteBuf) {
            return packetByteBuf.readNbtCompound();
        }

        @Override
        public DataAttribute<NbtCompound> createAttribute(int i) {
            return new DataAttribute<>(i, this);
        }

        public NbtCompound copy(NbtCompound nbtCompound) {
            return nbtCompound.copy();
        }
    };
    public static final DataSerializer<C_56505508> f_86631518 = new DataSerializer<C_56505508>() {
        public void write(PacketByteBuf packetByteBuf, C_56505508 c_56505508) {
            packetByteBuf.writeVarInt(Registry.f_64742964.getId(c_56505508.m_46248067()));
            packetByteBuf.writeVarInt(Registry.f_54084131.getId(c_56505508.m_90064816()));
            packetByteBuf.writeVarInt(c_56505508.m_10860073());
        }

        public C_56505508 read(PacketByteBuf packetByteBuf) {
            return new C_56505508(
                Registry.f_64742964.get(packetByteBuf.readVarInt()), Registry.f_54084131.get(packetByteBuf.readVarInt()), packetByteBuf.readVarInt()
            );
        }

        @Override
        public DataAttribute<C_56505508> createAttribute(int i) {
            return new DataAttribute<>(i, this);
        }

        public C_56505508 copy(C_56505508 c_56505508) {
            return c_56505508;
        }
    };
    public static final DataSerializer<OptionalInt> f_81145490 = new DataSerializer<OptionalInt>() {
        public void write(PacketByteBuf packetByteBuf, OptionalInt optionalInt) {
            packetByteBuf.writeVarInt(optionalInt.orElse(-1) + 1);
        }

        public OptionalInt read(PacketByteBuf packetByteBuf) {
            int i = packetByteBuf.readVarInt();
            return i == 0 ? OptionalInt.empty() : OptionalInt.of(i - 1);
        }

        @Override
        public DataAttribute<OptionalInt> createAttribute(int i) {
            return new DataAttribute<>(i, this);
        }

        public OptionalInt copy(OptionalInt optionalInt) {
            return optionalInt;
        }
    };

    public static void register(DataSerializer<?> dataSerializer) {
        SERIALIZERS.add(dataSerializer);
    }

    @Nullable
    public static DataSerializer<?> get(int i) {
        return SERIALIZERS.get(i);
    }

    public static int getId(DataSerializer<?> dataSerializer) {
        return SERIALIZERS.getId(dataSerializer);
    }

    static {
        register(BYTE);
        register(INTEGER);
        register(FLOAT);
        register(STRING);
        register(TEXT);
        register(OPTIONAL_TEXT_SERIALIZER);
        register(ITEM_STACK);
        register(BOOLEAN);
        register(ROTATION);
        register(BLOCK_POS);
        register(OPTIONAL_BLOCK_POS);
        register(DIRECTION);
        register(UUID);
        register(OPTIONAL_BLOCK_STATE);
        register(NBT_COMPOUND);
        register(PARTICLE_OPTIONS_SERIALIZER);
        register(f_86631518);
        register(f_81145490);
    }
}

