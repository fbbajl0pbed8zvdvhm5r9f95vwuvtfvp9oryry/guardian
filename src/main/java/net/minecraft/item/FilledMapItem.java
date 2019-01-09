package net.minecraft.item;

import com.google.common.collect.Iterables;
import com.google.common.collect.LinkedHashMultiset;
import com.google.common.collect.Multiset;
import com.google.common.collect.Multisets;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.tag.BlockTags;
import net.minecraft.text.Formatting;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.map.SavedMapData;

public class FilledMapItem extends NetworkSyncedItem {
    public FilledMapItem(Item.Properties properties) {
        super(properties);
    }

    public static ItemStack of(World world, int i, int j, byte b, boolean bl, boolean bl2) {
        ItemStack itemStack = new ItemStack(Items.FILLED_MAP);
        create(itemStack, world, i, j, b, bl, bl2, world.dimension.getType());
        return itemStack;
    }

    @Nullable
    public static SavedMapData m_43897352(ItemStack itemStack, WorldAccess worldAccess) {
        return loadMapData(worldAccess, m_55727543(getMapId(itemStack)));
    }

    @Nullable
    public static SavedMapData getSavedMapData(ItemStack itemStack, World world) {
        SavedMapData savedMapData = m_43897352(itemStack, world);
        if (savedMapData == null && !world.isClient) {
            savedMapData = create(itemStack, world, world.getData().getSpawnX(), world.getData().getSpawnZ(), 3, false, false, world.dimension.getType());
        }

        return savedMapData;
    }

    public static int getMapId(ItemStack itemStack) {
        NbtCompound nbtCompound = itemStack.getNbt();
        return nbtCompound != null && nbtCompound.contains("map", 99) ? nbtCompound.getInt("map") : 0;
    }

    private static SavedMapData create(ItemStack itemStack, World world, int i, int j, int k, boolean bl, boolean bl2, DimensionType dimensionType) {
        int l = world.getSavedDataCount(DimensionType.OVERWORLD, "map");
        SavedMapData savedMapData = new SavedMapData(m_55727543(l));
        savedMapData.update(i, j, k, bl, bl2, dimensionType);
        world.setSavedData(DimensionType.OVERWORLD, savedMapData.getId(), savedMapData);
        itemStack.getOrCreateNbt().putInt("map", l);
        return savedMapData;
    }

    public static String m_55727543(int i) {
        return "map_" + i;
    }

    @Nullable
    public static SavedMapData loadMapData(WorldAccess worldAccess, String string) {
        return worldAccess.loadSavedData(DimensionType.OVERWORLD, SavedMapData::new, string);
    }

    public void update(World world, Entity entity, SavedMapData savedMapData) {
        if (world.dimension.getType() == savedMapData.dimension && entity instanceof PlayerEntity) {
            int i = 1 << savedMapData.scale;
            int j = savedMapData.centerX;
            int k = savedMapData.centerZ;
            int l = MathHelper.floor(entity.x - j) / i + 64;
            int m = MathHelper.floor(entity.z - k) / i + 64;
            int n = 128 / i;
            if (world.dimension.hasCeiling()) {
                n /= 2;
            }

            SavedMapData.Holder holder = savedMapData.addHolder((PlayerEntity)entity);
            holder.step++;
            boolean bl = false;

            for (int o = l - n + 1; o < l + n; o++) {
                if ((o & 15) == (holder.step & 15) || bl) {
                    bl = false;
                    double d = 0.0;

                    for (int p = m - n - 1; p < m + n; p++) {
                        if (o >= 0 && p >= -1 && o < 128 && p < 128) {
                            int q = o - l;
                            int r = p - m;
                            boolean bl2 = q * q + r * r > (n - 2) * (n - 2);
                            int s = (j / i + o - 64) * i;
                            int t = (k / i + p - 64) * i;
                            Multiset<MapColor> multiset = LinkedHashMultiset.create();
                            WorldChunk worldChunk = world.getChunk(new BlockPos(s, 0, t));
                            if (!worldChunk.isEmpty()) {
                                ChunkPos chunkPos = worldChunk.getPos();
                                int u = s & 15;
                                int v = t & 15;
                                int w = 0;
                                double e = 0.0;
                                if (world.dimension.hasCeiling()) {
                                    int x = s + t * 231871;
                                    x = x * x * 31287121 + x * 11;
                                    if ((x >> 20 & 1) == 0) {
                                        multiset.add(Blocks.DIRT.defaultState().getMapColor(world, BlockPos.ORIGIN), 10);
                                    } else {
                                        multiset.add(Blocks.STONE.defaultState().getMapColor(world, BlockPos.ORIGIN), 100);
                                    }

                                    e = 100.0;
                                } else {
                                    BlockPos.Mutable mutable = new BlockPos.Mutable();
                                    BlockPos.Mutable mutable2 = new BlockPos.Mutable();

                                    for (int y = 0; y < i; y++) {
                                        for (int z = 0; z < i; z++) {
                                            int ab = worldChunk.getHeight(HeightMap.Type.WORLD_SURFACE, y + u, z + v) + 1;
                                            BlockState blockState3;
                                            if (ab <= 1) {
                                                blockState3 = Blocks.BEDROCK.defaultState();
                                            } else {
                                                do {
                                                    mutable.set(chunkPos.getMinBlockPosX() + y + u, --ab, chunkPos.getMinBlockPosZ() + z + v);
                                                    blockState3 = worldChunk.getBlockState(mutable);
                                                } while (blockState3.getMapColor(world, mutable) == MapColor.AIR && ab > 0);

                                                if (ab > 0 && !blockState3.getFluidState().isEmpty()) {
                                                    int bb = ab - 1;
                                                    mutable2.set(mutable);

                                                    BlockState blockState2;
                                                    do {
                                                        mutable2.setY(bb--);
                                                        blockState2 = worldChunk.getBlockState(mutable2);
                                                        w++;
                                                    } while (bb > 0 && !blockState2.getFluidState().isEmpty());

                                                    blockState3 = this.getStateForFluid(world, blockState3, mutable);
                                                }
                                            }

                                            savedMapData.checkBanners(world, chunkPos.getMinBlockPosX() + y + u, chunkPos.getMinBlockPosZ() + z + v);
                                            e += (double)ab / (i * i);
                                            multiset.add(blockState3.getMapColor(world, mutable));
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

                                MapColor mapColor = Iterables.getFirst(Multisets.copyHighestCountFirst(multiset), MapColor.AIR);
                                if (mapColor == MapColor.WATER) {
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
                                    byte b = savedMapData.colors[o + p * 128];
                                    byte c = (byte)(mapColor.id * 4 + cb);
                                    if (b != c) {
                                        savedMapData.colors[o + p * 128] = c;
                                        savedMapData.markDirty(o, p);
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

    private BlockState getStateForFluid(World world, BlockState blockState, BlockPos blockPos) {
        FluidState fluidState = blockState.getFluidState();
        return !fluidState.isEmpty() && !Block.isFaceFull(blockState.getCollisionShape(world, blockPos), Direction.UP)
            ? fluidState.getLegacyBlockState()
            : blockState;
    }

    private static boolean isLand(Biome[] biomes, int i, int j, int k) {
        return biomes[j * i + k * i * 128 * i].getDepth() >= 0.0F;
    }

    public static void updateExplorationMap(World world, ItemStack itemStack) {
        SavedMapData savedMapData = getSavedMapData(itemStack, world);
        if (savedMapData != null) {
            if (world.dimension.getType() == savedMapData.dimension) {
                int i = 1 << savedMapData.scale;
                int j = savedMapData.centerX;
                int k = savedMapData.centerZ;
                Biome[] biomes = world.getChunkSource().getGenerator().getBiomeSource().getBiomes((j / i - 64) * i, (k / i - 64) * i, 128 * i, 128 * i, false);

                for (int l = 0; l < 128; l++) {
                    for (int m = 0; m < 128; m++) {
                        if (l > 0 && m > 0 && l < 127 && m < 127) {
                            Biome biome = biomes[l * i + m * i * 128 * i];
                            int n = 8;
                            if (isLand(biomes, i, l - 1, m - 1)) {
                                n--;
                            }

                            if (isLand(biomes, i, l - 1, m + 1)) {
                                n--;
                            }

                            if (isLand(biomes, i, l - 1, m)) {
                                n--;
                            }

                            if (isLand(biomes, i, l + 1, m - 1)) {
                                n--;
                            }

                            if (isLand(biomes, i, l + 1, m + 1)) {
                                n--;
                            }

                            if (isLand(biomes, i, l + 1, m)) {
                                n--;
                            }

                            if (isLand(biomes, i, l, m - 1)) {
                                n--;
                            }

                            if (isLand(biomes, i, l, m + 1)) {
                                n--;
                            }

                            int o = 3;
                            MapColor mapColor = MapColor.AIR;
                            if (biome.getDepth() < 0.0F) {
                                mapColor = MapColor.ORANGE;
                                if (n > 7 && m % 2 == 0) {
                                    o = (l + (int)(MathHelper.sin(m + 0.0F) * 7.0F)) / 8 % 5;
                                    if (o == 3) {
                                        o = 1;
                                    } else if (o == 4) {
                                        o = 0;
                                    }
                                } else if (n > 7) {
                                    mapColor = MapColor.AIR;
                                } else if (n > 5) {
                                    o = 1;
                                } else if (n > 3) {
                                    o = 0;
                                } else if (n > 1) {
                                    o = 0;
                                }
                            } else if (n > 0) {
                                mapColor = MapColor.BROWN;
                                if (n > 3) {
                                    o = 1;
                                } else {
                                    o = 3;
                                }
                            }

                            if (mapColor != MapColor.AIR) {
                                savedMapData.colors[l + m * 128] = (byte)(mapColor.id * 4 + o);
                                savedMapData.markDirty(l, m);
                            }
                        }
                    }
                }
            }
        }
    }

    @Override
    public void tick(ItemStack itemStack, World world, Entity entity, int i, boolean bl) {
        if (!world.isClient) {
            SavedMapData savedMapData = getSavedMapData(itemStack, world);
            if (savedMapData != null) {
                if (entity instanceof PlayerEntity) {
                    PlayerEntity playerEntity = (PlayerEntity)entity;
                    savedMapData.tickHolder(playerEntity, itemStack);
                }

                if (!savedMapData.f_40964241 && (bl || entity instanceof PlayerEntity && ((PlayerEntity)entity).getItemInOffHand() == itemStack)) {
                    this.update(world, entity, savedMapData);
                }
            }
        }
    }

    @Nullable
    @Override
    public Packet<?> getUpdatePacket(ItemStack itemStack, World world, PlayerEntity playerEntity) {
        return getSavedMapData(itemStack, world).createUpdatePacket(itemStack, world, playerEntity);
    }

    @Override
    public void onResult(ItemStack itemStack, World world, PlayerEntity playerEntity) {
        NbtCompound nbtCompound = itemStack.getNbt();
        if (nbtCompound != null && nbtCompound.contains("map_scale_direction", 99)) {
            scale(itemStack, world, nbtCompound.getInt("map_scale_direction"));
            nbtCompound.remove("map_scale_direction");
        }
    }

    protected static void scale(ItemStack itemStack, World world, int i) {
        SavedMapData savedMapData = getSavedMapData(itemStack, world);
        if (savedMapData != null) {
            create(
                itemStack,
                world,
                savedMapData.centerX,
                savedMapData.centerZ,
                MathHelper.clamp(savedMapData.scale + i, 0, 4),
                savedMapData.trackingPosition,
                savedMapData.unlimitedTracking,
                savedMapData.dimension
            );
        }
    }

    @Nullable
    public static ItemStack m_14127415(World world, ItemStack itemStack) {
        SavedMapData savedMapData = getSavedMapData(itemStack, world);
        if (savedMapData != null) {
            ItemStack itemStack2 = itemStack.copy();
            SavedMapData savedMapData2 = create(
                itemStack2, world, 0, 0, savedMapData.scale, savedMapData.trackingPosition, savedMapData.unlimitedTracking, savedMapData.dimension
            );
            savedMapData2.centerX = savedMapData.centerX;
            savedMapData2.centerZ = savedMapData.centerZ;
            savedMapData2.f_40964241 = true;
            savedMapData2.markDirty();
            System.arraycopy(savedMapData.colors, 0, savedMapData2.colors, 0, savedMapData.colors.length);
            return itemStack2;
        } else {
            return null;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack itemStack, @Nullable World world, List<Text> list, TooltipFlag tooltipFlag) {
        SavedMapData savedMapData = world == null ? null : getSavedMapData(itemStack, world);
        if (savedMapData != null && savedMapData.f_40964241) {
            list.add(new TranslatableText("filled_map.locked", getMapId(itemStack)).setFormatting(Formatting.GRAY));
        }

        if (tooltipFlag.isAdvanced()) {
            if (savedMapData != null) {
                list.add(new TranslatableText("filled_map.id", getMapId(itemStack)).setFormatting(Formatting.GRAY));
                list.add(new TranslatableText("filled_map.scale", 1 << savedMapData.scale).setFormatting(Formatting.GRAY));
                list.add(new TranslatableText("filled_map.level", savedMapData.scale, 4).setFormatting(Formatting.GRAY));
            } else {
                list.add(new TranslatableText("filled_map.unknown").setFormatting(Formatting.GRAY));
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static int getColor(ItemStack itemStack) {
        NbtCompound nbtCompound = itemStack.getNbt("display");
        if (nbtCompound != null && nbtCompound.contains("MapColor", 99)) {
            int i = nbtCompound.getInt("MapColor");
            return 0xFF000000 | i & 16777215;
        } else {
            return -12173266;
        }
    }

    @Override
    public InteractionResult useOn(ItemUseContext itemUseContext) {
        BlockState blockState = itemUseContext.getWorld().getBlockState(itemUseContext.getPos());
        if (blockState.is(BlockTags.BANNERS)) {
            if (!itemUseContext.world.isClient) {
                SavedMapData savedMapData = getSavedMapData(itemUseContext.getItem(), itemUseContext.getWorld());
                savedMapData.toggleBanner(itemUseContext.getWorld(), itemUseContext.getPos());
            }

            return InteractionResult.SUCCESS;
        } else {
            return super.useOn(itemUseContext);
        }
    }
}

