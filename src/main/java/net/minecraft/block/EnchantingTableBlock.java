package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.EnchantingTableBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class EnchantingTableBlock extends BlockWithEntity {
    protected EnchantingTableBlock() {
        super(Material.STONE, MaterialColor.RED);
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.75F, 1.0F);
        this.setOpacity(0);
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        super.randomDisplayTick(var1, var2, var3, var4);

        for (int var5 = -2; var5 <= 2; var5++) {
            for (int var6 = -2; var6 <= 2; var6++) {
                if (var5 > -2 && var5 < 2 && var6 == -1) {
                    var6 = 2;
                }

                if (var4.nextInt(16) == 0) {
                    for (int var7 = 0; var7 <= 1; var7++) {
                        BlockPos var8 = var2.add(var5, var7, var6);
                        if (var1.getBlockState(var8).getBlock() == Blocks.BOOKSHELF) {
                            if (!var1.isAir(var2.add(var5 / 2, 0, var6 / 2))) {
                                break;
                            }

                            var1.addParticle(
                                ParticleType.ENCHANTMENT_TABLE,
                                var2.getX() + 0.5,
                                var2.getY() + 2.0,
                                var2.getZ() + 0.5,
                                var5 + var4.nextFloat() - 0.5,
                                var7 - var4.nextFloat() - 1.0F,
                                var6 + var4.nextFloat() - 0.5
                            );
                        }
                    }
                }
            }
        }
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public int getBlockType() {
        return 3;
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new EnchantingTableBlockEntity();
    }

    @Override
    public boolean onUse(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (var1.isClient) {
            return true;
        }

        BlockEntity var9 = var1.getBlockEntity(var2);
        if (var9 instanceof EnchantingTableBlockEntity) {
            var4.openHandledScreen((EnchantingTableBlockEntity)var9);
        }

        return true;
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, BlockState var3, LivingEntity var4, ItemStack var5) {
        super.onPlaced(var1, var2, var3, var4, var5);
        if (var5.hasCustomName()) {
            BlockEntity var6 = var1.getBlockEntity(var2);
            if (var6 instanceof EnchantingTableBlockEntity) {
                ((EnchantingTableBlockEntity)var6).setCustomName(var5.getCustomName());
            }
        }
    }
}

