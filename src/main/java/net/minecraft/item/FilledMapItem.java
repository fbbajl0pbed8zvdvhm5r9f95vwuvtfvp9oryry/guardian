package net.minecraft.item;

import com.google.common.collect.HashMultiset;
import com.google.common.collect.Iterables;
import com.google.common.collect.Multiset;
import com.google.common.collect.Multisets;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.DirtBlock;
import net.minecraft.block.StoneBlock;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.map.SavedMapData;

public class FilledMapItem extends NetworkSyncedItem {
    protected FilledMapItem() {
        this.setHasCustomData(true);
    }

    public static ItemStack of(World world, double d, double e, byte b, boolean bl, boolean bl2) {
        ItemStack itemStack = new ItemStack(Items.FILLED_MAP, 1, world.getSavedDataCount("map"));
        String string = "map_" + itemStack.getMetadata();
        SavedMapData savedMapData = new SavedMapData(string);
        world.setSavedData(string, savedMapData);
        savedMapData.scale = b;
        savedMapData.updateCenter(d, e, savedMapData.scale);
        savedMapData.dimension = (byte)world.dimension.getType().getId();
        savedMapData.trackingPosition = bl;
        savedMapData.unlimitedTracking = bl2;
        savedMapData.markDirty();
        return itemStack;
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public static SavedMapData getMapData(int i, World world) {
        String string = "map_" + i;
        return (SavedMapData)world.loadSavedData(SavedMapData.class, string);
    }

    @Nullable
    public SavedMapData getSavedMapData(ItemStack itemStack, World world) {
        String string = "map_" + itemStack.getMetadata();
        SavedMapData savedMapData = (SavedMapData)world.loadSavedData(SavedMapData.class, string);
        if (savedMapData == null && !world.isClient) {
            itemStack.setDamage(world.getSavedDataCount("map"));
            string = "map_" + itemStack.getMetadata();
            savedMapData = new SavedMapData(string);
            savedMapData.scale = 3;
            savedMapData.updateCenter(world.getData().getSpawnX(), world.getData().getSpawnZ(), savedMapData.scale);
            savedMapData.dimension = (byte)world.dimension.getType().getId();
            savedMapData.markDirty();
            world.setSavedData(string, savedMapData);
        }

        return savedMapData;
    }

    public void update(World world, Entity entity, SavedMapData savedMapData) {
        if (world.dimension.getType().getId() == savedMapData.dimension && entity instanceof PlayerEntity) {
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
                            Multiset<MapColor> multiset = HashMultiset.create();
                            WorldChunk worldChunk = world.getChunk(new BlockPos(s, 0, t));
                            if (!worldChunk.isEmpty()) {
                                int u = s & 15;
                                int v = t & 15;
                                int w = 0;
                                double e = 0.0;
                                if (world.dimension.hasCeiling()) {
                                    int x = s + t * 231871;
                                    x = x * x * 31287121 + x * 11;
                                    if ((x >> 20 & 1) == 0) {
                                        multiset.add(
                                            Blocks.DIRT.defaultState().set(DirtBlock.VARIANT, DirtBlock.Variant.DIRT).getMapColor(world, BlockPos.ORIGIN), 10
                                        );
                                    } else {
                                        multiset.add(
                                            Blocks.STONE.defaultState().set(StoneBlock.VARIANT, StoneBlock.Variant.STONE).getMapColor(world, BlockPos.ORIGIN),
                                            100
                                        );
                                    }

                                    e = 100.0;
                                } else {
                                    BlockPos.Mutable mutable = new BlockPos.Mutable();

                                    for (int y = 0; y < i; y++) {
                                        for (int z = 0; z < i; z++) {
                                            int ab = worldChunk.getHeight(y + u, z + v) + 1;
                                            BlockState blockState = Blocks.AIR.defaultState();
                                            if (ab <= 1) {
                                                blockState = Blocks.BEDROCK.defaultState();
                                            } else {
                                                do {
                                                    blockState = worldChunk.getBlockState(y + u, --ab, z + v);
                                                    mutable.set((worldChunk.chunkX << 4) + y + u, ab, (worldChunk.chunkZ << 4) + z + v);
                                                } while (blockState.getMapColor(world, mutable) == MapColor.AIR && ab > 0);

                                                if (ab > 0 && blockState.getMaterial().isLiquid()) {
                                                    int bb = ab - 1;

                                                    BlockState blockState2;
                                                    do {
                                                        blockState2 = worldChunk.getBlockState(y + u, bb--, z + v);
                                                        w++;
                                                    } while (bb > 0 && blockState2.getMaterial().isLiquid());
                                                }
                                            }

                                            e += (double)ab / (i * i);
                                            multiset.add(blockState.getMapColor(world, mutable));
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

    public static void updateExplorationMap(World world, ItemStack itemStack) {
        if (itemStack.getItem() == Items.FILLED_MAP) {
            SavedMapData savedMapData = Items.FILLED_MAP.getSavedMapData(itemStack, world);
            if (savedMapData != null) {
                if (world.dimension.getType().getId() == savedMapData.dimension) {
                    int i = 1 << savedMapData.scale;
                    int j = savedMapData.centerX;
                    int k = savedMapData.centerZ;
                    Biome[] biomes = world.getBiomeSource().getBiomes(null, (j / i - 64) * i, (k / i - 64) * i, 128 * i, 128 * i, false);

                    for (int l = 0; l < 128; l++) {
                        for (int m = 0; m < 128; m++) {
                            int n = l * i;
                            int o = m * i;
                            Biome biome = biomes[n + o * 128 * i];
                            MapColor mapColor = MapColor.AIR;
                            int p = 3;
                            int q = 8;
                            if (l > 0 && m > 0 && l < 127 && m < 127) {
                                if (biomes[(l - 1) * i + (m - 1) * i * 128 * i].getDepth() >= 0.0F) {
                                    q--;
                                }

                                if (biomes[(l - 1) * i + (m + 1) * i * 128 * i].getDepth() >= 0.0F) {
                                    q--;
                                }

                                if (biomes[(l - 1) * i + m * i * 128 * i].getDepth() >= 0.0F) {
                                    q--;
                                }

                                if (biomes[(l + 1) * i + (m - 1) * i * 128 * i].getDepth() >= 0.0F) {
                                    q--;
                                }

                                if (biomes[(l + 1) * i + (m + 1) * i * 128 * i].getDepth() >= 0.0F) {
                                    q--;
                                }

                                if (biomes[(l + 1) * i + m * i * 128 * i].getDepth() >= 0.0F) {
                                    q--;
                                }

                                if (biomes[l * i + (m - 1) * i * 128 * i].getDepth() >= 0.0F) {
                                    q--;
                                }

                                if (biomes[l * i + (m + 1) * i * 128 * i].getDepth() >= 0.0F) {
                                    q--;
                                }

                                if (biome.getDepth() < 0.0F) {
                                    mapColor = MapColor.ORANGE;
                                    if (q > 7 && m % 2 == 0) {
                                        p = (l + (int)(MathHelper.sin(m + 0.0F) * 7.0F)) / 8 % 5;
                                        if (p == 3) {
                                            p = 1;
                                        } else if (p == 4) {
                                            p = 0;
                                        }
                                    } else if (q > 7) {
                                        mapColor = MapColor.AIR;
                                    } else if (q > 5) {
                                        p = 1;
                                    } else if (q > 3) {
                                        p = 0;
                                    } else if (q > 1) {
                                        p = 0;
                                    }
                                } else if (q > 0) {
                                    mapColor = MapColor.BROWN;
                                    if (q > 3) {
                                        p = 1;
                                    } else {
                                        p = 3;
                                    }
                                }
                            }

                            if (mapColor != MapColor.AIR) {
                                savedMapData.colors[l + m * 128] = (byte)(mapColor.id * 4 + p);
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
            SavedMapData savedMapData = this.getSavedMapData(itemStack, world);
            if (entity instanceof PlayerEntity) {
                PlayerEntity playerEntity = (PlayerEntity)entity;
                savedMapData.tickHolder(playerEntity, itemStack);
            }

            if (bl || entity instanceof PlayerEntity && ((PlayerEntity)entity).getItemInOffHand() == itemStack) {
                this.update(world, entity, savedMapData);
            }
        }
    }

    @Nullable
    @Override
    public Packet<?> getUpdatePacket(ItemStack itemStack, World world, PlayerEntity playerEntity) {
        return this.getSavedMapData(itemStack, world).createUpdatePacket(itemStack, world, playerEntity);
    }

    @Override
    public void onResult(ItemStack itemStack, World world, PlayerEntity playerEntity) {
        NbtCompound nbtCompound = itemStack.getNbt();
        if (nbtCompound != null) {
            if (nbtCompound.contains("map_scale_direction", 99)) {
                scale(itemStack, world, nbtCompound.getInt("map_scale_direction"));
                nbtCompound.remove("map_scale_direction");
            } else if (nbtCompound.getBoolean("map_tracking_position")) {
                trackPosition(itemStack, world);
                nbtCompound.remove("map_tracking_position");
            }
        }
    }

    protected static void scale(ItemStack itemStack, World world, int i) {
        SavedMapData savedMapData = Items.FILLED_MAP.getSavedMapData(itemStack, world);
        itemStack.setDamage(world.getSavedDataCount("map"));
        SavedMapData savedMapData2 = new SavedMapData("map_" + itemStack.getMetadata());
        if (savedMapData != null) {
            savedMapData2.scale = (byte)MathHelper.clamp(savedMapData.scale + i, 0, 4);
            savedMapData2.trackingPosition = savedMapData.trackingPosition;
            savedMapData2.updateCenter(savedMapData.centerX, savedMapData.centerZ, savedMapData2.scale);
            savedMapData2.dimension = savedMapData.dimension;
            savedMapData2.markDirty();
            world.setSavedData("map_" + itemStack.getMetadata(), savedMapData2);
        }
    }

    protected static void trackPosition(ItemStack itemStack, World world) {
        SavedMapData savedMapData = Items.FILLED_MAP.getSavedMapData(itemStack, world);
        itemStack.setDamage(world.getSavedDataCount("map"));
        SavedMapData savedMapData2 = new SavedMapData("map_" + itemStack.getMetadata());
        savedMapData2.trackingPosition = true;
        if (savedMapData != null) {
            savedMapData2.centerX = savedMapData.centerX;
            savedMapData2.centerZ = savedMapData.centerZ;
            savedMapData2.scale = savedMapData.scale;
            savedMapData2.dimension = savedMapData.dimension;
            savedMapData2.markDirty();
            world.setSavedData("map_" + itemStack.getMetadata(), savedMapData2);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack itemStack, @Nullable World world, List<String> list, TooltipFlag tooltipFlag) {
        if (tooltipFlag.isAdvanced()) {
            SavedMapData savedMapData = world == null ? null : this.getSavedMapData(itemStack, world);
            if (savedMapData != null) {
                list.add(I18n.translate("filled_map.scale", 1 << savedMapData.scale));
                list.add(I18n.translate("filled_map.level", savedMapData.scale, 4));
            } else {
                list.add(I18n.translate("filled_map.unknown"));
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
}

