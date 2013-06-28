package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.OcelotEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.DoubleInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class ChestBlock extends BlockWithEntity {
    private final Random field_273 = new Random();
    /**
     * 0 = normal
     * 1 = trapped
     */
    public final int type;

    protected ChestBlock(int var1, int var2) {
        super(var1, Material.WOOD);
        this.type = var2;
        this.setItemGroup(ItemGroup.DECORATIONS);
        this.setBoundingBox(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.875F, 0.9375F);
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getBlockType() {
        return 22;
    }

    @Override
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        if (var1.getBlock(var2, var3, var4 - 1) == this.id) {
            this.setBoundingBox(0.0625F, 0.0F, 0.0F, 0.9375F, 0.875F, 0.9375F);
        } else if (var1.getBlock(var2, var3, var4 + 1) == this.id) {
            this.setBoundingBox(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.875F, 1.0F);
        } else if (var1.getBlock(var2 - 1, var3, var4) == this.id) {
            this.setBoundingBox(0.0F, 0.0F, 0.0625F, 0.9375F, 0.875F, 0.9375F);
        } else if (var1.getBlock(var2 + 1, var3, var4) == this.id) {
            this.setBoundingBox(0.0625F, 0.0F, 0.0625F, 1.0F, 0.875F, 0.9375F);
        } else {
            this.setBoundingBox(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.875F, 0.9375F);
        }
    }

    @Override
    public void breakNaturally(World var1, int var2, int var3, int var4) {
        super.breakNaturally(var1, var2, var3, var4);
        this.method_287(var1, var2, var3, var4);
        int var5 = var1.getBlock(var2, var3, var4 - 1);
        int var6 = var1.getBlock(var2, var3, var4 + 1);
        int var7 = var1.getBlock(var2 - 1, var3, var4);
        int var8 = var1.getBlock(var2 + 1, var3, var4);
        if (var5 == this.id) {
            this.method_287(var1, var2, var3, var4 - 1);
        }

        if (var6 == this.id) {
            this.method_287(var1, var2, var3, var4 + 1);
        }

        if (var7 == this.id) {
            this.method_287(var1, var2 - 1, var3, var4);
        }

        if (var8 == this.id) {
            this.method_287(var1, var2 + 1, var3, var4);
        }
    }

    @Override
    public void onBreak(World var1, int var2, int var3, int var4, LivingEntity var5, ItemStack var6) {
        int var7 = var1.getBlock(var2, var3, var4 - 1);
        int var8 = var1.getBlock(var2, var3, var4 + 1);
        int var9 = var1.getBlock(var2 - 1, var3, var4);
        int var10 = var1.getBlock(var2 + 1, var3, var4);
        byte var11 = 0;
        int var12 = MathHelper.floor(var5.yaw * 4.0F / 360.0F + 0.5) & 3;
        if (var12 == 0) {
            var11 = 2;
        }

        if (var12 == 1) {
            var11 = 5;
        }

        if (var12 == 2) {
            var11 = 3;
        }

        if (var12 == 3) {
            var11 = 4;
        }

        if (var7 != this.id && var8 != this.id && var9 != this.id && var10 != this.id) {
            var1.method_4718(var2, var3, var4, var11, 3);
        } else {
            if ((var7 == this.id || var8 == this.id) && (var11 == 4 || var11 == 5)) {
                if (var7 == this.id) {
                    var1.method_4718(var2, var3, var4 - 1, var11, 3);
                } else {
                    var1.method_4718(var2, var3, var4 + 1, var11, 3);
                }

                var1.method_4718(var2, var3, var4, var11, 3);
            }

            if ((var9 == this.id || var10 == this.id) && (var11 == 2 || var11 == 3)) {
                if (var9 == this.id) {
                    var1.method_4718(var2 - 1, var3, var4, var11, 3);
                } else {
                    var1.method_4718(var2 + 1, var3, var4, var11, 3);
                }

                var1.method_4718(var2, var3, var4, var11, 3);
            }
        }

        if (var6.hasCustomName()) {
            ((ChestBlockEntity)var1.getBlockEntity(var2, var3, var4)).setTranslationKeyName(var6.getCustomName());
        }
    }

    public void method_287(World var1, int var2, int var3, int var4) {
        if (!var1.isClient) {
            int var5 = var1.getBlock(var2, var3, var4 - 1);
            int var6 = var1.getBlock(var2, var3, var4 + 1);
            int var7 = var1.getBlock(var2 - 1, var3, var4);
            int var8 = var1.getBlock(var2 + 1, var3, var4);
            byte var9 = 4;
            if (var5 == this.id || var6 == this.id) {
                int var14 = var1.getBlock(var2 - 1, var3, var5 == this.id ? var4 - 1 : var4 + 1);
                int var15 = var1.getBlock(var2 + 1, var3, var5 == this.id ? var4 - 1 : var4 + 1);
                var9 = 5;
                int var17 = -1;
                if (var5 == this.id) {
                    var17 = var1.getBlockData(var2, var3, var4 - 1);
                } else {
                    var17 = var1.getBlockData(var2, var3, var4 + 1);
                }

                if (var17 == 4) {
                    var9 = 4;
                }

                if ((Block.field_493[var7] || Block.field_493[var14]) && !Block.field_493[var8] && !Block.field_493[var15]) {
                    var9 = 5;
                }

                if ((Block.field_493[var8] || Block.field_493[var15]) && !Block.field_493[var7] && !Block.field_493[var14]) {
                    var9 = 4;
                }
            } else if (var7 != this.id && var8 != this.id) {
                var9 = 3;
                if (Block.field_493[var5] && !Block.field_493[var6]) {
                    var9 = 3;
                }

                if (Block.field_493[var6] && !Block.field_493[var5]) {
                    var9 = 2;
                }

                if (Block.field_493[var7] && !Block.field_493[var8]) {
                    var9 = 5;
                }

                if (Block.field_493[var8] && !Block.field_493[var7]) {
                    var9 = 4;
                }
            } else {
                int var10 = var1.getBlock(var7 == this.id ? var2 - 1 : var2 + 1, var3, var4 - 1);
                int var11 = var1.getBlock(var7 == this.id ? var2 - 1 : var2 + 1, var3, var4 + 1);
                var9 = 3;
                int var12 = -1;
                if (var7 == this.id) {
                    var12 = var1.getBlockData(var2 - 1, var3, var4);
                } else {
                    var12 = var1.getBlockData(var2 + 1, var3, var4);
                }

                if (var12 == 2) {
                    var9 = 2;
                }

                if ((Block.field_493[var5] || Block.field_493[var10]) && !Block.field_493[var6] && !Block.field_493[var11]) {
                    var9 = 3;
                }

                if ((Block.field_493[var6] || Block.field_493[var11]) && !Block.field_493[var5] && !Block.field_493[var10]) {
                    var9 = 2;
                }
            }

            var1.method_4718(var2, var3, var4, var9, 3);
        }
    }

    @Override
    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        int var5 = 0;
        if (var1.getBlock(var2 - 1, var3, var4) == this.id) {
            var5++;
        }

        if (var1.getBlock(var2 + 1, var3, var4) == this.id) {
            var5++;
        }

        if (var1.getBlock(var2, var3, var4 - 1) == this.id) {
            var5++;
        }

        if (var1.getBlock(var2, var3, var4 + 1) == this.id) {
            var5++;
        }

        if (var5 > 1) {
            return false;
        } else if (this.method_288(var1, var2 - 1, var3, var4)) {
            return false;
        } else if (this.method_288(var1, var2 + 1, var3, var4)) {
            return false;
        } else {
            return this.method_288(var1, var2, var3, var4 - 1) ? false : !this.method_288(var1, var2, var3, var4 + 1);
        }
    }

    private boolean method_288(World var1, int var2, int var3, int var4) {
        if (var1.getBlock(var2, var3, var4) != this.id) {
            return false;
        } else if (var1.getBlock(var2 - 1, var3, var4) == this.id) {
            return true;
        } else if (var1.getBlock(var2 + 1, var3, var4) == this.id) {
            return true;
        } else {
            return var1.getBlock(var2, var3, var4 - 1) == this.id ? true : var1.getBlock(var2, var3, var4 + 1) == this.id;
        }
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, int var5) {
        super.onNeighborUpdate(var1, var2, var3, var4, var5);
        ChestBlockEntity var6 = (ChestBlockEntity)var1.getBlockEntity(var2, var3, var4);
        if (var6 != null) {
            var6.resetBlock();
        }
    }

    @Override
    public void method_411(World var1, int var2, int var3, int var4, int var5, int var6) {
        ChestBlockEntity var7 = (ChestBlockEntity)var1.getBlockEntity(var2, var3, var4);
        if (var7 != null) {
            for (int var8 = 0; var8 < var7.getInvSize(); var8++) {
                ItemStack var9 = var7.getInvStack(var8);
                if (var9 != null) {
                    float var10 = this.field_273.nextFloat() * 0.8F + 0.1F;
                    float var11 = this.field_273.nextFloat() * 0.8F + 0.1F;
                    float var12 = this.field_273.nextFloat() * 0.8F + 0.1F;

                    while (var9.count > 0) {
                        int var13 = this.field_273.nextInt(21) + 10;
                        if (var13 > var9.count) {
                            var13 = var9.count;
                        }

                        var9.count -= var13;
                        ItemEntity var14 = new ItemEntity(var1, var2 + var10, var3 + var11, var4 + var12, new ItemStack(var9.id, var13, var9.getData()));
                        float var15 = 0.05F;
                        var14.velocityX = (float)this.field_273.nextGaussian() * var15;
                        var14.velocityY = (float)this.field_273.nextGaussian() * var15 + 0.2F;
                        var14.velocityZ = (float)this.field_273.nextGaussian() * var15;
                        if (var9.hasNbt()) {
                            var14.method_4548().setNbt((NbtCompound)var9.getNbt().copy());
                        }

                        var1.spawnEntity(var14);
                    }
                }
            }

            var1.method_4725(var2, var3, var4, var5);
        }

        super.method_411(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var1.isClient) {
            return true;
        }

        Inventory var10 = this.method_4746(var1, var2, var3, var4);
        if (var10 != null) {
            var5.openInventory(var10);
        }

        return true;
    }

    public Inventory method_4746(World var1, int var2, int var3, int var4) {
        Inventory var5 = (ChestBlockEntity)var1.getBlockEntity(var2, var3, var4);
        if (var5 == null) {
            return null;
        }

        if (var1.isBlockSolid(var2, var3 + 1, var4)) {
            return null;
        }

        if (method_289(var1, var2, var3, var4)) {
            return null;
        }

        if (var1.getBlock(var2 - 1, var3, var4) != this.id || !var1.isBlockSolid(var2 - 1, var3 + 1, var4) && !method_289(var1, var2 - 1, var3, var4)) {
            if (var1.getBlock(var2 + 1, var3, var4) != this.id || !var1.isBlockSolid(var2 + 1, var3 + 1, var4) && !method_289(var1, var2 + 1, var3, var4)) {
                if (var1.getBlock(var2, var3, var4 - 1) != this.id || !var1.isBlockSolid(var2, var3 + 1, var4 - 1) && !method_289(var1, var2, var3, var4 - 1)) {
                    if (var1.getBlock(var2, var3, var4 + 1) != this.id
                        || !var1.isBlockSolid(var2, var3 + 1, var4 + 1) && !method_289(var1, var2, var3, var4 + 1)) {
                        if (var1.getBlock(var2 - 1, var3, var4) == this.id) {
                            var5 = new DoubleInventory("container.chestDouble", (ChestBlockEntity)var1.getBlockEntity(var2 - 1, var3, var4), var5);
                        }

                        if (var1.getBlock(var2 + 1, var3, var4) == this.id) {
                            var5 = new DoubleInventory("container.chestDouble", var5, (ChestBlockEntity)var1.getBlockEntity(var2 + 1, var3, var4));
                        }

                        if (var1.getBlock(var2, var3, var4 - 1) == this.id) {
                            var5 = new DoubleInventory("container.chestDouble", (ChestBlockEntity)var1.getBlockEntity(var2, var3, var4 - 1), var5);
                        }

                        if (var1.getBlock(var2, var3, var4 + 1) == this.id) {
                            var5 = new DoubleInventory("container.chestDouble", var5, (ChestBlockEntity)var1.getBlockEntity(var2, var3, var4 + 1));
                        }

                        return var5;
                    } else {
                        return null;
                    }
                } else {
                    return null;
                }
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    @Override
    public BlockEntity createBlockEntity(World var1) {
        return new ChestBlockEntity();
    }

    @Override
    public boolean emitsRedstonePower() {
        return this.type == 1;
    }

    @Override
    public int getWeakRedstonePower(BlockView var1, int var2, int var3, int var4, int var5) {
        if (!this.emitsRedstonePower()) {
            return 0;
        }

        int var6 = ((ChestBlockEntity)var1.getBlockEntity(var2, var3, var4)).viewerCount;
        return MathHelper.clamp(var6, 0, 15);
    }

    @Override
    public int getStrongRedstonePower(BlockView var1, int var2, int var3, int var4, int var5) {
        return var5 == 1 ? this.getWeakRedstonePower(var1, var2, var3, var4, var5) : 0;
    }

    private static boolean method_289(World var0, int var1, int var2, int var3) {
        for (OcelotEntity var5 : var0.getEntitiesInBox(OcelotEntity.class, Box.getLocalPool().getOrCreate(var1, var2 + 1, var3, var1 + 1, var2 + 2, var3 + 1))) {
            OcelotEntity var6 = var5;
            if (var6.isSitting()) {
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean hasComparatorOutput() {
        return true;
    }

    @Override
    public int method_4793(World var1, int var2, int var3, int var4, int var5) {
        return ScreenHandler.calculateComparatorOutput(this.method_4746(var1, var2, var3, var4));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.side = var1.registerTexture("planks_oak");
    }
}

