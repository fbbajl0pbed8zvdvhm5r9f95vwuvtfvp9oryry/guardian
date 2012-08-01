package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.EggEntity;
import net.minecraft.entity.projectile.ExperienceBottleEntity;
import net.minecraft.entity.projectile.PotionEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.entity.projectile.SnowballEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.item.BucketItem;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.MinecartItem;
import net.minecraft.item.PotionItem;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class DispenserBlock extends BlockWithBlockEntity {
    private Random random = new Random();

    protected DispenserBlock(int var1) {
        super(var1, Material.STONE);
        this.sprite = 45;
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public int getTickRate() {
        return 4;
    }

    @Override
    public int getDropItem(int var1, Random var2, int var3) {
        return Block.DISPENSER.id;
    }

    @Override
    public void onAdded(World var1, int var2, int var3, int var4) {
        super.onAdded(var1, var2, var3, var4);
        this.updateFacing(var1, var2, var3, var4);
    }

    private void updateFacing(World var1, int var2, int var3, int var4) {
        if (!var1.isMultiplayer) {
            int var5 = var1.getBlock(var2, var3, var4 - 1);
            int var6 = var1.getBlock(var2, var3, var4 + 1);
            int var7 = var1.getBlock(var2 - 1, var3, var4);
            int var8 = var1.getBlock(var2 + 1, var3, var4);
            byte var9 = 3;
            if (Block.IS_SOLID_RENDER[var5] && !Block.IS_SOLID_RENDER[var6]) {
                var9 = 3;
            }

            if (Block.IS_SOLID_RENDER[var6] && !Block.IS_SOLID_RENDER[var5]) {
                var9 = 2;
            }

            if (Block.IS_SOLID_RENDER[var7] && !Block.IS_SOLID_RENDER[var8]) {
                var9 = 5;
            }

            if (Block.IS_SOLID_RENDER[var8] && !Block.IS_SOLID_RENDER[var7]) {
                var9 = 4;
            }

            var1.setBlockMetadata(var2, var3, var4, var9);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getSprite(WorldView var1, int var2, int var3, int var4, int var5) {
        if (var5 == 1) {
            return this.sprite + 17;
        }

        if (var5 == 0) {
            return this.sprite + 17;
        }

        int var6 = var1.getBlockMetadata(var2, var3, var4);
        return var5 == var6 ? this.sprite + 1 : this.sprite;
    }

    @Override
    public int getSprite(int var1) {
        if (var1 == 1) {
            return this.sprite + 17;
        } else if (var1 == 0) {
            return this.sprite + 17;
        } else {
            return var1 == 3 ? this.sprite + 1 : this.sprite;
        }
    }

    @Override
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var1.isMultiplayer) {
            return true;
        }

        DispenserBlockEntity var10 = (DispenserBlockEntity)var1.getBlockEntity(var2, var3, var4);
        if (var10 != null) {
            var5.openDispenserMenu(var10);
        }

        return true;
    }

    private void dispense(World var1, int var2, int var3, int var4, Random var5) {
        int var6 = var1.getBlockMetadata(var2, var3, var4);
        byte var9 = 0;
        byte var10 = 0;
        if (var6 == 3) {
            var10 = 1;
        } else if (var6 == 2) {
            var10 = -1;
        } else if (var6 == 5) {
            var9 = 1;
        } else {
            var9 = -1;
        }

        DispenserBlockEntity var11 = (DispenserBlockEntity)var1.getBlockEntity(var2, var3, var4);
        if (var11 != null) {
            int var12 = var11.pickNonEmptySlot();
            if (var12 < 0) {
                var1.doEvent(1001, var2, var3, var4, 0);
            } else {
                double var13 = var2 + var9 * 0.6 + 0.5;
                double var15 = var3 + 0.5;
                double var17 = var4 + var10 * 0.6 + 0.5;
                ItemStack var19 = var11.getItem(var12);
                int var20 = dispense(var11, var1, var19, var5, var2, var3, var4, var9, var10, var13, var15, var17);
                if (var20 == 1) {
                    var11.removeItem(var12, 1);
                } else if (var20 == 0) {
                    var19 = var11.removeItem(var12, 1);
                    dispenseItem(var1, var19, var5, 6, var9, var10, var13, var15, var17);
                    var1.doEvent(1000, var2, var3, var4, 0);
                }

                var1.doEvent(2000, var2, var3, var4, var9 + 1 + (var10 + 1) * 3);
            }
        }
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, int var5) {
        if (var5 > 0 && Block.BY_ID[var5].isSignalSource()) {
            boolean var6 = var1.hasNeighborSignal(var2, var3, var4) || var1.hasNeighborSignal(var2, var3 + 1, var4);
            if (var6) {
                var1.scheduleTick(var2, var3, var4, this.id, this.getTickRate());
            }
        }
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        if (!var1.isMultiplayer && (var1.hasNeighborSignal(var2, var3, var4) || var1.hasNeighborSignal(var2, var3 + 1, var4))) {
            this.dispense(var1, var2, var3, var4, var5);
        }
    }

    @Override
    public BlockEntity createBlockEntity(World var1) {
        return new DispenserBlockEntity();
    }

    @Override
    public void onPlaced(World var1, int var2, int var3, int var4, MobEntity var5) {
        int var6 = MathHelper.floor(var5.yaw * 4.0F / 360.0F + 0.5) & 3;
        if (var6 == 0) {
            var1.setBlockMetadata(var2, var3, var4, 2);
        }

        if (var6 == 1) {
            var1.setBlockMetadata(var2, var3, var4, 5);
        }

        if (var6 == 2) {
            var1.setBlockMetadata(var2, var3, var4, 3);
        }

        if (var6 == 3) {
            var1.setBlockMetadata(var2, var3, var4, 4);
        }
    }

    @Override
    public void onRemoved(World var1, int var2, int var3, int var4, int var5, int var6) {
        DispenserBlockEntity var7 = (DispenserBlockEntity)var1.getBlockEntity(var2, var3, var4);
        if (var7 != null) {
            for (int var8 = 0; var8 < var7.getSize(); var8++) {
                ItemStack var9 = var7.getItem(var8);
                if (var9 != null) {
                    float var10 = this.random.nextFloat() * 0.8F + 0.1F;
                    float var11 = this.random.nextFloat() * 0.8F + 0.1F;
                    float var12 = this.random.nextFloat() * 0.8F + 0.1F;

                    while (var9.size > 0) {
                        int var13 = this.random.nextInt(21) + 10;
                        if (var13 > var9.size) {
                            var13 = var9.size;
                        }

                        var9.size -= var13;
                        ItemEntity var14 = new ItemEntity(var1, var2 + var10, var3 + var11, var4 + var12, new ItemStack(var9.id, var13, var9.getMetadata()));
                        if (var9.hasNbt()) {
                            var14.item.setNbt((NbtCompound)var9.getNbt().copy());
                        }

                        float var15 = 0.05F;
                        var14.velocityX = (float)this.random.nextGaussian() * var15;
                        var14.velocityY = (float)this.random.nextGaussian() * var15 + 0.2F;
                        var14.velocityZ = (float)this.random.nextGaussian() * var15;
                        var1.addEntity(var14);
                    }
                }
            }
        }

        super.onRemoved(var1, var2, var3, var4, var5, var6);
    }

    private static void dispenseItem(World var0, ItemStack var1, Random var2, int var3, int var4, int var5, double var6, double var8, double var10) {
        ItemEntity var12 = new ItemEntity(var0, var6, var8 - 0.3, var10, var1);
        double var13 = var2.nextDouble() * 0.1 + 0.2;
        var12.velocityX = var4 * var13;
        var12.velocityY = 0.2F;
        var12.velocityZ = var5 * var13;
        var12.velocityX = var12.velocityX + var2.nextGaussian() * 0.0075F * var3;
        var12.velocityY = var12.velocityY + var2.nextGaussian() * 0.0075F * var3;
        var12.velocityZ = var12.velocityZ + var2.nextGaussian() * 0.0075F * var3;
        var0.addEntity(var12);
    }

    private static int dispense(
        DispenserBlockEntity var0,
        World var1,
        ItemStack var2,
        Random var3,
        int var4,
        int var5,
        int var6,
        int var7,
        int var8,
        double var9,
        double var11,
        double var13
    ) {
        float var15 = 1.1F;
        byte var16 = 6;
        if (var2.id == Item.ARROW.id) {
            ArrowEntity var35 = new ArrowEntity(var1, var9, var11, var13);
            var35.shoot(var7, 0.1F, var8, var15, var16);
            var35.pickup = 1;
            var1.addEntity(var35);
            var1.doEvent(1002, var4, var5, var6, 0);
            return 1;
        }

        if (var2.id == Item.EGG.id) {
            EggEntity var34 = new EggEntity(var1, var9, var11, var13);
            var34.thrown(var7, 0.1F, var8, var15, var16);
            var1.addEntity(var34);
            var1.doEvent(1002, var4, var5, var6, 0);
            return 1;
        }

        if (var2.id == Item.SNOWBALL.id) {
            SnowballEntity var33 = new SnowballEntity(var1, var9, var11, var13);
            var33.thrown(var7, 0.1F, var8, var15, var16);
            var1.addEntity(var33);
            var1.doEvent(1002, var4, var5, var6, 0);
            return 1;
        }

        if (var2.id == Item.POTION.id && PotionItem.isSplashPotion(var2.getMetadata())) {
            PotionEntity var32 = new PotionEntity(var1, var9, var11, var13, var2.getMetadata());
            var32.thrown(var7, 0.1F, var8, var15 * 1.25F, var16 * 0.5F);
            var1.addEntity(var32);
            var1.doEvent(1002, var4, var5, var6, 0);
            return 1;
        }

        if (var2.id == Item.EXPERIENCE_BOTTLE.id) {
            ExperienceBottleEntity var31 = new ExperienceBottleEntity(var1, var9, var11, var13);
            var31.thrown(var7, 0.1F, var8, var15 * 1.25F, var16 * 0.5F);
            var1.addEntity(var31);
            var1.doEvent(1002, var4, var5, var6, 0);
            return 1;
        }

        if (var2.id == Item.SPAWN_EGG.id) {
            SpawnEggItem.spawnEntity(var1, var2.getMetadata(), var9 + var7 * 0.3, var11 - 0.3, var13 + var8 * 0.3);
            var1.doEvent(1002, var4, var5, var6, 0);
            return 1;
        }

        if (var2.id == Item.FIRE_CHARGE.id) {
            SmallFireballEntity var30 = new SmallFireballEntity(
                var1,
                var9 + var7 * 0.3,
                var11,
                var13 + var8 * 0.3,
                var7 + var3.nextGaussian() * 0.05,
                var3.nextGaussian() * 0.05,
                var8 + var3.nextGaussian() * 0.05
            );
            var1.addEntity(var30);
            var1.doEvent(1009, var4, var5, var6, 0);
            return 1;
        }

        if (var2.id == Item.LAVA_BUCKET.id || var2.id == Item.WATER_BUCKET.id) {
            BucketItem var29 = (BucketItem)var2.getItem();
            if (var29.place(var1, var4, var5, var6, var4 + var7, var5, var6 + var8)) {
                var2.id = Item.BUCKET.id;
                var2.size = 1;
                return 2;
            } else {
                return 0;
            }
        } else if (var2.id == Item.BUCKET.id) {
            int var28 = var4 + var7;
            int var18 = var6 + var8;
            Material var19 = var1.getMaterial(var28, var5, var18);
            int var20 = var1.getBlockMetadata(var28, var5, var18);
            if (var19 == Material.WATER && var20 == 0) {
                var1.setBlock(var28, var5, var18, 0);
                if (--var2.size == 0) {
                    var2.id = Item.WATER_BUCKET.id;
                    var2.size = 1;
                } else if (var0.insertItem(new ItemStack(Item.WATER_BUCKET)) < 0) {
                    dispenseItem(var1, new ItemStack(Item.WATER_BUCKET), var3, 6, var7, var8, var9, var11, var13);
                }

                return 2;
            } else if (var19 == Material.LAVA && var20 == 0) {
                var1.setBlock(var28, var5, var18, 0);
                if (--var2.size == 0) {
                    var2.id = Item.LAVA_BUCKET.id;
                    var2.size = 1;
                } else if (var0.insertItem(new ItemStack(Item.LAVA_BUCKET)) < 0) {
                    dispenseItem(var1, new ItemStack(Item.LAVA_BUCKET), var3, 6, var7, var8, var9, var11, var13);
                }

                return 2;
            } else {
                return 0;
            }
        } else if (var2.getItem() instanceof MinecartItem) {
            var9 = var4 + (var7 < 0 ? var7 * 0.8 : var7 * 1.8F) + Math.abs(var8) * 0.5F;
            var13 = var6 + (var8 < 0 ? var8 * 0.8 : var8 * 1.8F) + Math.abs(var7) * 0.5F;
            if (RailBlock.isRail(var1, var4 + var7, var5, var6 + var8)) {
                var11 = var5 + 0.5F;
            } else {
                if (!var1.isAir(var4 + var7, var5, var6 + var8) || !RailBlock.isRail(var1, var4 + var7, var5 - 1, var6 + var8)) {
                    return 0;
                }

                var11 = var5 - 0.5F;
            }

            MinecartEntity var27 = new MinecartEntity(var1, var9, var11, var13, ((MinecartItem)var2.getItem()).type);
            var1.addEntity(var27);
            var1.doEvent(1000, var4, var5, var6, 0);
            return 1;
        } else if (var2.id == Item.BOAT.id) {
            var9 = var4 + (var7 < 0 ? var7 * 0.8 : var7 * 1.8F) + Math.abs(var8) * 0.5F;
            var13 = var6 + (var8 < 0 ? var8 * 0.8 : var8 * 1.8F) + Math.abs(var7) * 0.5F;
            if (var1.getMaterial(var4 + var7, var5, var6 + var8) == Material.WATER) {
                var11 = var5 + 1.0F;
            } else {
                if (!var1.isAir(var4 + var7, var5, var6 + var8) || var1.getMaterial(var4 + var7, var5 - 1, var6 + var8) != Material.WATER) {
                    return 0;
                }

                var11 = var5;
            }

            BoatEntity var17 = new BoatEntity(var1, var9, var11, var13);
            var1.addEntity(var17);
            var1.doEvent(1000, var4, var5, var6, 0);
            return 1;
        } else {
            return 0;
        }
    }
}

