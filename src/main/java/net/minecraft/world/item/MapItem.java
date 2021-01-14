package net.minecraft.world.item;

import com.google.common.collect.Iterables;
import com.google.common.collect.LinkedHashMultiset;
import com.google.common.collect.Multiset;
import com.google.common.collect.Multisets;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

public class MapItem extends ComplexItem {
    public MapItem(Item.Properties properties) {
        super(properties);
    }

    public static ItemStack create(Level level, int levelX, int levelZ, byte scale, boolean trackingPosition, boolean unlimitedTracking) {
        ItemStack itemStack = new ItemStack(Items.FILLED_MAP);
        createAndStoreSavedData(itemStack, level, levelX, levelZ, scale, trackingPosition, unlimitedTracking, level.dimension());
        return itemStack;
    }

    @Nullable
    public static MapItemSavedData getSavedData(ItemStack stack, Level level) {
        return level.getMapData(makeKey(getMapId(stack)));
    }

    @Nullable
    public static MapItemSavedData getOrCreateSavedData(ItemStack itemStack, Level level) {
        MapItemSavedData mapItemSavedData = getSavedData(itemStack, level);
        if (mapItemSavedData == null && level instanceof ServerLevel) {
            mapItemSavedData = createAndStoreSavedData(
                itemStack, level, level.getLevelData().getXSpawn(), level.getLevelData().getZSpawn(), 3, false, false, level.dimension()
            );
        }

        return mapItemSavedData;
    }

    public static int getMapId(ItemStack itemStack) {
        CompoundTag compoundTag = itemStack.getTag();
        return compoundTag != null && compoundTag.contains("map", 99) ? compoundTag.getInt("map") : 0;
    }

    private static MapItemSavedData createAndStoreSavedData(
        ItemStack itemStack, Level level, int i, int j, int k, boolean bl, boolean bl2, ResourceKey<Level> resourceKey
    ) {
        int l = level.getFreeMapId();
        MapItemSavedData mapItemSavedData = new MapItemSavedData(makeKey(l));
        mapItemSavedData.setProperties(i, j, k, bl, bl2, resourceKey);
        level.setMapData(mapItemSavedData);
        itemStack.getOrCreateTag().putInt("map", l);
        return mapItemSavedData;
    }

    public static String makeKey(int mapId) {
        return "map_" + mapId;
    }

    public void update(Level level, Entity viewer, MapItemSavedData data) {
        if (level.dimension() == data.dimension && viewer instanceof Player) {
            int i = 1 << data.scale;
            int j = data.x;
            int k = data.z;
            int l = Mth.floor(viewer.getX() - j) / i + 64;
            int m = Mth.floor(viewer.getZ() - k) / i + 64;
            int n = 128 / i;
            if (level.dimensionType().hasCeiling()) {
                n /= 2;
            }

            MapItemSavedData.HoldingPlayer holdingPlayer = data.getHoldingPlayer((Player)viewer);
            holdingPlayer.step++;
            boolean bl = false;

            for (int o = l - n + 1; o < l + n; o++) {
                if ((o & 15) == (holdingPlayer.step & 15) || bl) {
                    bl = false;
                    double d = 0.0;

                    for (int p = m - n - 1; p < m + n; p++) {
                        if (o >= 0 && p >= -1 && o < 128 && p < 128) {
                            int q = o - l;
                            int r = p - m;
                            boolean bl2 = q * q + r * r > (n - 2) * (n - 2);
                            int s = (j / i + o - 64) * i;
                            int t = (k / i + p - 64) * i;
                            Multiset<MaterialColor> multiset = LinkedHashMultiset.create();
                            LevelChunk levelChunk = level.getChunkAt(new BlockPos(s, 0, t));
                            if (!levelChunk.isEmpty()) {
                                ChunkPos chunkPos = levelChunk.getPos();
                                int u = s & 15;
                                int v = t & 15;
                                int w = 0;
                                double e = 0.0;
                                if (level.dimensionType().hasCeiling()) {
                                    int x = s + t * 231871;
                                    x = x * x * 31287121 + x * 11;
                                    if ((x >> 20 & 1) == 0) {
                                        multiset.add(Blocks.DIRT.defaultBlockState().getMapColor(level, BlockPos.ZERO), 10);
                                    } else {
                                        multiset.add(Blocks.STONE.defaultBlockState().getMapColor(level, BlockPos.ZERO), 100);
                                    }

                                    e = 100.0;
                                } else {
                                    BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
                                    BlockPos.MutableBlockPos mutableBlockPos2 = new BlockPos.MutableBlockPos();

                                    for (int y = 0; y < i; y++) {
                                        for (int z = 0; z < i; z++) {
                                            int ab = levelChunk.getHeight(Heightmap.Types.WORLD_SURFACE, y + u, z + v) + 1;
                                            BlockState blockState3;
                                            if (ab <= 1) {
                                                blockState3 = Blocks.BEDROCK.defaultBlockState();
                                            } else {
                                                do {
                                                    mutableBlockPos.set(chunkPos.getMinBlockX() + y + u, --ab, chunkPos.getMinBlockZ() + z + v);
                                                    blockState3 = levelChunk.getBlockState(mutableBlockPos);
                                                } while (blockState3.getMapColor(level, mutableBlockPos) == MaterialColor.NONE && ab > 0);

                                                if (ab > 0 && !blockState3.getFluidState().isEmpty()) {
                                                    int bb = ab - 1;
                                                    mutableBlockPos2.set(mutableBlockPos);

                                                    BlockState blockState2;
                                                    do {
                                                        mutableBlockPos2.setY(bb--);
                                                        blockState2 = levelChunk.getBlockState(mutableBlockPos2);
                                                        w++;
                                                    } while (bb > 0 && !blockState2.getFluidState().isEmpty());

                                                    blockState3 = this.getCorrectStateForFluidBlock(level, blockState3, mutableBlockPos);
                                                }
                                            }

                                            data.checkBanners(level, chunkPos.getMinBlockX() + y + u, chunkPos.getMinBlockZ() + z + v);
                                            e += (double)ab / (i * i);
                                            multiset.add(blockState3.getMapColor(level, mutableBlockPos));
                                        }
                                    }
                                }

                                w /= i * i;
                                double f = (e - d) * 4.0 / (i + 4) + ((o + p & 1) - 0.5) * 0.4;
                                int cb = 1;
                                if (f > 0.6) {
                                    cb = 2;
                                }

                                if (f < -0.6) {
                                    cb = 0;
                                }

                                MaterialColor materialColor = Iterables.getFirst(Multisets.copyHighestCountFirst(multiset), MaterialColor.NONE);
                                if (materialColor == MaterialColor.WATER) {
                                    f = w * 0.1 + (o + p & 1) * 0.2;
                                    cb = 1;
                                    if (f < 0.5) {
                                        cb = 2;
                                    }

                                    if (f > 0.9) {
                                        cb = 0;
                                    }
                                }

                                d = e;
                                if (p >= 0 && q * q + r * r < n * n && (!bl2 || (o + p & 1) != 0)) {
                                    byte b = data.colors[o + p * 128];
                                    byte c = (byte)(materialColor.id * 4 + cb);
                                    if (b != c) {
                                        data.colors[o + p * 128] = c;
                                        data.setDirty(o, p);
                                        bl = true;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private BlockState getCorrectStateForFluidBlock(Level level, BlockState state, BlockPos pos) {
        FluidState fluidState = state.getFluidState();
        return !fluidState.isEmpty() && !state.isFaceSturdy(level, pos, Direction.UP) ? fluidState.createLegacyBlock() : state;
    }

    private static boolean isLand(Biome[] biomes, int scale, int x, int z) {
        return biomes[x * scale + z * scale * 128 * scale].getDepth() >= 0.0F;
    }

    public static void renderBiomePreviewMap(ServerLevel serverLevel, ItemStack stack) {
        MapItemSavedData mapItemSavedData = getOrCreateSavedData(stack, serverLevel);
        if (mapItemSavedData != null) {
            if (serverLevel.dimension() == mapItemSavedData.dimension) {
                int i = 1 << mapItemSavedData.scale;
                int j = mapItemSavedData.x;
                int k = mapItemSavedData.z;
                Biome[] biomes = new Biome[128 * i * 128 * i];

                for (int l = 0; l < 128 * i; l++) {
                    for (int m = 0; m < 128 * i; m++) {
                        biomes[l * 128 * i + m] = serverLevel.getBiome(new BlockPos((j / i - 64) * i + m, 0, (k / i - 64) * i + l));
                    }
                }

                for (int n = 0; n < 128; n++) {
                    for (int o = 0; o < 128; o++) {
                        if (n > 0 && o > 0 && n < 127 && o < 127) {
                            Biome biome = biomes[n * i + o * i * 128 * i];
                            int p = 8;
                            if (isLand(biomes, i, n - 1, o - 1)) {
                                p--;
                            }

                            if (isLand(biomes, i, n - 1, o + 1)) {
                                p--;
                            }

                            if (isLand(biomes, i, n - 1, o)) {
                                p--;
                            }

                            if (isLand(biomes, i, n + 1, o - 1)) {
                                p--;
                            }

                            if (isLand(biomes, i, n + 1, o + 1)) {
                                p--;
                            }

                            if (isLand(biomes, i, n + 1, o)) {
                                p--;
                            }

                            if (isLand(biomes, i, n, o - 1)) {
                                p--;
                            }

                            if (isLand(biomes, i, n, o + 1)) {
                                p--;
                            }

                            int q = 3;
                            MaterialColor materialColor = MaterialColor.NONE;
                            if (biome.getDepth() < 0.0F) {
                                materialColor = MaterialColor.COLOR_ORANGE;
                                if (p > 7 && o % 2 == 0) {
                                    q = (n + (int)(Mth.sin(o + 0.0F) * 7.0F)) / 8 % 5;
                                    if (q == 3) {
                                        q = 1;
                                    } else if (q == 4) {
                                        q = 0;
                                    }
                                } else if (p > 7) {
                                    materialColor = MaterialColor.NONE;
                                } else if (p > 5) {
                                    q = 1;
                                } else if (p > 3) {
                                    q = 0;
                                } else if (p > 1) {
                                    q = 0;
                                }
                            } else if (p > 0) {
                                materialColor = MaterialColor.COLOR_BROWN;
                                if (p > 3) {
                                    q = 1;
                                } else {
                                    q = 3;
                                }
                            }

                            if (materialColor != MaterialColor.NONE) {
                                mapItemSavedData.colors[n + o * 128] = (byte)(materialColor.id * 4 + q);
                                mapItemSavedData.setDirty(n, o);
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * Called each tick as long the item is on a player inventory. Uses by maps to check if is on a player hand and update it's contents.
     */
    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int itemSlot, boolean isSelected) {
        if (!level.isClientSide) {
            MapItemSavedData mapItemSavedData = getOrCreateSavedData(stack, level);
            if (mapItemSavedData != null) {
                if (entity instanceof Player) {
                    Player player = (Player)entity;
                    mapItemSavedData.tickCarriedBy(player, stack);
                }

                if (!mapItemSavedData.locked && (isSelected || entity instanceof Player && ((Player)entity).getOffhandItem() == stack)) {
                    this.update(level, entity, mapItemSavedData);
                }
            }
        }
    }

    @Nullable
    @Override
    public Packet<?> getUpdatePacket(ItemStack stack, Level level, Player player) {
        return getOrCreateSavedData(stack, level).getUpdatePacket(stack, level, player);
    }

    /**
     * Called when item is crafted/smelted. Used only by maps so far.
     */
    @Override
    public void onCraftedBy(ItemStack stack, Level level, Player player) {
        CompoundTag compoundTag = stack.getTag();
        if (compoundTag != null && compoundTag.contains("map_scale_direction", 99)) {
            scaleMap(stack, level, compoundTag.getInt("map_scale_direction"));
            compoundTag.remove("map_scale_direction");
        } else if (compoundTag != null && compoundTag.contains("map_to_lock", 1) && compoundTag.getBoolean("map_to_lock")) {
            lockMap(level, stack);
            compoundTag.remove("map_to_lock");
        }
    }

    protected static void scaleMap(ItemStack stack, Level level, int scale) {
        MapItemSavedData mapItemSavedData = getOrCreateSavedData(stack, level);
        if (mapItemSavedData != null) {
            createAndStoreSavedData(
                stack,
                level,
                mapItemSavedData.x,
                mapItemSavedData.z,
                Mth.clamp(mapItemSavedData.scale + scale, 0, 4),
                mapItemSavedData.trackingPosition,
                mapItemSavedData.unlimitedTracking,
                mapItemSavedData.dimension
            );
        }
    }

    public static void lockMap(Level level, ItemStack stack) {
        MapItemSavedData mapItemSavedData = getOrCreateSavedData(stack, level);
        if (mapItemSavedData != null) {
            MapItemSavedData mapItemSavedData2 = createAndStoreSavedData(
                stack, level, 0, 0, mapItemSavedData.scale, mapItemSavedData.trackingPosition, mapItemSavedData.unlimitedTracking, mapItemSavedData.dimension
            );
            mapItemSavedData2.lockData(mapItemSavedData);
        }
    }

    /**
     * allows items to add custom lines of information to the mouseover description
     */
    @Environment(EnvType.CLIENT)
    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        MapItemSavedData mapItemSavedData = level == null ? null : getOrCreateSavedData(stack, level);
        if (mapItemSavedData != null && mapItemSavedData.locked) {
            tooltip.add(new TranslatableComponent("filled_map.locked", getMapId(stack)).withStyle(ChatFormatting.GRAY));
        }

        if (flag.isAdvanced()) {
            if (mapItemSavedData != null) {
                tooltip.add(new TranslatableComponent("filled_map.id", getMapId(stack)).withStyle(ChatFormatting.GRAY));
                tooltip.add(new TranslatableComponent("filled_map.scale", 1 << mapItemSavedData.scale).withStyle(ChatFormatting.GRAY));
                tooltip.add(new TranslatableComponent("filled_map.level", mapItemSavedData.scale, 4).withStyle(ChatFormatting.GRAY));
            } else {
                tooltip.add(new TranslatableComponent("filled_map.unknown").withStyle(ChatFormatting.GRAY));
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static int getColor(ItemStack stack) {
        CompoundTag compoundTag = stack.getTagElement("display");
        if (compoundTag != null && compoundTag.contains("MapColor", 99)) {
            int i = compoundTag.getInt("MapColor");
            return 0xFF000000 | i & 16777215;
        } else {
            return -12173266;
        }
    }

    /**
     * Called when this item is used when targetting a Block
     */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        BlockState blockState = context.getLevel().getBlockState(context.getClickedPos());
        if (blockState.is(BlockTags.BANNERS)) {
            if (!context.getLevel().isClientSide) {
                MapItemSavedData mapItemSavedData = getOrCreateSavedData(context.getItemInHand(), context.getLevel());
                mapItemSavedData.toggleBanner(context.getLevel(), context.getClickedPos());
            }

            return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
        } else {
            return super.useOn(context);
        }
    }
}

