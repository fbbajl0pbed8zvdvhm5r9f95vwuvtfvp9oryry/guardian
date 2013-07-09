package net.minecraft.network.packet;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.EOFException;
import java.io.IOException;
import java.net.Socket;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.PacketHandler;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Int2ObjectHashMap;
import net.minecraft.util.Logger;

public abstract class Packet {
    public static Int2ObjectHashMap ID_TO_TYPE = new Int2ObjectHashMap();
    private static Map TYPE_TO_ID = new HashMap();
    private static Set S2C = new HashSet();
    private static Set C2S = new HashSet();
    protected Logger logger;
    public final long creationTime = MinecraftServer.getTimeMillis();
    public static long deserialized;
    public static long deserializedSize;
    public static long serialized;
    public static long serializedSize;
    public boolean shouldDelay;

    static void register(int var0, boolean var1, boolean var2, Class var3) {
        if (ID_TO_TYPE.containsKey(var0)) {
            throw new IllegalArgumentException("Duplicate packet id:" + var0);
        }

        if (TYPE_TO_ID.containsKey(var3)) {
            throw new IllegalArgumentException("Duplicate packet class:" + var3);
        }

        ID_TO_TYPE.put(var0, var3);
        TYPE_TO_ID.put(var3, var0);
        if (var1) {
            S2C.add(var0);
        }

        if (var2) {
            C2S.add(var0);
        }
    }

    public static Packet create(Logger var0, int var1) {
        try {
            Class var2 = (Class)ID_TO_TYPE.get(var1);
            return var2 == null ? null : (Packet)var2.newInstance();
        } catch (Exception var3) {
            var3.printStackTrace();
            var0.severe("Skipping packet with id " + var1);
            return null;
        }
    }

    public static void writeData(DataOutput var0, byte[] var1) {
        var0.writeShort(var1.length);
        var0.write(var1);
    }

    public static byte[] readData(DataInput var0) {
        short var1 = var0.readShort();
        if (var1 < 0) {
            throw new IOException("Key was smaller than nothing!  Weird key!");
        }

        byte[] var2 = new byte[var1];
        var0.readFully(var2);
        return var2;
    }

    public final int getId() {
        return (Integer)TYPE_TO_ID.get(this.getClass());
    }

    public static Packet deserialize(Logger var0, DataInput var1, boolean var2, Socket var3) {
        int var4 = 0;
        Packet var5 = null;
        int var6 = var3.getSoTimeout();

        try {
            var4 = var1.readUnsignedByte();
            if (var2 && !C2S.contains(var4) || !var2 && !S2C.contains(var4)) {
                throw new IOException("Bad packet id " + var4);
            }

            var5 = create(var0, var4);
            if (var5 == null) {
                throw new IOException("Bad packet id " + var4);
            }

            var5.logger = var0;
            if (var5 instanceof PingHostPacket) {
                var3.setSoTimeout(1500);
            }

            var5.read(var1);
            deserialized++;
            deserializedSize = deserializedSize + var5.getSize();
        } catch (EOFException var8) {
            var0.severe("Reached end of stream for " + var3.getInetAddress());
            return null;
        }

        PacketTracker.update(var4, var5.getSize());
        deserialized++;
        deserializedSize = deserializedSize + var5.getSize();
        var3.setSoTimeout(var6);
        return var5;
    }

    public static void serialize(Packet var0, DataOutput var1) {
        var1.write(var0.getId());
        var0.write(var1);
        serialized++;
        serializedSize = serializedSize + var0.getSize();
    }

    public static void writeString(String var0, DataOutput var1) {
        if (var0.length() > 32767) {
            throw new IOException("String too big");
        }

        var1.writeShort(var0.length());
        var1.writeChars(var0);
    }

    public static String readString(DataInput var0, int var1) {
        short var2 = var0.readShort();
        if (var2 > var1) {
            throw new IOException("Received string length longer than maximum allowed (" + var2 + " > " + var1 + ")");
        }

        if (var2 < 0) {
            throw new IOException("Received string length is less than zero! Weird string!");
        }

        StringBuilder var3 = new StringBuilder();

        for (int var4 = 0; var4 < var2; var4++) {
            var3.append(var0.readChar());
        }

        return var3.toString();
    }

    public abstract void read(DataInput dataInput);

    public abstract void write(DataOutput dataOutput);

    public abstract void handle(PacketHandler packetHandler);

    public abstract int getSize();

    public boolean checkForDuplicates() {
        return false;
    }

    public boolean is(Packet var1) {
        return false;
    }

    public boolean canBeHandledOffMainThread() {
        return false;
    }

    @Override
    public String toString() {
        return this.getClass().getSimpleName();
    }

    public static ItemStack readItem(DataInput var0) {
        ItemStack var1 = null;
        short var2 = var0.readShort();
        if (var2 >= 0) {
            byte var3 = var0.readByte();
            short var4 = var0.readShort();
            var1 = new ItemStack(var2, var3, var4);
            var1.nbt = readCompound(var0);
        }

        return var1;
    }

    public static void writeItem(ItemStack var0, DataOutput var1) {
        if (var0 == null) {
            var1.writeShort(-1);
        } else {
            var1.writeShort(var0.id);
            var1.writeByte(var0.size);
            var1.writeShort(var0.getMetadata());
            NbtCompound var2 = null;
            if (var0.getItem().isDamageable() || var0.getItem().shouldSyncNbt()) {
                var2 = var0.nbt;
            }

            writeCompound(var2, var1);
        }
    }

    public static NbtCompound readCompound(DataInput var0) {
        short var1 = var0.readShort();
        if (var1 < 0) {
            return null;
        }

        byte[] var2 = new byte[var1];
        var0.readFully(var2);
        return NbtIo.read(var2);
    }

    protected static void writeCompound(NbtCompound var0, DataOutput var1) {
        if (var0 == null) {
            var1.writeShort(-1);
        } else {
            byte[] var2 = NbtIo.write(var0);
            var1.writeShort((short)var2.length);
            var1.write(var2);
        }
    }

    static {
        register(0, true, true, KeepAlivePacket.class);
        register(1, true, true, LoginPacket.class);
        register(2, false, true, HandshakePacket.class);
        register(3, true, true, ChatMessagePacket.class);
        register(4, true, false, WorldTimePacket.class);
        register(5, true, false, EntityEquipmentPacket.class);
        register(6, true, false, SpawnPointPacket.class);
        register(7, false, true, PlayerInteractEntityPacket.class);
        register(8, true, false, PlayerHealthPacket.class);
        register(9, true, true, PlayerRespawnPacket.class);
        register(10, true, true, PlayerMovePacket.class);
        register(11, true, true, PlayerMovePacket__Position.class);
        register(12, true, true, PlayerMovePacket__Angles.class);
        register(13, true, true, PlayerMovePacket__PositionAndAngles.class);
        register(14, false, true, PlayerHandActionPacket.class);
        register(15, false, true, PlayerUsePacket.class);
        register(16, true, true, SelectSlotPacket.class);
        register(17, true, false, PlayerSleepPacket.class);
        register(18, true, true, EntityAnimationPacket.class);
        register(19, false, true, PlayerMovementActionPacket.class);
        register(20, true, false, AddPlayerPacket.class);
        register(22, true, false, EntityPickupPacket.class);
        register(23, true, false, AddEntityPacket.class);
        register(24, true, false, AddMobPacket.class);
        register(25, true, false, AddPaintingPacket.class);
        register(26, true, false, AddExperienceOrbPacket.class);
        register(27, false, true, PlayerInputPacket.class);
        register(28, true, false, EntityVelocityPacket.class);
        register(29, true, false, RemoveEntitiesPacket.class);
        register(30, true, false, EntityMovePacket.class);
        register(31, true, false, EntityMovePacket__Position.class);
        register(32, true, false, EntityMovePacket__Angles.class);
        register(33, true, false, EntityMovePacket__PositionAndAngles.class);
        register(34, true, false, EntityTeleportPacket.class);
        register(35, true, false, EntityHeadAnglesPacket.class);
        register(38, true, false, EntityEventPacket.class);
        register(39, true, false, AttachEntityPacket.class);
        register(40, true, false, EntityDataPacket.class);
        register(41, true, false, EntityStatusEffectPacket.class);
        register(42, true, false, EntityRemoveStatusEffectPacket.class);
        register(43, true, false, PlayerXpPacket.class);
        register(44, true, false, EntityAttributesPacket.class);
        register(51, true, false, WorldChunkPacket.class);
        register(52, true, false, BlocksUpdatePacket.class);
        register(53, true, false, BlockUpdatePacket.class);
        register(54, true, false, BlockEventPacket.class);
        register(55, true, false, BlockMiningProgressPacket.class);
        register(56, true, false, WorldChunksPacket.class);
        register(60, true, false, ExplosionPacket.class);
        register(61, true, false, WorldEventPacket.class);
        register(62, true, false, SoundEventPacket.class);
        register(63, true, false, ParticlePacket.class);
        register(70, true, false, GameEventPacket.class);
        register(71, true, false, AddGlobalEntityPacket.class);
        register(100, true, false, OpenInventoryMenuPacket.class);
        register(101, true, true, CloseInventoryMenuPacket.class);
        register(102, false, true, InventoryMenuClickSlotPacket.class);
        register(103, true, false, InventoryMenuSlotContentPacket.class);
        register(104, true, false, InventoryMenuContentPacket.class);
        register(105, true, false, InventoryMenuDataPacket.class);
        register(106, true, true, InventoryMenuConfirmPacket.class);
        register(107, true, true, CreativeMenuSlotPacket.class);
        register(108, false, true, MenuClickButtonPacket.class);
        register(130, true, true, SignUpdatePacket.class);
        register(131, true, false, MapDataPacket.class);
        register(132, true, false, BlockEntityUpdatePacket.class);
        register(133, true, false, OpenSignEditorPacket.class);
        register(200, true, false, StatPacket.class);
        register(201, true, false, PlayerInfoPacket.class);
        register(202, true, true, PlayerAbilitiesPacket.class);
        register(203, true, true, CommandSuggestionsPacket.class);
        register(204, false, true, ClientSettingsPacket.class);
        register(205, false, true, ClientStatusPacket.class);
        register(206, true, false, ScoreboardObjectivePacket.class);
        register(207, true, false, ScoreboardScorePacket.class);
        register(208, true, false, ScoreboardDisplayPacket.class);
        register(209, true, false, TeamPacket.class);
        register(250, true, true, CustomPayloadPacket.class);
        register(252, true, true, ClientReplyPacket.class);
        register(253, true, false, KeyPacket.class);
        register(254, false, true, PingHostPacket.class);
        register(255, true, true, DisconnectPacket.class);
    }
}

