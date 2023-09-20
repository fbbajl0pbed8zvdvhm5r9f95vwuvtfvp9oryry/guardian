package net.minecraft.world.level.saveddata.maps;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import java.util.Collection;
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
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.saveddata.SavedData;
import org.slf4j.Logger;

public class MapItemSavedData extends SavedData {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int MAP_SIZE = 128;
    private static final int HALF_MAP_SIZE = 64;
    public static final int MAX_SCALE = 4;
    public static final int TRACKED_DECORATION_LIMIT = 256;
    public final int centerX;
    public final int centerZ;
    public final ResourceKey<Level> dimension;
    private final boolean trackingPosition;
    private final boolean unlimitedTracking;
    public final byte scale;
    public byte[] colors = new byte[16384];
    public final boolean locked;
    private final List<MapItemSavedData.HoldingPlayer> carriedBy = Lists.newArrayList();
    private final Map<Player, MapItemSavedData.HoldingPlayer> carriedByPlayers = Maps.newHashMap();
    private final Map<String, MapBanner> bannerMarkers = Maps.newHashMap();
    final Map<String, MapDecoration> decorations = Maps.newLinkedHashMap();
    private final Map<String, MapFrame> frameMarkers = Maps.newHashMap();
    private int trackedDecorationCount;

    public static SavedData.Factory<MapItemSavedData> factory() {
        return new SavedData.Factory<>(() -> {
            throw new IllegalStateException("Should never create an empty map saved data");
        }, MapItemSavedData::load, DataFixTypes.SAVED_DATA_MAP_DATA);
    }

    private MapItemSavedData(int x, int z, byte scale, boolean trackingPosition, boolean unlimitedTracking, boolean locked, ResourceKey<Level> dimension) {
        this.scale = scale;
        this.centerX = x;
        this.centerZ = z;
        this.dimension = dimension;
        this.trackingPosition = trackingPosition;
        this.unlimitedTracking = unlimitedTracking;
        this.locked = locked;
        this.setDirty();
    }

    public static MapItemSavedData createFresh(
        double x, double z, byte scale, boolean trackingPosition, boolean unlimitedTracking, ResourceKey<Level> dimension
    ) {
        int i = 128 * (1 << scale);
        int j = Mth.floor((x + 64.0) / i);
        int k = Mth.floor((z + 64.0) / i);
        int l = j * i + i / 2 - 64;
        int m = k * i + i / 2 - 64;
        return new MapItemSavedData(l, m, scale, trackingPosition, unlimitedTracking, false, dimension);
    }

    public static MapItemSavedData createForClient(byte scale, boolean locked, ResourceKey<Level> dimension) {
        return new MapItemSavedData(0, 0, scale, false, false, locked, dimension);
    }

    public static MapItemSavedData load(CompoundTag compoundTag) {
        ResourceKey<Level> resourceKey = DimensionType.parseLegacy(new Dynamic<>(NbtOps.INSTANCE, compoundTag.get("dimension")))
            .resultOrPartial(LOGGER::error)
            .orElseThrow(() -> new IllegalArgumentException("Invalid map dimension: " + compoundTag.get("dimension")));
        int i = compoundTag.getInt("xCenter");
        int j = compoundTag.getInt("zCenter");
        byte b = (byte)Mth.clamp(compoundTag.getByte("scale"), 0, 4);
        boolean bl = !compoundTag.contains("trackingPosition", 1) || compoundTag.getBoolean("trackingPosition");
        boolean bl2 = compoundTag.getBoolean("unlimitedTracking");
        boolean bl3 = compoundTag.getBoolean("locked");
        MapItemSavedData mapItemSavedData = new MapItemSavedData(i, j, b, bl, bl2, bl3, resourceKey);
        byte[] bs = compoundTag.getByteArray("colors");
        if (bs.length == 16384) {
            mapItemSavedData.colors = bs;
        }

        ListTag listTag = compoundTag.getList("banners", 10);

        for (int k = 0; k < listTag.size(); k++) {
            MapBanner mapBanner = MapBanner.load(listTag.getCompound(k));
            mapItemSavedData.bannerMarkers.put(mapBanner.getId(), mapBanner);
            mapItemSavedData.addDecoration(
                mapBanner.getDecoration(), null, mapBanner.getId(), mapBanner.getPos().getX(), mapBanner.getPos().getZ(), 180.0, mapBanner.getName()
            );
        }

        ListTag listTag2 = compoundTag.getList("frames", 10);

        for (int l = 0; l < listTag2.size(); l++) {
            MapFrame mapFrame = MapFrame.load(listTag2.getCompound(l));
            mapItemSavedData.frameMarkers.put(mapFrame.getId(), mapFrame);
            mapItemSavedData.addDecoration(
                MapDecoration.Type.FRAME,
                null,
                "frame-" + mapFrame.getEntityId(),
                mapFrame.getPos().getX(),
                mapFrame.getPos().getZ(),
                mapFrame.getRotation(),
                null
            );
        }

        return mapItemSavedData;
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
        compound.putInt("xCenter", this.centerX);
        compound.putInt("zCenter", this.centerZ);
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

    public MapItemSavedData locked() {
        MapItemSavedData mapItemSavedData = new MapItemSavedData(
            this.centerX, this.centerZ, this.scale, this.trackingPosition, this.unlimitedTracking, true, this.dimension
        );
        mapItemSavedData.bannerMarkers.putAll(this.bannerMarkers);
        mapItemSavedData.decorations.putAll(this.decorations);
        mapItemSavedData.trackedDecorationCount = this.trackedDecorationCount;
        System.arraycopy(this.colors, 0, mapItemSavedData.colors, 0, this.colors.length);
        mapItemSavedData.setDirty();
        return mapItemSavedData;
    }

    public MapItemSavedData scaled(int scalar) {
        return createFresh(
            this.centerX, this.centerZ, (byte)Mth.clamp(this.scale + scalar, 0, 4), this.trackingPosition, this.unlimitedTracking, this.dimension
        );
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

        if (!player.getInventory().contains(mapStack)) {
            this.removeDecoration(player.getName().getString());
        }

        for (int i = 0; i < this.carriedBy.size(); i++) {
            MapItemSavedData.HoldingPlayer holdingPlayer2 = this.carriedBy.get(i);
            String string = holdingPlayer2.player.getName().getString();
            if (!holdingPlayer2.player.isRemoved() && (holdingPlayer2.player.getInventory().contains(mapStack) || mapStack.isFramed())) {
                if (!mapStack.isFramed() && holdingPlayer2.player.level().dimension() == this.dimension && this.trackingPosition) {
                    this.addDecoration(
                        MapDecoration.Type.PLAYER,
                        holdingPlayer2.player.level(),
                        string,
                        holdingPlayer2.player.getX(),
                        holdingPlayer2.player.getZ(),
                        holdingPlayer2.player.getYRot(),
                        null
                    );
                }
            } else {
                this.carriedByPlayers.remove(holdingPlayer2.player);
                this.carriedBy.remove(holdingPlayer2);
                this.removeDecoration(string);
            }
        }

        if (mapStack.isFramed() && this.trackingPosition) {
            ItemFrame itemFrame = mapStack.getFrame();
            BlockPos blockPos = itemFrame.getPos();
            MapFrame mapFrame = this.frameMarkers.get(MapFrame.frameId(blockPos));
            if (mapFrame != null && itemFrame.getId() != mapFrame.getEntityId() && this.frameMarkers.containsKey(mapFrame.getId())) {
                this.removeDecoration("frame-" + mapFrame.getEntityId());
            }

            MapFrame mapFrame2 = new MapFrame(blockPos, itemFrame.getDirection().get2DDataValue() * 90, itemFrame.getId());
            this.addDecoration(
                MapDecoration.Type.FRAME,
                player.level(),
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
                        player.level(),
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

    private void removeDecoration(String identifier) {
        MapDecoration mapDecoration = this.decorations.remove(identifier);
        if (mapDecoration != null && mapDecoration.type().shouldTrackCount()) {
            this.trackedDecorationCount--;
        }

        this.setDecorationsDirty();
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
        float f = (float)(levelX - this.centerX) / i;
        float g = (float)(levelZ - this.centerZ) / i;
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
                this.removeDecoration(decorationName);
                return;
            }

            int l = 320;
            if (Math.abs(f) < 320.0F && Math.abs(g) < 320.0F) {
                type = MapDecoration.Type.PLAYER_OFF_MAP;
            } else {
                if (!this.unlimitedTracking) {
                    this.removeDecoration(decorationName);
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

        MapDecoration mapDecoration = new MapDecoration(type, b, c, d, name);
        MapDecoration mapDecoration2 = this.decorations.put(decorationName, mapDecoration);
        if (!mapDecoration.equals(mapDecoration2)) {
            if (mapDecoration2 != null && mapDecoration2.type().shouldTrackCount()) {
                this.trackedDecorationCount--;
            }

            if (type.shouldTrackCount()) {
                this.trackedDecorationCount++;
            }

            this.setDecorationsDirty();
        }
    }

    @Nullable
    public Packet<?> getUpdatePacket(int mapId, Player player) {
        MapItemSavedData.HoldingPlayer holdingPlayer = this.carriedByPlayers.get(player);
        return holdingPlayer == null ? null : holdingPlayer.nextUpdatePacket(mapId);
    }

    private void setColorsDirty(int x, int z) {
        this.setDirty();

        for (MapItemSavedData.HoldingPlayer holdingPlayer : this.carriedBy) {
            holdingPlayer.markColorsDirty(x, z);
        }
    }

    private void setDecorationsDirty() {
        this.setDirty();
        this.carriedBy.forEach(MapItemSavedData.HoldingPlayer::markDecorationsDirty);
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

    public boolean toggleBanner(LevelAccessor accessor, BlockPos pos) {
        double d = pos.getX() + 0.5;
        double e = pos.getZ() + 0.5;
        int i = 1 << this.scale;
        double f = (d - this.centerX) / i;
        double g = (e - this.centerZ) / i;
        int j = 63;
        if (f >= -63.0 && g >= -63.0 && f <= 63.0 && g <= 63.0) {
            MapBanner mapBanner = MapBanner.fromWorld(accessor, pos);
            if (mapBanner == null) {
                return false;
            }

            if (this.bannerMarkers.remove(mapBanner.getId(), mapBanner)) {
                this.removeDecoration(mapBanner.getId());
                return true;
            }

            if (!this.isTrackedCountOverLimit(256)) {
                this.bannerMarkers.put(mapBanner.getId(), mapBanner);
                this.addDecoration(mapBanner.getDecoration(), accessor, mapBanner.getId(), d, e, 180.0, mapBanner.getName());
                return true;
            }
        }

        return false;
    }

    public void checkBanners(BlockGetter reader, int x, int z) {
        Iterator<MapBanner> iterator = this.bannerMarkers.values().iterator();

        while (iterator.hasNext()) {
            MapBanner mapBanner = iterator.next();
            if (mapBanner.getPos().getX() == x && mapBanner.getPos().getZ() == z) {
                MapBanner mapBanner2 = MapBanner.fromWorld(reader, mapBanner.getPos());
                if (!mapBanner.equals(mapBanner2)) {
                    iterator.remove();
                    this.removeDecoration(mapBanner.getId());
                }
            }
        }
    }

    public Collection<MapBanner> getBanners() {
        return this.bannerMarkers.values();
    }

    public void removedFromFrame(BlockPos pos, int entityId) {
        this.removeDecoration("frame-" + entityId);
        this.frameMarkers.remove(MapFrame.frameId(pos));
    }

    public boolean updateColor(int x, int z, byte color) {
        byte b = this.colors[x + z * 128];
        if (b != color) {
            this.setColor(x, z, color);
            return true;
        } else {
            return false;
        }
    }

    public void setColor(int x, int z, byte color) {
        this.colors[x + z * 128] = color;
        this.setColorsDirty(x, z);
    }

    public boolean isExplorationMap() {
        for (MapDecoration mapDecoration : this.decorations.values()) {
            if (mapDecoration.type().isExplorationMapElement()) {
                return true;
            }
        }

        return false;
    }

    public void addClientSideDecorations(List<MapDecoration> decorations) {
        this.decorations.clear();
        this.trackedDecorationCount = 0;

        for (int i = 0; i < decorations.size(); i++) {
            MapDecoration mapDecoration = decorations.get(i);
            this.decorations.put("icon-" + i, mapDecoration);
            if (mapDecoration.type().shouldTrackCount()) {
                this.trackedDecorationCount++;
            }
        }
    }

    public Iterable<MapDecoration> getDecorations() {
        return this.decorations.values();
    }

    public boolean isTrackedCountOverLimit(int trackedCount) {
        return this.trackedDecorationCount >= trackedCount;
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
        private boolean dirtyDecorations = true;
        private int tick;
        public int step;

        HoldingPlayer(Player player) {
            this.player = player;
        }

        private MapItemSavedData.MapPatch createPatch() {
            int i = this.minDirtyX;
            int j = this.minDirtyY;
            int k = this.maxDirtyX + 1 - this.minDirtyX;
            int l = this.maxDirtyY + 1 - this.minDirtyY;
            byte[] bs = new byte[k * l];

            for (int m = 0; m < k; m++) {
                for (int n = 0; n < l; n++) {
                    bs[m + n * k] = MapItemSavedData.this.colors[i + m + (j + n) * 128];
                }
            }

            return new MapItemSavedData.MapPatch(i, j, k, l, bs);
        }

        @Nullable
        Packet<?> nextUpdatePacket(int mapId) {
            MapItemSavedData.MapPatch mapPatch;
            if (this.dirtyData) {
                this.dirtyData = false;
                mapPatch = this.createPatch();
            } else {
                mapPatch = null;
            }

            Collection<MapDecoration> collection;
            if (this.dirtyDecorations && this.tick++ % 5 == 0) {
                this.dirtyDecorations = false;
                collection = MapItemSavedData.this.decorations.values();
            } else {
                collection = null;
            }

            return collection == null && mapPatch == null
                ? null
                : new ClientboundMapItemDataPacket(mapId, MapItemSavedData.this.scale, MapItemSavedData.this.locked, collection, mapPatch);
        }

        void markColorsDirty(int x, int z) {
            if (this.dirtyData) {
                this.minDirtyX = Math.min(this.minDirtyX, x);
                this.minDirtyY = Math.min(this.minDirtyY, z);
                this.maxDirtyX = Math.max(this.maxDirtyX, x);
                this.maxDirtyY = Math.max(this.maxDirtyY, z);
            } else {
                this.dirtyData = true;
                this.minDirtyX = x;
                this.minDirtyY = z;
                this.maxDirtyX = x;
                this.maxDirtyY = z;
            }
        }

        private void markDecorationsDirty() {
            this.dirtyDecorations = true;
        }
    }

    public static class MapPatch {
        public final int startX;
        public final int startY;
        public final int width;
        public final int height;
        public final byte[] mapColors;

        public MapPatch(int startX, int startY, int width, int height, byte[] mapColors) {
            this.startX = startX;
            this.startY = startY;
            this.width = width;
            this.height = height;
            this.mapColors = mapColors;
        }

        public void applyToMap(MapItemSavedData savedData) {
            for (int i = 0; i < this.width; i++) {
                for (int j = 0; j < this.height; j++) {
                    savedData.setColor(this.startX + i, this.startY + j, this.mapColors[i + j * this.width]);
                }
            }
        }
    }
}

