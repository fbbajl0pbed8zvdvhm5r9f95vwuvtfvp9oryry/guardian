package net.minecraft.world.map;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.MapDataS2CPacket;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.saveddata.SavedData;

public class SavedMapData extends SavedData {
    public int centerX;
    public int centerZ;
    public byte dimension;
    public boolean trackingPosition;
    public boolean unlimitedTracking;
    public byte scale;
    public byte[] colors = new byte[16384];
    public List<SavedMapData.Holder> holders = Lists.newArrayList();
    private final Map<PlayerEntity, SavedMapData.Holder> holdersByPlayer = Maps.newHashMap();
    private final Map<String, MapBanner> banners = Maps.newHashMap();
    public Map<String, MapDecoration> decorations = Maps.newLinkedHashMap();

    public SavedMapData(String string) {
        super(string);
    }

    public void update(int i, int j, int k, boolean bl, boolean bl2, int l) {
        this.scale = (byte)k;
        this.updateCenter(i, j, this.scale);
        this.dimension = (byte)l;
        this.trackingPosition = bl;
        this.unlimitedTracking = bl2;
        this.isDirty();
    }

    public void updateCenter(double d, double e, int i) {
        int j = 128 * (1 << i);
        int k = MathHelper.floor((d + 64.0) / j);
        int l = MathHelper.floor((e + 64.0) / j);
        this.centerX = k * j + j / 2 - 64;
        this.centerZ = l * j + j / 2 - 64;
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        this.dimension = nbtCompound.getByte("dimension");
        this.centerX = nbtCompound.getInt("xCenter");
        this.centerZ = nbtCompound.getInt("zCenter");
        this.scale = (byte)MathHelper.clamp(nbtCompound.getByte("scale"), 0, 4);
        this.trackingPosition = !nbtCompound.contains("trackingPosition", 1) || nbtCompound.getBoolean("trackingPosition");
        this.unlimitedTracking = nbtCompound.getBoolean("unlimitedTracking");
        this.colors = nbtCompound.getByteArray("colors");
        if (this.colors.length != 16384) {
            this.colors = new byte[16384];
        }

        NbtList nbtList = nbtCompound.getList("banners", 10);

        for (int i = 0; i < nbtList.size(); i++) {
            MapBanner mapBanner = MapBanner.fromNbt(nbtList.getCompound(i));
            this.banners.put(mapBanner.getKey(), mapBanner);
            this.addDecoration(mapBanner.getType(), null, mapBanner.getKey(), mapBanner.getPos().getX(), mapBanner.getPos().getZ(), 180.0, mapBanner.getName());
        }
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        nbtCompound.putByte("dimension", this.dimension);
        nbtCompound.putInt("xCenter", this.centerX);
        nbtCompound.putInt("zCenter", this.centerZ);
        nbtCompound.putByte("scale", this.scale);
        nbtCompound.putByteArray("colors", this.colors);
        nbtCompound.putBoolean("trackingPosition", this.trackingPosition);
        nbtCompound.putBoolean("unlimitedTracking", this.unlimitedTracking);
        NbtList nbtList = new NbtList();

        for (MapBanner mapBanner : this.banners.values()) {
            nbtList.addElement(mapBanner.toNbt());
        }

        nbtCompound.put("banners", nbtList);
        return nbtCompound;
    }

    public void tickHolder(PlayerEntity playerEntity, ItemStack itemStack) {
        if (!this.holdersByPlayer.containsKey(playerEntity)) {
            SavedMapData.Holder holder = new SavedMapData.Holder(playerEntity);
            this.holdersByPlayer.put(playerEntity, holder);
            this.holders.add(holder);
        }

        if (!playerEntity.inventory.contains(itemStack)) {
            this.decorations.remove(playerEntity.getName().getString());
        }

        for (int i = 0; i < this.holders.size(); i++) {
            SavedMapData.Holder holder2 = this.holders.get(i);
            if (!holder2.player.removed && (holder2.player.inventory.contains(itemStack) || itemStack.isInItemFrame())) {
                if (!itemStack.isInItemFrame() && holder2.player.dimension == this.dimension && this.trackingPosition) {
                    this.addDecoration(
                        MapDecoration.Type.PLAYER,
                        holder2.player.world,
                        holder2.player.getName().getString(),
                        holder2.player.x,
                        holder2.player.z,
                        holder2.player.yaw,
                        null
                    );
                }
            } else {
                this.holdersByPlayer.remove(holder2.player);
                this.holders.remove(holder2);
            }
        }

        if (itemStack.isInItemFrame() && this.trackingPosition) {
            ItemFrameEntity itemFrameEntity = itemStack.getItemFrame();
            BlockPos blockPos = itemFrameEntity.getBlockPos();
            this.addDecoration(
                MapDecoration.Type.FRAME,
                playerEntity.world,
                "frame-" + itemFrameEntity.getNetworkId(),
                blockPos.getX(),
                blockPos.getZ(),
                itemFrameEntity.dir.getIdHorizontal() * 90,
                null
            );
        }

        NbtCompound nbtCompound = itemStack.getNbt();
        if (nbtCompound != null && nbtCompound.contains("Decorations", 9)) {
            NbtList nbtList = nbtCompound.getList("Decorations", 10);

            for (int j = 0; j < nbtList.size(); j++) {
                NbtCompound nbtCompound2 = nbtList.getCompound(j);
                if (!this.decorations.containsKey(nbtCompound2.getString("id"))) {
                    this.addDecoration(
                        MapDecoration.Type.byId(nbtCompound2.getByte("type")),
                        playerEntity.world,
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

    public static void addDecoration(ItemStack itemStack, BlockPos blockPos, String string, MapDecoration.Type type) {
        NbtList nbtList;
        if (itemStack.hasNbt() && itemStack.getNbt().contains("Decorations", 9)) {
            nbtList = itemStack.getNbt().getList("Decorations", 10);
        } else {
            nbtList = new NbtList();
            itemStack.addToNbt("Decorations", nbtList);
        }

        NbtCompound nbtCompound = new NbtCompound();
        nbtCompound.putByte("type", type.getId());
        nbtCompound.putString("id", string);
        nbtCompound.putDouble("x", blockPos.getX());
        nbtCompound.putDouble("z", blockPos.getZ());
        nbtCompound.putDouble("rot", 180.0);
        nbtList.addElement(nbtCompound);
        if (type.hasColor()) {
            NbtCompound nbtCompound2 = itemStack.getOrCreateNbt("display");
            nbtCompound2.putInt("MapColor", type.getColor());
        }
    }

    private void addDecoration(MapDecoration.Type type, @Nullable WorldAccess worldAccess, String string, double d, double e, double f, @Nullable Text text) {
        int i = 1 << this.scale;
        float g = (float)(d - this.centerX) / i;
        float h = (float)(e - this.centerZ) / i;
        byte b = (byte)(g * 2.0F + 0.5);
        byte c = (byte)(h * 2.0F + 0.5);
        int j = 63;
        byte k;
        if (g >= -63.0F && h >= -63.0F && g <= 63.0F && h <= 63.0F) {
            f += f < 0.0 ? -8.0 : 8.0;
            k = (byte)(f * 16.0 / 360.0);
            if (this.dimension < 0 && worldAccess != null) {
                int l = (int)(worldAccess.getData().getTimeOfDay() / 10L);
                k = (byte)(l * l * 34187121 + l * 121 >> 15 & 15);
            }
        } else {
            if (type != MapDecoration.Type.PLAYER) {
                this.decorations.remove(string);
                return;
            }

            int m = 320;
            if (Math.abs(g) < 320.0F && Math.abs(h) < 320.0F) {
                type = MapDecoration.Type.PLAYER_OFF_MAP;
            } else {
                if (!this.unlimitedTracking) {
                    this.decorations.remove(string);
                    return;
                }

                type = MapDecoration.Type.PLAYER_OFF_LIMITS;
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

        this.decorations.put(string, new MapDecoration(type, b, c, k, text));
    }

    @Nullable
    public Packet<?> createUpdatePacket(ItemStack itemStack, BlockView blockView, PlayerEntity playerEntity) {
        SavedMapData.Holder holder = this.holdersByPlayer.get(playerEntity);
        return holder == null ? null : holder.createUpdatePacket(itemStack);
    }

    public void markDirty(int i, int j) {
        this.markDirty();

        for (SavedMapData.Holder holder : this.holders) {
            holder.markDirty(i, j);
        }
    }

    public SavedMapData.Holder addHolder(PlayerEntity playerEntity) {
        SavedMapData.Holder holder = this.holdersByPlayer.get(playerEntity);
        if (holder == null) {
            holder = new SavedMapData.Holder(playerEntity);
            this.holdersByPlayer.put(playerEntity, holder);
            this.holders.add(holder);
        }

        return holder;
    }

    public void toggleBanner(WorldAccess worldAccess, BlockPos blockPos) {
        float f = blockPos.getX() + 0.5F;
        float g = blockPos.getZ() + 0.5F;
        int i = 1 << this.scale;
        float h = (f - this.centerX) / i;
        float j = (g - this.centerZ) / i;
        int k = 63;
        if (h >= -63.0F && j >= -63.0F && h <= 63.0F && j <= 63.0F) {
            MapBanner mapBanner = MapBanner.fromWorld(worldAccess, blockPos);
            if (mapBanner == null) {
                return;
            }

            boolean bl = true;
            if (this.banners.containsKey(mapBanner.getKey()) && this.banners.get(mapBanner.getKey()).equals(mapBanner)) {
                this.banners.remove(mapBanner.getKey());
                this.decorations.remove(mapBanner.getKey());
                bl = false;
            }

            if (bl) {
                this.banners.put(mapBanner.getKey(), mapBanner);
                this.addDecoration(mapBanner.getType(), worldAccess, mapBanner.getKey(), f, g, 180.0, mapBanner.getName());
            }
        }
    }

    public void checkBanners(BlockView blockView, int i, int j) {
        Iterator<MapBanner> iterator = this.banners.values().iterator();

        while (iterator.hasNext()) {
            MapBanner mapBanner = iterator.next();
            if (mapBanner.getPos().getX() == i && mapBanner.getPos().getZ() == j) {
                MapBanner mapBanner2 = MapBanner.fromWorld(blockView, mapBanner.getPos());
                if (!mapBanner.equals(mapBanner2)) {
                    iterator.remove();
                    this.decorations.remove(mapBanner.getKey());
                }
            }
        }
    }

    public class Holder {
        public final PlayerEntity player;
        private boolean dirty = true;
        private int dirtyMinX;
        private int dirtyMinY;
        private int dirtyMaxX = 127;
        private int dirtyMaxY = 127;
        private int ticks;
        public int step;

        public Holder(PlayerEntity playerEntity) {
            this.player = playerEntity;
        }

        @Nullable
        public Packet<?> createUpdatePacket(ItemStack itemStack) {
            if (this.dirty) {
                this.dirty = false;
                return new MapDataS2CPacket(
                    FilledMapItem.getMapId(itemStack),
                    SavedMapData.this.scale,
                    SavedMapData.this.trackingPosition,
                    SavedMapData.this.decorations.values(),
                    SavedMapData.this.colors,
                    this.dirtyMinX,
                    this.dirtyMinY,
                    this.dirtyMaxX + 1 - this.dirtyMinX,
                    this.dirtyMaxY + 1 - this.dirtyMinY
                );
            } else {
                return this.ticks++ % 5 == 0
                    ? new MapDataS2CPacket(
                        FilledMapItem.getMapId(itemStack),
                        SavedMapData.this.scale,
                        SavedMapData.this.trackingPosition,
                        SavedMapData.this.decorations.values(),
                        SavedMapData.this.colors,
                        0,
                        0,
                        0,
                        0
                    )
                    : null;
            }
        }

        public void markDirty(int i, int j) {
            if (this.dirty) {
                this.dirtyMinX = Math.min(this.dirtyMinX, i);
                this.dirtyMinY = Math.min(this.dirtyMinY, j);
                this.dirtyMaxX = Math.max(this.dirtyMaxX, i);
                this.dirtyMaxY = Math.max(this.dirtyMaxY, j);
            } else {
                this.dirty = true;
                this.dirtyMinX = i;
                this.dirtyMinY = j;
                this.dirtyMaxX = i;
                this.dirtyMaxY = j;
            }
        }
    }
}

