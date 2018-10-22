package net.minecraft.item.map;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.class_3082;
import net.minecraft.class_4066;
import net.minecraft.class_4067;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.Packet;
import net.minecraft.network.packet.s2c.play.MapUpdateS2CPacket;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.IWorld;
import net.minecraft.world.PersistentState;
import net.minecraft.world.dimension.DimensionType;

public class MapState extends PersistentState {
    public int xCenter;
    public int zCenter;
    public DimensionType field_19747;
    public boolean trackingPosition;
    public boolean field_15238;
    public byte scale;
    public byte[] colors = new byte[16384];
    public List<MapState.PlayerUpdateTracker> updateTrackers = Lists.newArrayList();
    private final Map<PlayerEntity, MapState.PlayerUpdateTracker> updateTrackersByPlayer = Maps.newHashMap();
    private final Map<String, class_4066> field_19748 = Maps.newHashMap();
    public Map<String, class_3082> icons = Maps.newLinkedHashMap();
    private final Map<String, class_4067> field_19749 = Maps.newHashMap();

    public MapState(String string) {
        super(string);
    }

    public void method_17931(int i, int j, int k, boolean bl, boolean bl2, DimensionType dimensionType) {
        this.scale = (byte)k;
        this.method_9308(i, j, this.scale);
        this.field_19747 = dimensionType;
        this.trackingPosition = bl;
        this.field_15238 = bl2;
        this.markDirty();
    }

    public void method_9308(double x, double z, int scale) {
        int i = 128 * (1 << scale);
        int j = MathHelper.floor((x + 64.0) / i);
        int k = MathHelper.floor((z + 64.0) / i);
        this.xCenter = j * i + i / 2 - 64;
        this.zCenter = k * i + i / 2 - 64;
    }

    @Override
    public void fromNbt(NbtCompound nbt) {
        this.field_19747 = DimensionType.method_17195(nbt.getInt("dimension"));
        this.xCenter = nbt.getInt("xCenter");
        this.zCenter = nbt.getInt("zCenter");
        this.scale = (byte)MathHelper.clamp(nbt.getByte("scale"), 0, 4);
        this.trackingPosition = !nbt.contains("trackingPosition", 1) || nbt.getBoolean("trackingPosition");
        this.field_15238 = nbt.getBoolean("unlimitedTracking");
        this.colors = nbt.getByteArray("colors");
        if (this.colors.length != 16384) {
            this.colors = new byte[16384];
        }

        NbtList nbtList = nbt.getList("banners", 10);

        for (int i = 0; i < nbtList.size(); i++) {
            class_4066 lvt4 = class_4066.method_17917(nbtList.getCompound(i));
            this.field_19748.put(lvt4.method_17922(), lvt4);
            this.method_4126(lvt4.method_17919(), null, lvt4.method_17922(), lvt4.method_17915().getX(), lvt4.method_17915().getZ(), 180.0, lvt4.method_17920());
        }

        NbtList nbtList2 = nbt.getList("frames", 10);

        for (int j = 0; j < nbtList2.size(); j++) {
            class_4067 lvt5 = class_4067.method_17926(nbtList2.getCompound(j));
            this.field_19749.put(lvt5.method_17930(), lvt5);
            this.method_4126(
                class_3082.class_3083.FRAME,
                null,
                "frame-" + lvt5.method_17929(),
                lvt5.method_17927().getX(),
                lvt5.method_17927().getZ(),
                lvt5.method_17928(),
                null
            );
        }
    }

    @Override
    public NbtCompound toNbt(NbtCompound nbt) {
        nbt.putInt("dimension", this.field_19747.method_17201());
        nbt.putInt("xCenter", this.xCenter);
        nbt.putInt("zCenter", this.zCenter);
        nbt.putByte("scale", this.scale);
        nbt.putByteArray("colors", this.colors);
        nbt.putBoolean("trackingPosition", this.trackingPosition);
        nbt.putBoolean("unlimitedTracking", this.field_15238);
        NbtList nbtList = new NbtList();

        for (class_4066 lvt4 : this.field_19748.values()) {
            nbtList.add(lvt4.method_17921());
        }

        nbt.put("banners", nbtList);
        NbtList nbtList2 = new NbtList();

        for (class_4067 lvt5 : this.field_19749.values()) {
            nbtList2.add(lvt5.method_17924());
        }

        nbt.put("frames", nbtList2);
        return nbt;
    }

    public void update(PlayerEntity player, ItemStack stack) {
        if (!this.updateTrackersByPlayer.containsKey(player)) {
            MapState.PlayerUpdateTracker playerUpdateTracker = new MapState.PlayerUpdateTracker(player);
            this.updateTrackersByPlayer.put(player, playerUpdateTracker);
            this.updateTrackers.add(playerUpdateTracker);
        }

        if (!player.inventory.contains(stack)) {
            this.icons.remove(player.method_15540().getString());
        }

        for (int i = 0; i < this.updateTrackers.size(); i++) {
            MapState.PlayerUpdateTracker playerUpdateTracker2 = this.updateTrackers.get(i);
            String string = playerUpdateTracker2.player.method_15540().getString();
            if (!playerUpdateTracker2.player.removed && (playerUpdateTracker2.player.inventory.contains(stack) || stack.isInItemFrame())) {
                if (!stack.isInItemFrame() && playerUpdateTracker2.player.field_16696 == this.field_19747 && this.trackingPosition) {
                    this.method_4126(
                        class_3082.class_3083.PLAYER,
                        playerUpdateTracker2.player.world,
                        string,
                        playerUpdateTracker2.player.x,
                        playerUpdateTracker2.player.z,
                        playerUpdateTracker2.player.yaw,
                        null
                    );
                }
            } else {
                this.updateTrackersByPlayer.remove(playerUpdateTracker2.player);
                this.updateTrackers.remove(playerUpdateTracker2);
                this.icons.remove(string);
            }
        }

        if (stack.isInItemFrame() && this.trackingPosition) {
            ItemFrameEntity itemFrameEntity = stack.getItemFrame();
            BlockPos blockPos = itemFrameEntity.getTilePos();
            class_4067 lvt5 = this.field_19749.get(class_4067.method_17925(blockPos));
            if (lvt5 != null && itemFrameEntity.getEntityId() != lvt5.method_17929() && this.field_19749.containsKey(lvt5.method_17930())) {
                this.icons.remove("frame-" + lvt5.method_17929());
            }

            class_4067 lvt6 = new class_4067(blockPos, itemFrameEntity.direction.getHorizontal() * 90, itemFrameEntity.getEntityId());
            this.method_4126(
                class_3082.class_3083.FRAME,
                player.world,
                "frame-" + itemFrameEntity.getEntityId(),
                blockPos.getX(),
                blockPos.getZ(),
                itemFrameEntity.direction.getHorizontal() * 90,
                null
            );
            this.field_19749.put(lvt6.method_17930(), lvt6);
        }

        NbtCompound nbtCompound = stack.getNbt();
        if (nbtCompound != null && nbtCompound.contains("Decorations", 9)) {
            NbtList nbtList = nbtCompound.getList("Decorations", 10);

            for (int j = 0; j < nbtList.size(); j++) {
                NbtCompound nbtCompound2 = nbtList.getCompound(j);
                if (!this.icons.containsKey(nbtCompound2.getString("id"))) {
                    this.method_4126(
                        class_3082.class_3083.method_13826(nbtCompound2.getByte("type")),
                        player.world,
                        nbtCompound2.getString("id"),
                        nbtCompound2.getDouble("x"),
                        nbtCompound2.getDouble("z"),
                        nbtCompound2.getDouble("rot"),
                        null
                    );
                }
            }
        }
    }

    public static void method_13830(ItemStack itemStack, BlockPos blockPos, String string, class_3082.class_3083 enum_) {
        NbtList nbtList;
        if (itemStack.hasNbt() && itemStack.getNbt().contains("Decorations", 9)) {
            nbtList = itemStack.getNbt().getList("Decorations", 10);
        } else {
            nbtList = new NbtList();
            itemStack.addNbt("Decorations", nbtList);
        }

        NbtCompound nbtCompound = new NbtCompound();
        nbtCompound.putByte("type", enum_.method_13825());
        nbtCompound.putString("id", string);
        nbtCompound.putDouble("x", blockPos.getX());
        nbtCompound.putDouble("z", blockPos.getZ());
        nbtCompound.putDouble("rot", 180.0);
        nbtList.add(nbtCompound);
        if (enum_.method_13828()) {
            NbtCompound nbtCompound2 = itemStack.getOrCreateNbtCompound("display");
            nbtCompound2.putInt("MapColor", enum_.method_13829());
        }
    }

    private void method_4126(class_3082.class_3083 enum_, @Nullable IWorld iWorld, String string, double d, double e, double f, @Nullable Text text) {
        int i = 1 << this.scale;
        float g = (float)(d - this.xCenter) / i;
        float h = (float)(e - this.zCenter) / i;
        byte b = (byte)(g * 2.0F + 0.5);
        byte c = (byte)(h * 2.0F + 0.5);
        int j = 63;
        byte k;
        if (g >= -63.0F && h >= -63.0F && g <= 63.0F && h <= 63.0F) {
            f += f < 0.0 ? -8.0 : 8.0;
            k = (byte)(f * 16.0 / 360.0);
            if (this.field_19747 == DimensionType.THE_NETHER && iWorld != null) {
                int l = (int)(iWorld.method_3588().getTimeOfDay() / 10L);
                k = (byte)(l * l * 34187121 + l * 121 >> 15 & 15);
            }
        } else {
            if (enum_ != class_3082.class_3083.PLAYER) {
                this.icons.remove(string);
                return;
            }

            int m = 320;
            if (Math.abs(g) < 320.0F && Math.abs(h) < 320.0F) {
                enum_ = class_3082.class_3083.PLAYER_OFF_MAP;
            } else {
                if (!this.field_15238) {
                    this.icons.remove(string);
                    return;
                }

                enum_ = class_3082.class_3083.PLAYER_OFF_LIMITS;
            }

            k = 0;
            if (g <= -63.0F) {
                b = -128;
            }

            if (h <= -63.0F) {
                c = -128;
            }

            if (g >= 63.0F) {
                b = 127;
            }

            if (h >= 63.0F) {
                c = 127;
            }
        }

        this.icons.put(string, new class_3082(enum_, b, c, k, text));
    }

    @Nullable
    public Packet<?> method_17932(ItemStack itemStack, BlockView blockView, PlayerEntity playerEntity) {
        MapState.PlayerUpdateTracker playerUpdateTracker = this.updateTrackersByPlayer.get(playerEntity);
        return playerUpdateTracker == null ? null : playerUpdateTracker.getPacket(itemStack);
    }

    public void markDirty(int x, int z) {
        this.markDirty();

        for (MapState.PlayerUpdateTracker playerUpdateTracker : this.updateTrackers) {
            playerUpdateTracker.markDirty(x, z);
        }
    }

    public MapState.PlayerUpdateTracker getPlayerSyncData(PlayerEntity player) {
        MapState.PlayerUpdateTracker playerUpdateTracker = this.updateTrackersByPlayer.get(player);
        if (playerUpdateTracker == null) {
            playerUpdateTracker = new MapState.PlayerUpdateTracker(player);
            this.updateTrackersByPlayer.put(player, playerUpdateTracker);
            this.updateTrackers.add(playerUpdateTracker);
        }

        return playerUpdateTracker;
    }

    public void method_17934(IWorld iWorld, BlockPos blockPos) {
        float f = blockPos.getX() + 0.5F;
        float g = blockPos.getZ() + 0.5F;
        int i = 1 << this.scale;
        float h = (f - this.xCenter) / i;
        float j = (g - this.zCenter) / i;
        int k = 63;
        boolean bl = false;
        if (h >= -63.0F && j >= -63.0F && h <= 63.0F && j <= 63.0F) {
            class_4066 lvt10 = class_4066.method_17916(iWorld, blockPos);
            if (lvt10 == null) {
                return;
            }

            boolean bl2 = true;
            if (this.field_19748.containsKey(lvt10.method_17922()) && this.field_19748.get(lvt10.method_17922()).equals(lvt10)) {
                this.field_19748.remove(lvt10.method_17922());
                this.icons.remove(lvt10.method_17922());
                bl2 = false;
                bl = true;
            }

            if (bl2) {
                this.field_19748.put(lvt10.method_17922(), lvt10);
                this.method_4126(lvt10.method_17919(), iWorld, lvt10.method_17922(), f, g, 180.0, lvt10.method_17920());
                bl = true;
            }

            if (bl) {
                this.markDirty();
            }
        }
    }

    public void method_17933(BlockView blockView, int i, int j) {
        Iterator<class_4066> iterator = this.field_19748.values().iterator();

        while (iterator.hasNext()) {
            class_4066 lvt5 = iterator.next();
            if (lvt5.method_17915().getX() == i && lvt5.method_17915().getZ() == j) {
                class_4066 lvt6 = class_4066.method_17916(blockView, lvt5.method_17915());
                if (!lvt5.equals(lvt6)) {
                    iterator.remove();
                    this.icons.remove(lvt5.method_17922());
                }
            }
        }
    }

    public void method_17935(BlockPos blockPos, int i) {
        this.icons.remove("frame-" + i);
        this.field_19749.remove(class_4067.method_17925(blockPos));
    }

    public class PlayerUpdateTracker {
        public final PlayerEntity player;
        private boolean dirty = true;
        private int startX;
        private int startZ;
        private int endX = 127;
        private int endZ = 127;
        private int emptyPacketsRequested;
        public int field_4983;

        public PlayerUpdateTracker(PlayerEntity playerEntity) {
            this.player = playerEntity;
        }

        @Nullable
        public Packet<?> getPacket(ItemStack stack) {
            if (this.dirty) {
                this.dirty = false;
                return new MapUpdateS2CPacket(
                    FilledMapItem.method_16117(stack),
                    MapState.this.scale,
                    MapState.this.trackingPosition,
                    MapState.this.icons.values(),
                    MapState.this.colors,
                    this.startX,
                    this.startZ,
                    this.endX + 1 - this.startX,
                    this.endZ + 1 - this.startZ
                );
            } else {
                return this.emptyPacketsRequested++ % 5 == 0
                    ? new MapUpdateS2CPacket(
                        FilledMapItem.method_16117(stack),
                        MapState.this.scale,
                        MapState.this.trackingPosition,
                        MapState.this.icons.values(),
                        MapState.this.colors,
                        0,
                        0,
                        0,
                        0
                    )
                    : null;
            }
        }

        public void markDirty(int x, int z) {
            if (this.dirty) {
                this.startX = Math.min(this.startX, x);
                this.startZ = Math.min(this.startZ, z);
                this.endX = Math.max(this.endX, x);
                this.endZ = Math.max(this.endZ, z);
            } else {
                this.dirty = true;
                this.startX = x;
                this.startZ = z;
                this.endX = x;
                this.endZ = z;
            }
        }
    }
}

