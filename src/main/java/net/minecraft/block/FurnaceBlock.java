package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class FurnaceBlock extends BlockWithBlockEntity {
    private static final List MODEL_VARIANTS = Lists.newArrayList("north", "south", "west", "east");
    private final Random random = new Random();
    private final boolean lit;
    private static boolean ignoreBlockRemoval;
    @Environment(EnvType.CLIENT)
    private Sprite furnaceTopSprite;
    @Environment(EnvType.CLIENT)
    private Sprite furnaceFrontSprite;

    protected FurnaceBlock(boolean var1) {
        super(Material.STONE);
        this.lit = var1;
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Item.byBlock(Blocks.FURNACE);
    }

    @Override
    public void onAdded(World var1, BlockPos var2) {
        super.onAdded(var1, var2);
        this.updateFacing(var1, var2);
    }

    private void updateFacing(World var1, BlockPos var2) {
        if (!var1.isClient) {
            Block var3 = var1.getBlock(var2.north());
            Block var4 = var1.getBlock(var2.south());
            Block var5 = var1.getBlock(var2.west());
            Block var6 = var1.getBlock(var2.east());
            byte var7 = 3;
            if (var3.isOpaque() && !var4.isOpaque()) {
                var7 = 3;
            }

            if (var4.isOpaque() && !var3.isOpaque()) {
                var7 = 2;
            }

            if (var5.isOpaque() && !var6.isOpaque()) {
                var7 = 5;
            }

            if (var6.isOpaque() && !var5.isOpaque()) {
                var7 = 4;
            }

            var1.setBlockMetadata(var2, var7, 2);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        if (var1 == Direction.UP) {
            return this.furnaceTopSprite;
        } else if (var1 == Direction.DOWN) {
            return this.furnaceTopSprite;
        } else {
            return var1 != Direction.byId(var2) ? this.sprite : this.furnaceFrontSprite;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite("furnace_side");
        this.furnaceFrontSprite = var1.registerSprite(this.lit ? "furnace_front_on" : "furnace_front_off");
        this.furnaceTopSprite = var1.registerSprite("furnace_top");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, Random var3) {
        if (this.lit) {
            int var4 = var1.getBlockMetadata(var2);
            float var5 = var2.getX() + 0.5F;
            float var6 = var2.getY() + 0.0F + var3.nextFloat() * 6.0F / 16.0F;
            float var7 = var2.getZ() + 0.5F;
            float var8 = 0.52F;
            float var9 = var3.nextFloat() * 0.6F - 0.3F;
            if (var4 == 4) {
                var1.addParticle("smoke", var5 - var8, var6, var7 + var9, 0.0, 0.0, 0.0);
                var1.addParticle("flame", var5 - var8, var6, var7 + var9, 0.0, 0.0, 0.0);
            } else if (var4 == 5) {
                var1.addParticle("smoke", var5 + var8, var6, var7 + var9, 0.0, 0.0, 0.0);
                var1.addParticle("flame", var5 + var8, var6, var7 + var9, 0.0, 0.0, 0.0);
            } else if (var4 == 2) {
                var1.addParticle("smoke", var5 + var9, var6, var7 - var8, 0.0, 0.0, 0.0);
                var1.addParticle("flame", var5 + var9, var6, var7 - var8, 0.0, 0.0, 0.0);
            } else if (var4 == 3) {
                var1.addParticle("smoke", var5 + var9, var6, var7 + var8, 0.0, 0.0, 0.0);
                var1.addParticle("flame", var5 + var9, var6, var7 + var8, 0.0, 0.0, 0.0);
            }
        }
    }

    @Override
    public boolean use(World var1, BlockPos var2, PlayerEntity var3, Direction var4, float var5, float var6, float var7) {
        if (var1.isClient) {
            return true;
        }

        FurnaceBlockEntity var8 = (FurnaceBlockEntity)var1.getBlockEntity(var2);
        if (var8 != null) {
            var3.openChestMenu(var8);
        }

        return true;
    }

    public static void updateLitState(boolean var0, World var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        BlockEntity var4 = var1.getBlockEntity(var2);
        ignoreBlockRemoval = true;
        if (var0) {
            var1.setBlock(var2, Blocks.LIT_FURNACE);
        } else {
            var1.setBlock(var2, Blocks.FURNACE);
        }

        ignoreBlockRemoval = false;
        var1.setBlockMetadata(var2, var3, 2);
        if (var4 != null) {
            var4.cancelRemoval();
            var1.setBlockEntity(var2, var4);
        }
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new FurnaceBlockEntity();
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, LivingEntity var3, ItemStack var4) {
        int var5 = MathHelper.floor(var3.yaw * 4.0F / 360.0F + 0.5) & 3;
        if (var5 == 0) {
            var1.setBlockMetadata(var2, Direction.NORTH.getId(), 2);
        }

        if (var5 == 1) {
            var1.setBlockMetadata(var2, Direction.EAST.getId(), 2);
        }

        if (var5 == 2) {
            var1.setBlockMetadata(var2, Direction.SOUTH.getId(), 2);
        }

        if (var5 == 3) {
            var1.setBlockMetadata(var2, Direction.WEST.getId(), 2);
        }

        if (var4.hasCustomHoverName()) {
            ((FurnaceBlockEntity)var1.getBlockEntity(var2)).setCustomName(var4.getHoverName());
        }
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, Block var3, int var4) {
        if (!ignoreBlockRemoval) {
            FurnaceBlockEntity var5 = (FurnaceBlockEntity)var1.getBlockEntity(var2);
            if (var5 != null) {
                for (int var6 = 0; var6 < var5.getSize(); var6++) {
                    ItemStack var7 = var5.getItem(var6);
                    if (var7 != null) {
                        float var8 = this.random.nextFloat() * 0.8F + 0.1F;
                        float var9 = this.random.nextFloat() * 0.8F + 0.1F;
                        float var10 = this.random.nextFloat() * 0.8F + 0.1F;

                        while (var7.size > 0) {
                            int var11 = this.random.nextInt(21) + 10;
                            if (var11 > var7.size) {
                                var11 = var7.size;
                            }

                            var7.size -= var11;
                            ItemEntity var12 = new ItemEntity(
                                var1, var2.getX() + var8, var2.getY() + var9, var2.getZ() + var10, new ItemStack(var7.getItem(), var11, var7.getMetadata())
                            );
                            if (var7.hasNbt()) {
                                var12.getItem().setNbt((NbtCompound)var7.getNbt().copy());
                            }

                            float var13 = 0.05F;
                            var12.velocityX = this.random.nextGaussian() * var13;
                            var12.velocityY = this.random.nextGaussian() * var13 + 0.2F;
                            var12.velocityZ = this.random.nextGaussian() * var13;
                            var1.addEntity(var12);
                        }
                    }
                }

                var1.updateNeighborComparators(var2, var3);
            }
        }

        super.onRemoved(var1, var2, var3, var4);
    }

    @Override
    public boolean isAnalogSignalSource() {
        return true;
    }

    @Override
    public int getAnalogSignal(World var1, BlockPos var2, int var3) {
        return InventoryMenu.getAnalogSignal((Inventory)var1.getBlockEntity(var2));
    }

    @Override
    public int getRenderType() {
        return 43;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Item.byBlock(Blocks.FURNACE);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataForRendering() {
        return Direction.SOUTH.getId();
    }
}

