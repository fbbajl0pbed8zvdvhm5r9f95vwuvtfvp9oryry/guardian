package net.minecraft.network;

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
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.c2s.HelloC2SPacket;
import net.minecraft.network.packet.c2s.login.LoginKeyC2SPacket;
import net.minecraft.network.packet.c2s.play.ButtonClickC2SPacket;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.network.packet.c2s.play.CreativeInventoryActionC2SPacket;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerLookC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerPositionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerPositionLookC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.s2c.EmptyS2CPacket;
import net.minecraft.network.packet.s2c.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.class_665;
import net.minecraft.network.packet.s2c.login.LoginHelloS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockBreakingProgressS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockEventS2CPacket;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.ChatSuggestionS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkBlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.CloseHandledScreenS2CPacket;
import net.minecraft.network.packet.s2c.play.DestroyEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.DisconnectS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAttachS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAttributesS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityChangeHeadYawS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityEquipmentUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityPositionChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityTrackerUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.ExperienceOrbSpawnS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.GameStateChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.HealthUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryS2CPacket;
import net.minecraft.network.packet.s2c.play.ItemCollectS2CPacket;
import net.minecraft.network.packet.s2c.play.KeepAliveS2CPacket;
import net.minecraft.network.packet.s2c.play.MapUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.OpenScreenS2CPacket;
import net.minecraft.network.packet.s2c.play.PaintingSpawnS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerAbilitiesS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerSpawnPositionChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerSpawnS2CPacket;
import net.minecraft.network.packet.s2c.play.RemoveEntityStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardDisplayS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardObjectiveUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardPlayerUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerPropertyUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.SignUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.StatisticsS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldEventS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.class_687;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.PacketData;
import net.minecraft.util.collection.IntObjectStorage;
import net.minecraft.util.logging.LogManager;

public abstract class Packet {
    public static IntObjectStorage ID_TO_CLASS = new IntObjectStorage();
    private static Map CLASS_TO_ID = new HashMap();
    private static Set clientPacketIds = new HashSet();
    private static Set serverPacketIds = new HashSet();
    protected LogManager logger;
    public final long startTime = MinecraftServer.getTimeMillis();
    public static long totalPacketsReceived;
    public static long totalBytesReceived;
    public static long totalPacketsSent;
    public static long totalBytesSent;
    public boolean affectsWorld;

    static void addPacketType(int var0, boolean var1, boolean var2, Class var3) {
        if (ID_TO_CLASS.hasEntry(var0)) {
            throw new IllegalArgumentException("Duplicate packet id:" + var0);
        }

        if (CLASS_TO_ID.containsKey(var3)) {
            throw new IllegalArgumentException("Duplicate packet class:" + var3);
        }

        ID_TO_CLASS.set(var0, var3);
        CLASS_TO_ID.put(var3, var0);
        if (var1) {
            clientPacketIds.add(var0);
        }

        if (var2) {
            serverPacketIds.add(var0);
        }
    }

    public static Packet create(LogManager var0, int var1) {
        try {
            Class var2 = (Class)ID_TO_CLASS.get(var1);
            return var2 == null ? null : (Packet)var2.newInstance();
        } catch (Exception var3) {
            var3.printStackTrace();
            var0.severe("Skipping packet with id " + var1);
            return null;
        }
    }

    public static void writeBytes(DataOutput var0, byte[] var1) {
        var0.writeShort(var1.length);
        var0.write(var1);
    }

    public static byte[] readBytes(DataInput var0) {
        short var1 = var0.readShort();
        if (var1 < 0) {
            throw new IOException("Key was smaller than nothing!  Weird key!");
        }

        byte[] var2 = new byte[var1];
        var0.readFully(var2);
        return var2;
    }

    public final int getPacketId() {
        return (Integer)CLASS_TO_ID.get(this.getClass());
    }

    public static Packet readPacket(LogManager var0, DataInput var1, boolean var2, Socket var3) {
        int var4 = 0;
        Packet var5 = null;
        int var6 = var3.getSoTimeout();

        try {
            var4 = var1.readUnsignedByte();
            if (var2 && !serverPacketIds.contains(var4) || !var2 && !clientPacketIds.contains(var4)) {
                throw new IOException("Bad packet id " + var4);
            }

            var5 = create(var0, var4);
            if (var5 == null) {
                throw new IOException("Bad packet id " + var4);
            }

            var5.logger = var0;
            if (var5 instanceof EmptyS2CPacket) {
                var3.setSoTimeout(1500);
            }

            var5.read(var1);
            totalPacketsReceived++;
            totalBytesReceived = totalBytesReceived + var5.getSize();
        } catch (EOFException var8) {
            var0.severe("Reached end of stream for " + var3.getInetAddress());
            return null;
        }

        PacketData.registerData(var4, var5.getSize());
        totalPacketsReceived++;
        totalBytesReceived = totalBytesReceived + var5.getSize();
        var3.setSoTimeout(var6);
        return var5;
    }

    public static void writePacket(Packet var0, DataOutput var1) {
        var1.write(var0.getPacketId());
        var0.write(var1);
        totalPacketsSent++;
        totalBytesSent = totalBytesSent + var0.getSize();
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

    public abstract void read(DataInput input);

    public abstract void write(DataOutput output);

    public abstract void apply(PacketListener listener);

    /**
     * The size of this packet, in bytes.
     */
    public abstract int getSize();

    public boolean targetsEntity() {
        return false;
    }

    /**
     * Returns if this packet is the same type as the one passed in and if they both target the same entity.
     */
    public boolean targetsSameEntity(Packet var1) {
        return false;
    }

    public boolean canApplyAsync() {
        return false;
    }

    @Override
    public String toString() {
        return this.getClass().getSimpleName();
    }

    public static ItemStack readStack(DataInput var0) {
        ItemStack var1 = null;
        short var2 = var0.readShort();
        if (var2 >= 0) {
            byte var3 = var0.readByte();
            short var4 = var0.readShort();
            var1 = new ItemStack(var2, var3, var4);
            var1.nbt = readNbt(var0);
        }

        return var1;
    }

    public static void writeStack(ItemStack var0, DataOutput var1) {
        if (var0 == null) {
            var1.writeShort(-1);
        } else {
            var1.writeShort(var0.id);
            var1.writeByte(var0.count);
            var1.writeShort(var0.getData());
            NbtCompound var2 = null;
            if (var0.getItem().isDamageable() || var0.getItem().shouldSyncNbtToClient()) {
                var2 = var0.nbt;
            }

            writeNbt(var2, var1);
        }
    }

    public static NbtCompound readNbt(DataInput var0) {
        short var1 = var0.readShort();
        if (var1 < 0) {
            return null;
        }

        byte[] var2 = new byte[var1];
        var0.readFully(var2);
        return NbtIo.readCompressed(var2);
    }

    protected static void writeNbt(NbtCompound var0, DataOutput var1) {
        if (var0 == null) {
            var1.writeShort(-1);
        } else {
            byte[] var2 = NbtIo.writeCompressed(var0);
            var1.writeShort((short)var2.length);
            var1.write(var2);
        }
    }

    static {
        addPacketType(0, true, true, KeepAliveS2CPacket.class);
        addPacketType(1, true, true, GameJoinS2CPacket.class);
        addPacketType(2, false, true, HelloC2SPacket.class);
        addPacketType(3, true, true, ChatMessageS2CPacket.class);
        addPacketType(4, true, false, WorldTimeUpdateS2CPacket.class);
        addPacketType(5, true, false, EntityEquipmentUpdateS2CPacket.class);
        addPacketType(6, true, false, PlayerSpawnPositionChangeS2CPacket.class);
        addPacketType(7, false, true, PlayerInteractEntityC2SPacket.class);
        addPacketType(8, true, false, HealthUpdateS2CPacket.class);
        addPacketType(9, true, true, PlayerRespawnS2CPacket.class);
        addPacketType(10, true, true, PlayerMoveC2SPacket.class);
        addPacketType(11, true, true, PlayerPositionC2SPacket.class);
        addPacketType(12, true, true, PlayerLookC2SPacket.class);
        addPacketType(13, true, true, PlayerPositionLookC2SPacket.class);
        addPacketType(14, false, true, PlayerActionC2SPacket.class);
        addPacketType(15, false, true, PlayerInteractBlockC2SPacket.class);
        addPacketType(16, true, true, UpdateSelectedSlotC2SPacket.class);
        addPacketType(17, true, false, class_665.class);
        addPacketType(18, true, true, class_645.class);
        addPacketType(19, false, true, ClientCommandC2SPacket.class);
        addPacketType(20, true, false, PlayerSpawnS2CPacket.class);
        addPacketType(22, true, false, ItemCollectS2CPacket.class);
        addPacketType(23, true, false, EntitySpawnS2CPacket.class);
        addPacketType(24, true, false, class_642.class);
        addPacketType(25, true, false, PaintingSpawnS2CPacket.class);
        addPacketType(26, true, false, ExperienceOrbSpawnS2CPacket.class);
        addPacketType(27, false, true, class_1689.class);
        addPacketType(28, true, false, EntityVelocityChangeS2CPacket.class);
        addPacketType(29, true, false, DestroyEntityS2CPacket.class);
        addPacketType(30, true, false, class_691.class);
        addPacketType(31, true, false, class_692.class);
        addPacketType(32, true, false, class_694.class);
        addPacketType(33, true, false, class_693.class);
        addPacketType(34, true, false, EntityPositionChangeS2CPacket.class);
        addPacketType(35, true, false, EntityChangeHeadYawS2CPacket.class);
        addPacketType(38, true, false, EntityStatusS2CPacket.class);
        addPacketType(39, true, false, EntityAttachS2CPacket.class);
        addPacketType(40, true, false, EntityTrackerUpdateS2CPacket.class);
        addPacketType(41, true, false, EntityStatusEffectS2CPacket.class);
        addPacketType(42, true, false, RemoveEntityStatusEffectS2CPacket.class);
        addPacketType(43, true, false, class_716.class);
        addPacketType(44, true, false, EntityAttributesS2CPacket.class);
        addPacketType(51, true, false, ChunkUpdateS2CPacket.class);
        addPacketType(52, true, false, ChunkBlockUpdateS2CPacket.class);
        addPacketType(53, true, false, BlockUpdateS2CPacket.class);
        addPacketType(54, true, false, BlockEventS2CPacket.class);
        addPacketType(55, true, false, BlockBreakingProgressS2CPacket.class);
        addPacketType(56, true, false, class_687.class);
        addPacketType(60, true, false, ExplosionS2CPacket.class);
        addPacketType(61, true, false, WorldEventS2CPacket.class);
        addPacketType(62, true, false, PlaySoundS2CPacket.class);
        addPacketType(63, true, false, class_1536.class);
        addPacketType(70, true, false, GameStateChangeS2CPacket.class);
        addPacketType(71, true, false, class_640.class);
        addPacketType(100, true, false, OpenScreenS2CPacket.class);
        addPacketType(101, true, true, CloseHandledScreenS2CPacket.class);
        addPacketType(102, false, true, ClickSlotC2SPacket.class);
        addPacketType(103, true, false, ScreenHandlerSlotUpdateS2CPacket.class);
        addPacketType(104, true, false, InventoryS2CPacket.class);
        addPacketType(105, true, false, ScreenHandlerPropertyUpdateS2CPacket.class);
        addPacketType(106, true, true, class_654.class);
        addPacketType(107, true, true, CreativeInventoryActionC2SPacket.class);
        addPacketType(108, false, true, ButtonClickC2SPacket.class);
        addPacketType(130, true, true, SignUpdateS2CPacket.class);
        addPacketType(131, true, false, MapUpdateS2CPacket.class);
        addPacketType(132, true, false, BlockEntityUpdateS2CPacket.class);
        addPacketType(200, true, false, StatisticsS2CPacket.class);
        addPacketType(201, true, false, PlayerListS2CPacket.class);
        addPacketType(202, true, true, PlayerAbilitiesS2CPacket.class);
        addPacketType(203, true, true, ChatSuggestionS2CPacket.class);
        addPacketType(204, false, true, class_651.class);
        addPacketType(205, false, true, ClientStatusC2SPacket.class);
        addPacketType(206, true, false, ScoreboardObjectiveUpdateS2CPacket.class);
        addPacketType(207, true, false, ScoreboardPlayerUpdateS2CPacket.class);
        addPacketType(208, true, false, ScoreboardDisplayS2CPacket.class);
        addPacketType(209, true, false, class_1539.class);
        addPacketType(250, true, true, CustomPayloadC2SPacket.class);
        addPacketType(252, true, true, LoginKeyC2SPacket.class);
        addPacketType(253, true, false, LoginHelloS2CPacket.class);
        addPacketType(254, false, true, EmptyS2CPacket.class);
        addPacketType(255, true, true, DisconnectS2CPacket.class);
    }
}

