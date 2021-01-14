package net.minecraft.world.level.saveddata.maps;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.serialization.Dynamic;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundMapItemDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.saveddata.SavedData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MapItemSavedData extends SavedData {
    private static final Logger LOGGER = LogManager.getLogger();
    public int x;
    public int z;
    public ResourceKey<Level> dimension;
    public boolean trackingPosition;
    public boolean unlimitedTracking;
    public byte scale;
    public byte[] colors = new byte[16384];
    public boolean locked;
    public final List<MapItemSavedData.HoldingPlayer> carriedBy = Lists.newArrayList();
    private final Map<Player, MapItemSavedData.HoldingPlayer> carriedByPlayers = Maps.newHashMap();
    private final Map<String, MapBanner> bannerMarkers = Maps.newHashMap();
    public final Map<String, MapDecoration> decorations = Maps.newLinkedHashMap();
    private final Map<String, MapFrame> frameMarkers = Maps.newHashMap();

    public MapItemSavedData(String string) {
        super(string);
    }

    public void setProperties(int i, int j, int k, boolean bl, boolean bl2, ResourceKey<Level> resourceKey) {
        this.scale = (byte)k;
        this.setOrigin(i, j, this.scale);
        this.dimension = resourceKey;
        this.trackingPosition = bl;
        this.unlimitedTracking = bl2;
        this.setDirty();
    }

    public void setOrigin(double d, double e, int i) {
        int j = 128 * (1 << i);
        int k = Mth.floor((d + 64.0) / j);
        int l = Mth.floor((e + 64.0) / j);
        this.x = k * j + j / 2 - 64;
        this.z = l * j + j / 2 - 64;
    }

    @Override
    public void load(CompoundTag compoundTag) {
        this.dimension = DimensionType.parseLegacy(new Dynamic<>(NbtOps.INSTANCE, compoundTag.get("dimension")))
            .resultOrPartial(LOGGER::error)
            .orElseThrow(() -> new IllegalArgumentException("Invalid map dimension: " + compoundTag.get("dimension")));
        this.x = compoundTag.getInt("xCenter");
        this.z = compoundTag.getInt("zCenter");
        this.scale = (byte)Mth.clamp(compoundTag.getByte("scale"), 0, 4);
        this.trackingPosition = !compoundTag.contains("trackingPosition", 1) || compoundTag.getBoolean("trackingPosition");
        this.unlimitedTracking = compoundTag.getBoolean("unlimitedTracking");
        this.locked = compoundTag.getBoolean("locked");
        this.colors = compoundTag.getByteArray("colors");
        if (this.colors.length != 16384) {
            this.colors = new byte[16384];
        }

        ListTag listTag = compoundTag.getList("banners", 10);

        for (int i = 0; i < listTag.size(); i++) {
            MapBanner mapBanner = MapBanner.load(listTag.getCompound(i));
            this.bannerMarkers.put(mapBanner.getId(), mapBanner);
            this.addDecoration(
                mapBanner.getDecoration(), null, mapBanner.getId(), mapBanner.getPos().getX(), mapBanner.getPos().getZ(), 180.0, mapBanner.getName()
            );
        }

        ListTag listTag2 = compoundTag.getList("frames", 10);

        for (int j = 0; j < listTag2.size(); j++) {
            MapFrame mapFrame = MapFrame.load(listTag2.getCompound(j));
            this.frameMarkers.put(mapFrame.getId(), mapFrame);
            this.addDecoration(
                MapDecoration.Type.FRAME,
                null,
                "frame-" + mapFrame.getEntityId(),
                mapFrame.getPos().getX(),
                mapFrame.getPos().getZ(),
                mapFrame.getRotation(),
                null
            );
        }
    }

    /**
     * Used to save the {@code SavedData} to a {@code CompoundTag}
     * 
     * @param compound the {@code CompoundTag} to save the {@code SavedData} to
     */
    @Override
    public CompoundTag save(CompoundTag compound) {
        ResourceLocation.CODEC
            .encodeStart(NbtOps.INSTANCE, this.dimension.location())
            .resultOrPartial(LOGGER::error)
            .ifPresent(tag -> compound.put("dimension", tag));
        compound.putInt("xCenter", this.x);
        compound.putInt("zCenter", this.z);
        compound.putByte("scale", this.scale);
        compound.putByteArray("colors", this.colors);
        compound.putBoolean("trackingPosition", this.trackingPosition);
        compound.putBoolean("unlimitedTracking", this.unlimitedTracking);
        compound.putBoolean("locked", this.locked);
        ListTag listTag = new ListTag();

        for (MapBanner mapBanner : this.bannerMarkers.values()) {
            listTag.add(mapBanner.save());
        }

        compound.put("banners", listTag);
        ListTag listTag2 = new ListTag();

        for (MapFrame mapFrame : this.frameMarkers.values()) {
            listTag2.add(mapFrame.save());
        }

        compound.put("frames", listTag2);
        return compound;
    }

    public void lockData(MapItemSavedData mapItemSavedData) {
        this.locked = true;
        this.x = mapItemSavedData.x;
        this.z = mapItemSavedData.z;
        this.bannerMarkers.putAll(mapItemSavedData.bannerMarkers);
        this.decorations.putAll(mapItemSavedData.decorations);
        System.arraycopy(mapItemSavedData.colors, 0, this.colors, 0, mapItemSavedData.colors.length);
        this.setDirty();
    }

    /**
     * Adds the player passed to the list of visible players and checks to see which players are visible
     */
    public void tickCarriedBy(Player player, ItemStack mapStack) {
        if (!this.carriedByPlayers.containsKey(player)) {
            MapItemSavedData.HoldingPlayer holdingPlayer = new MapItemSavedData.HoldingPlayer(player);
            this.carriedByPlayers.put(player, holdingPlayer);
            this.carriedBy.add(holdingPlayer);
        }

        if (!player.inventory.contains(mapStack)) {
            this.decorations.remove(player.getName().getString());
        }

        for (int i = 0; i < this.carriedBy.size(); i++) {
            MapItemSavedData.HoldingPlayer holdingPlayer2 = this.carriedBy.get(i);
            String string = holdingPlayer2.player.getName().getString();
            if (!holdingPlayer2.player.removed && (holdingPlayer2.player.inventory.contains(mapStack) || mapStack.isFramed())) {
                if (!mapStack.isFramed() && holdingPlayer2.player.level.dimension() == this.dimension && this.trackingPosition) {
                    this.addDecoration(
                        MapDecoration.Type.PLAYER,
                        holdingPlayer2.player.level,
                        string,
                        holdingPlayer2.player.getX(),
                        holdingPlayer2.player.getZ(),
                        holdingPlayer2.player.yRot,
                        null
                    );
                }
            } else {
                this.carriedByPlayers.remove(holdingPlayer2.player);
                this.carriedBy.remove(holdingPlayer2);
                this.decorations.remove(string);
            }
        }

        if (mapStack.isFramed() && this.trackingPosition) {
            ItemFrame itemFrame = mapStack.getFrame();
            BlockPos blockPos = itemFrame.getPos();
            MapFrame mapFrame = this.frameMarkers.get(MapFrame.frameId(blockPos));
            if (mapFrame != null && itemFrame.getId() != mapFrame.getEntityId() && this.frameMarkers.containsKey(mapFrame.getId())) {
                this.decorations.remove("frame-" + mapFrame.getEntityId());
            }

            MapFrame mapFrame2 = new MapFrame(blockPos, itemFrame.getDirection().get2DDataValue() * 90, itemFrame.getId());
            this.addDecoration(
                MapDecoration.Type.FRAME,
                player.level,
                "frame-" + itemFrame.getId(),
                blockPos.getX(),
                blockPos.getZ(),
                itemFrame.getDirection().get2DDataValue() * 90,
                null
            );
            this.frameMarkers.put(mapFrame2.getId(), mapFrame2);
        }

        CompoundTag compoundTag = mapStack.getTag();
        if (compoundTag != null && compoundTag.contains("Decorations", 9)) {
            ListTag listTag = compoundTag.getList("Decorations", 10);

            for (int j = 0; j < listTag.size(); j++) {
                CompoundTag compoundTag2 = listTag.getCompound(j);
                if (!this.decorations.containsKey(compoundTag2.getString("id"))) {
                    this.addDecoration(
                        MapDecoration.Type.byIcon(compoundTag2.getByte("type")),
                        player.level,
                        compoundTag2.getString("id"),
                        compoundTag2.getDouble("x"),
                        compoundTag2.getDouble("z"),
                        compoundTag2.getDouble("rot"),
                        null
                    );
                }
            }
        }
    }

    public static void addTargetDecoration(ItemStack map, BlockPos target, String decorationName, MapDecoration.Type type) {
        ListTag listTag;
        if (map.hasTag() && map.getTag().contains("Decorations", 9)) {
            listTag = map.getTag().getList("Decorations", 10);
        } else {
            listTag = new ListTag();
            map.addTagElement("Decorations", listTag);
        }

        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putByte("type", type.getIcon());
        compoundTag.putString("id", decorationName);
        compoundTag.putDouble("x", target.getX());
        compoundTag.putDouble("z", target.getZ());
        compoundTag.putDouble("rot", 180.0);
        listTag.add(compoundTag);
        if (type.hasMapColor()) {
            CompoundTag compoundTag2 = map.getOrCreateTagElement("display");
            compoundTag2.putInt("MapColor", type.getMapColor());
        }
    }

    private void addDecoration(
        MapDecoration.Type type, @Nullable LevelAccessor level, String decorationName, double levelX, double levelZ, double rotation, @Nullable Component name
    ) {
        int i = 1 << this.scale;
        float f = (float)(levelX - this.x) / i;
        float g = (float)(levelZ - this.z) / i;
        byte b = (byte)(f * 2.0F + 0.5);
        byte c = (byte)(g * 2.0F + 0.5);
        int j = 63;
        byte d;
        if (f >= -63.0F && g >= -63.0F && f <= 63.0F && g <= 63.0F) {
            rotation += rotation < 0.0 ? -8.0 : 8.0;
            d = (byte)(rotation * 16.0 / 360.0);
            if (this.dimension == Level.NETHER && level != null) {
                int k = (int)(level.getLevelData().getDayTime() / 10L);
                d = (byte)(k * k * 34187121 + k * 121 >> 15 & 15);
            }
        } else {
            if (type != MapDecoration.Type.PLAYER) {
                this.decorations.remove(decorationName);
                return;
            }

            int l = 320;
            if (Math.abs(f) < 320.0F && Math.abs(g) < 320.0F) {
                type = MapDecoration.Type.PLAYER_OFF_MAP;
            } else {
                if (!this.unlimitedTracking) {
                    this.decorations.remove(decorationName);
                    return;
                }

                type = MapDecoration.Type.PLAYER_OFF_LIMITS;
            }

            d = 0;
            if (f <= -63.0F) {
                b = -128;
            }

            if (g <= -63.0F) {
                c = -128;
            }

            if (f >= 63.0F) {
                b = 127;
            }

            if (g >= 63.0F) {
                c = 127;
            }
        }

        this.decorations.put(decorationName, new MapDecoration(type, b, c, d, name));
    }

    @Nullable
    public Packet<?> getUpdatePacket(ItemStack itemStack, BlockGetter blockGetter, Player player) {
        MapItemSavedData.HoldingPlayer holdingPlayer = this.carriedByPlayers.get(player);
        return holdingPlayer == null ? null : holdingPlayer.nextUpdatePacket(itemStack);
    }

    public void setDirty(int i, int j) {
        this.setDirty();

        for (MapItemSavedData.HoldingPlayer holdingPlayer : this.carriedBy) {
            holdingPlayer.markDirty(i, j);
        }
    }

    public MapItemSavedData.HoldingPlayer getHoldingPlayer(Player player) {
        MapItemSavedData.HoldingPlayer holdingPlayer = this.carriedByPlayers.get(player);
        if (holdingPlayer == null) {
            holdingPlayer = new MapItemSavedData.HoldingPlayer(player);
            this.carriedByPlayers.put(player, holdingPlayer);
            this.carriedBy.add(holdingPlayer);
        }

        return holdingPlayer;
    }

    public void toggleBanner(LevelAccessor levelAccessor, BlockPos blockPos) {
        double d = blockPos.getX() + 0.5;
        double e = blockPos.getZ() + 0.5;
        int i = 1 << this.scale;
        double f = (d - this.x) / i;
        double g = (e - this.z) / i;
        int j = 63;
        boolean bl = false;
        if (f >= -63.0 && g >= -63.0 && f <= 63.0 && g <= 63.0) {
            MapBanner mapBanner = MapBanner.fromWorld(levelAccessor, blockPos);
            if (mapBanner == null) {
                return;
            }

            boolean bl2 = true;
            if (this.bannerMarkers.containsKey(mapBanner.getId()) && this.bannerMarkers.get(mapBanner.getId()).equals(mapBanner)) {
                this.bannerMarkers.remove(mapBanner.getId());
                this.decorations.remove(mapBanner.getId());
                bl2 = false;
                bl = true;
            }

            if (bl2) {
                this.bannerMarkers.put(mapBanner.getId(), mapBanner);
                this.addDecoration(mapBanner.getDecoration(), levelAccessor, mapBanner.getId(), d, e, 180.0, mapBanner.getName());
                bl = true;
            }

            if (bl) {
                this.setDirty();
            }
        }
    }

    public void checkBanners(BlockGetter reader, int x, int z) {
        Iterator<MapBanner> iterator = this.bannerMarkers.values().iterator();

        while (iterator.hasNext()) {
            MapBanner mapBanner = iterator.next();
            if (mapBanner.getPos().getX() == x && mapBanner.getPos().getZ() == z) {
                MapBanner mapBanner2 = MapBanner.fromWorld(reader, mapBanner.getPos());
                if (!mapBanner.equals(mapBanner2)) {
                    iterator.remove();
                    this.decorations.remove(mapBanner.getId());
                }
            }
        }
    }

    public void removedFromFrame(BlockPos pos, int entityId) {
        this.decorations.remove("frame-" + entityId);
        this.frameMarkers.remove(MapFrame.frameId(pos));
    }

    public class HoldingPlayer {
        public final Player player;
        private boolean dirtyData = true;
        /**
         * The lowest dirty x value
         */
        private int minDirtyX;
        /**
         * The lowest dirty z value
         */
        private int minDirtyY;
        /**
         * The highest dirty x value
         */
        private int maxDirtyX = 127;
        /**
         * The highest dirty z value
         */
        private int maxDirtyY = 127;
        private int tick;
        public int step;

        public HoldingPlayer(Player player) {
            this.player = player;
        }

        @Nullable
        public Packet<?> nextUpdatePacket(ItemStack itemStack) {
            if (this.dirtyData) {
                this.dirtyData = false;
                return new ClientboundMapItemDataPacket(
                    MapItem.getMapId(itemStack),
                    MapItemSavedData.this.scale,
                    MapItemSavedData.this.trackingPosition,
                    MapItemSavedData.this.locked,
                    MapItemSavedData.this.decorations.values(),
                    MapItemSavedData.this.colors,
                    this.minDirtyX,
                    this.minDirtyY,
                    this.maxDirtyX + 1 - this.minDirtyX,
                    this.maxDirtyY + 1 - this.minDirtyY
                );
            } else {
                return this.tick++ % 5 == 0
                    ? new ClientboundMapItemDataPacket(
                        MapItem.getMapId(itemStack),
                        MapItemSavedData.this.scale,
                        MapItemSavedData.this.trackingPosition,
                        MapItemSavedData.this.locked,
                        MapItemSavedData.this.decorations.values(),
                        MapItemSavedData.this.colors,
                        0,
                        0,
                        0,
                        0
                    )
                    : null;
            }
        }

        public void markDirty(int i, int j) {
            if (this.dirtyData) {
                this.minDirtyX = Math.min(this.minDirtyX, i);
                this.minDirtyY = Math.min(this.minDirtyY, j);
                this.maxDirtyX = Math.max(this.maxDirtyX, i);
                this.maxDirtyY = Math.max(this.maxDirtyY, j);
            } else {
                this.dirtyData = true;
                this.minDirtyX = i;
                this.minDirtyY = j;
                this.maxDirtyX = i;
                this.maxDirtyY = j;
            }
        }
    }
}

