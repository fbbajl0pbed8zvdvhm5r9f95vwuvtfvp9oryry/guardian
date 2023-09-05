package net.minecraft.world.item;

import com.google.common.collect.Iterables;
import com.google.common.collect.LinkedHashMultiset;
import com.google.common.collect.Multiset;
import com.google.common.collect.Multisets;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

public class MapItem extends ComplexItem {
    public static final int IMAGE_WIDTH = 128;
    public static final int IMAGE_HEIGHT = 128;
    private static final int DEFAULT_MAP_COLOR = -12173266;
    private static final String TAG_MAP = "map";
    public static final String MAP_SCALE_TAG = "map_scale_direction";
    public static final String MAP_LOCK_TAG = "map_to_lock";

    public MapItem(Item.Properties properties) {
        super(properties);
    }

    public static ItemStack create(Level level, int i, int j, byte b, boolean bl, boolean bl2) {
        ItemStack itemStack = new ItemStack(Items.FILLED_MAP);
        createAndStoreSavedData(itemStack, level, i, j, b, bl, bl2, level.dimension());
        return itemStack;
    }

    @Nullable
    public static MapItemSavedData getSavedData(@Nullable Integer integer, Level level) {
        return integer == null ? null : level.getMapData(makeKey(integer));
    }

    @Nullable
    public static MapItemSavedData getSavedData(ItemStack itemStack, Level level) {
        Integer integer = getMapId(itemStack);
        return getSavedData(integer, level);
    }

    @Nullable
    public static Integer getMapId(ItemStack itemStack) {
        CompoundTag compoundTag = itemStack.getTag();
        return compoundTag != null && compoundTag.contains("map", 99) ? compoundTag.getInt("map") : null;
    }

    private static int createNewSavedData(Level level, int i, int j, int k, boolean bl, boolean bl2, ResourceKey<Level> resourceKey) {
        MapItemSavedData mapItemSavedData = MapItemSavedData.createFresh((double)i, (double)j, (byte)k, bl, bl2, resourceKey);
        int l = level.getFreeMapId();
        level.setMapData(makeKey(l), mapItemSavedData);
        return l;
    }

    private static void storeMapData(ItemStack itemStack, int i) {
        itemStack.getOrCreateTag().putInt("map", i);
    }

    private static void createAndStoreSavedData(ItemStack itemStack, Level level, int i, int j, int k, boolean bl, boolean bl2, ResourceKey<Level> resourceKey) {
        int l = createNewSavedData(level, i, j, k, bl, bl2, resourceKey);
        storeMapData(itemStack, l);
    }

    public static String makeKey(int i) {
        return "map_" + i;
    }

    public void update(Level level, Entity entity, MapItemSavedData mapItemSavedData) {
        if (level.dimension() == mapItemSavedData.dimension && entity instanceof Player) {
            int i = 1 << mapItemSavedData.scale;
            int j = mapItemSavedData.centerX;
            int k = mapItemSavedData.centerZ;
            int l = Mth.floor(entity.getX() - (double)j) / i + 64;
            int m = Mth.floor(entity.getZ() - (double)k) / i + 64;
            int n = 128 / i;
            if (level.dimensionType().hasCeiling()) {
                n /= 2;
            }

            MapItemSavedData.HoldingPlayer holdingPlayer = mapItemSavedData.getHoldingPlayer((Player)entity);
            ++holdingPlayer.step;
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            BlockPos.MutableBlockPos mutableBlockPos2 = new BlockPos.MutableBlockPos();
            boolean bl = false;

            for(int o = l - n + 1; o < l + n; ++o) {
                if ((o & 15) == (holdingPlayer.step & 15) || bl) {
                    bl = false;
                    double d = 0.0;

                    for(int p = m - n - 1; p < m + n; ++p) {
                        if (o >= 0 && p >= -1 && o < 128 && p < 128) {
                            int q = Mth.square(o - l) + Mth.square(p - m);
                            boolean bl2 = q > (n - 2) * (n - 2);
                            int r = (j / i + o - 64) * i;
                            int s = (k / i + p - 64) * i;
                            Multiset<MapColor> multiset = LinkedHashMultiset.create();
                            LevelChunk levelChunk = level.getChunk(SectionPos.blockToSectionCoord(r), SectionPos.blockToSectionCoord(s));
                            if (!levelChunk.isEmpty()) {
                                int t = 0;
                                double e = 0.0;
                                int v;
                                if (level.dimensionType().hasCeiling()) {
                                    v = r + s * 231871;
                                    v = v * v * 31287121 + v * 11;
                                    if ((v >> 20 & 1) == 0) {
                                        multiset.add(Blocks.DIRT.defaultBlockState().getMapColor(level, BlockPos.ZERO), 10);
                                    } else {
                                        multiset.add(Blocks.STONE.defaultBlockState().getMapColor(level, BlockPos.ZERO), 100);
                                    }

                                    e = 100.0;
                                } else {
                                    for(v = 0; v < i; ++v) {
                                        for(int w = 0; w < i; ++w) {
                                            mutableBlockPos.set(r + v, 0, s + w);
                                            int x = levelChunk.getHeight(Heightmap.Types.WORLD_SURFACE, mutableBlockPos.getX(), mutableBlockPos.getZ()) + 1;
                                            BlockState blockState;
                                            if (x <= level.getMinBuildHeight() + 1) {
                                                blockState = Blocks.BEDROCK.defaultBlockState();
                                            } else {
                                                do {
                                                    --x;
                                                    mutableBlockPos.setY(x);
                                                    blockState = levelChunk.getBlockState(mutableBlockPos);
                                                } while(blockState.getMapColor(level, mutableBlockPos) == MapColor.NONE && x > level.getMinBuildHeight());

                                                if (x > level.getMinBuildHeight() && !blockState.getFluidState().isEmpty()) {
                                                    int y = x - 1;
                                                    mutableBlockPos2.set(mutableBlockPos);

                                                    BlockState blockState2;
                                                    do {
                                                        mutableBlockPos2.setY(y--);
                                                        blockState2 = levelChunk.getBlockState(mutableBlockPos2);
                                                        ++t;
                                                    } while(y > level.getMinBuildHeight() && !blockState2.getFluidState().isEmpty());

                                                    blockState = this.getCorrectStateForFluidBlock(level, blockState, mutableBlockPos);
                                                }
                                            }

                                            mapItemSavedData.checkBanners(level, mutableBlockPos.getX(), mutableBlockPos.getZ());
                                            e += (double)x / (double)(i * i);
                                            multiset.add(blockState.getMapColor(level, mutableBlockPos));
                                        }
                                    }
                                }

                                t /= i * i;
                                MapColor mapColor = (MapColor)Iterables.getFirst(Multisets.copyHighestCountFirst(multiset), MapColor.NONE);
                                MapColor.Brightness brightness6;
                                double f;
                                if (mapColor == MapColor.WATER) {
                                    f = (double)t * 0.1 + (double)(o + p & 1) * 0.2;
                                    if (f < 0.5) {
                                        brightness6 = MapColor.Brightness.HIGH;
                                    } else if (f > 0.9) {
                                        brightness6 = MapColor.Brightness.LOW;
                                    } else {
                                        brightness6 = MapColor.Brightness.NORMAL;
                                    }
                                } else {
                                    f = (e - d) * 4.0 / (double)(i + 4) + ((double)(o + p & 1) - 0.5) * 0.4;
                                    if (f > 0.6) {
                                        brightness6 = MapColor.Brightness.HIGH;
                                    } else if (f < -0.6) {
                                        brightness6 = MapColor.Brightness.LOW;
                                    } else {
                                        brightness6 = MapColor.Brightness.NORMAL;
                                    }
                                }

                                d = e;
                                if (p >= 0 && q < n * n && (!bl2 || (o + p & 1) != 0)) {
                                    bl |= mapItemSavedData.updateColor(o, p, mapColor.getPackedId(brightness6));
                                }
                            }
                        }
                    }
                }
            }

        }
    }

    private BlockState getCorrectStateForFluidBlock(Level level, BlockState blockState, BlockPos blockPos) {
        FluidState fluidState = blockState.getFluidState();
        return !fluidState.isEmpty() && !blockState.isFaceSturdy(level, blockPos, Direction.UP) ? fluidState.createLegacyBlock() : blockState;
    }

    private static boolean isBiomeWatery(boolean[] bls, int i, int j) {
        return bls[j * 128 + i];
    }

    public static void renderBiomePreviewMap(ServerLevel serverLevel, ItemStack itemStack) {
        MapItemSavedData mapItemSavedData = getSavedData((ItemStack)itemStack, serverLevel);
        if (mapItemSavedData != null) {
            if (serverLevel.dimension() == mapItemSavedData.dimension) {
                int i = 1 << mapItemSavedData.scale;
                int j = mapItemSavedData.centerX;
                int k = mapItemSavedData.centerZ;
                boolean[] bls = new boolean[16384];
                int l = j / i - 64;
                int m = k / i - 64;
                BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

                int p;
                int q;
                for(p = 0; p < 128; ++p) {
                    for(q = 0; q < 128; ++q) {
                        Holder<Biome> holder = serverLevel.getBiome(mutableBlockPos.set((l + q) * i, 0, (m + p) * i));
                        bls[p * 128 + q] = holder.is(BiomeTags.WATER_ON_MAP_OUTLINES);
                    }
                }

                for(p = 1; p < 127; ++p) {
                    for(q = 1; q < 127; ++q) {
                        int r = 0;

                        for(int s = -1; s < 2; ++s) {
                            for(int t = -1; t < 2; ++t) {
                                if ((s != 0 || t != 0) && isBiomeWatery(bls, p + s, q + t)) {
                                    ++r;
                                }
                            }
                        }

                        MapColor.Brightness brightness = MapColor.Brightness.LOWEST;
                        MapColor mapColor = MapColor.NONE;
                        if (isBiomeWatery(bls, p, q)) {
                            mapColor = MapColor.COLOR_ORANGE;
                            if (r > 7 && q % 2 == 0) {
                                switch ((p + (int)(Mth.sin((float)q + 0.0F) * 7.0F)) / 8 % 5) {
                                    case 0:
                                    case 4:
                                        brightness = MapColor.Brightness.LOW;
                                        break;
                                    case 1:
                                    case 3:
                                        brightness = MapColor.Brightness.NORMAL;
                                        break;
                                    case 2:
                                        brightness = MapColor.Brightness.HIGH;
                                }
                            } else if (r > 7) {
                                mapColor = MapColor.NONE;
                            } else if (r > 5) {
                                brightness = MapColor.Brightness.NORMAL;
                            } else if (r > 3) {
                                brightness = MapColor.Brightness.LOW;
                            } else if (r > 1) {
                                brightness = MapColor.Brightness.LOW;
                            }
                        } else if (r > 0) {
                            mapColor = MapColor.COLOR_BROWN;
                            if (r > 3) {
                                brightness = MapColor.Brightness.NORMAL;
                            } else {
                                brightness = MapColor.Brightness.LOWEST;
                            }
                        }

                        if (mapColor != MapColor.NONE) {
                            mapItemSavedData.setColor(p, q, mapColor.getPackedId(brightness));
                        }
                    }
                }

            }
        }
    }

    public void inventoryTick(ItemStack itemStack, Level level, Entity entity, int i, boolean bl) {
        if (!level.isClientSide) {
            MapItemSavedData mapItemSavedData = getSavedData(itemStack, level);
            if (mapItemSavedData != null) {
                if (entity instanceof Player) {
                    Player player = (Player)entity;
                    mapItemSavedData.tickCarriedBy(player, itemStack);
                }

                if (!mapItemSavedData.locked && (bl || entity instanceof Player && ((Player)entity).getOffhandItem() == itemStack)) {
                    this.update(level, entity, mapItemSavedData);
                }

            }
        }
    }

    @Nullable
    public Packet<?> getUpdatePacket(ItemStack itemStack, Level level, Player player) {
        Integer integer = getMapId(itemStack);
        MapItemSavedData mapItemSavedData = getSavedData(integer, level);
        return mapItemSavedData != null ? mapItemSavedData.getUpdatePacket(integer, player) : null;
    }

    public void onCraftedBy(ItemStack itemStack, Level level, Player player) {
        CompoundTag compoundTag = itemStack.getTag();
        if (compoundTag != null && compoundTag.contains("map_scale_direction", 99)) {
            scaleMap(itemStack, level, compoundTag.getInt("map_scale_direction"));
            compoundTag.remove("map_scale_direction");
        } else if (compoundTag != null && compoundTag.contains("map_to_lock", 1) && compoundTag.getBoolean("map_to_lock")) {
            lockMap(level, itemStack);
            compoundTag.remove("map_to_lock");
        }

    }

    private static void scaleMap(ItemStack itemStack, Level level, int i) {
        MapItemSavedData mapItemSavedData = getSavedData(itemStack, level);
        if (mapItemSavedData != null) {
            int j = level.getFreeMapId();
            level.setMapData(makeKey(j), mapItemSavedData.scaled(i));
            storeMapData(itemStack, j);
        }

    }

    public static void lockMap(Level level, ItemStack itemStack) {
        MapItemSavedData mapItemSavedData = getSavedData(itemStack, level);
        if (mapItemSavedData != null) {
            int i = level.getFreeMapId();
            String string = makeKey(i);
            MapItemSavedData mapItemSavedData2 = mapItemSavedData.locked();
            level.setMapData(string, mapItemSavedData2);
            storeMapData(itemStack, i);
        }

    }

    public void appendHoverText(ItemStack itemStack, @Nullable Level level, List<Component> list, TooltipFlag tooltipFlag) {
        Integer integer = getMapId(itemStack);
        MapItemSavedData mapItemSavedData = level == null ? null : getSavedData(integer, level);
        CompoundTag compoundTag = itemStack.getTag();
        boolean bl2;
        byte c;
        if (compoundTag != null) {
            bl2 = compoundTag.getBoolean("map_to_lock");
            c = compoundTag.getByte("map_scale_direction");
        } else {
            bl2 = false;
            c = 0;
        }

        if (mapItemSavedData != null && (mapItemSavedData.locked || bl2)) {
            list.add(Component.translatable("filled_map.locked", integer).withStyle(ChatFormatting.GRAY));
        }

        if (tooltipFlag.isAdvanced()) {
            if (mapItemSavedData != null) {
                if (!bl2 && c == 0) {
                    list.add(getTooltipForId(integer));
                }

                int i = Math.min(mapItemSavedData.scale + c, 4);
                list.add(Component.translatable("filled_map.scale", 1 << i).withStyle(ChatFormatting.GRAY));
                list.add(Component.translatable("filled_map.level", i, 4).withStyle(ChatFormatting.GRAY));
            } else {
                list.add(Component.translatable("filled_map.unknown").withStyle(ChatFormatting.GRAY));
            }
        }

    }

    private static Component getTooltipForId(int i) {
        return Component.translatable("filled_map.id", i).withStyle(ChatFormatting.GRAY);
    }

    public static Component getTooltipForId(ItemStack itemStack) {
        return getTooltipForId(getMapId(itemStack));
    }

    public static int getColor(ItemStack itemStack) {
        CompoundTag compoundTag = itemStack.getTagElement("display");
        if (compoundTag != null && compoundTag.contains("MapColor", 99)) {
            int i = compoundTag.getInt("MapColor");
            return -16777216 | i & 16777215;
        } else {
            return -12173266;
        }
    }

    public InteractionResult useOn(UseOnContext useOnContext) {
        BlockState blockState = useOnContext.getLevel().getBlockState(useOnContext.getClickedPos());
        if (blockState.is(BlockTags.BANNERS)) {
            if (!useOnContext.getLevel().isClientSide) {
                MapItemSavedData mapItemSavedData = getSavedData(useOnContext.getItemInHand(), useOnContext.getLevel());
                if (mapItemSavedData != null && !mapItemSavedData.toggleBanner(useOnContext.getLevel(), useOnContext.getClickedPos())) {
                    return InteractionResult.FAIL;
                }
            }

            return InteractionResult.sidedSuccess(useOnContext.getLevel().isClientSide);
        } else {
            return super.useOn(useOnContext);
        }
    }
}

