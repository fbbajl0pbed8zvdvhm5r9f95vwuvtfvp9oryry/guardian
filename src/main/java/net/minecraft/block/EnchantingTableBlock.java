package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.EnchantingTableBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.World;

public class EnchantingTableBlock extends BlockWithEntity {
    @Environment(EnvType.CLIENT)
    private Texture field_5547;
    @Environment(EnvType.CLIENT)
    private Texture field_5548;

    protected EnchantingTableBlock(int var1) {
        super(var1, Material.STONE);
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.75F, 1.0F);
        this.method_462(0);
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void spawnParticles(World var1, int var2, int var3, int var4, Random var5) {
        super.spawnParticles(var1, var2, var3, var4, var5);

        for (int var6 = var2 - 2; var6 <= var2 + 2; var6++) {
            for (int var7 = var4 - 2; var7 <= var4 + 2; var7++) {
                if (var6 > var2 - 2 && var6 < var2 + 2 && var7 == var4 - 1) {
                    var7 = var4 + 2;
                }

                if (var5.nextInt(16) == 0) {
                    for (int var8 = var3; var8 <= var3 + 1; var8++) {
                        if (var1.getBlock(var6, var8, var7) == Block.BOOKSHELF.id) {
                            if (!var1.isAir((var6 - var2) / 2 + var2, var8, (var7 - var4) / 2 + var4)) {
                                break;
                            }

                            var1.spawnParticle(
                                "enchantmenttable",
                                var2 + 0.5,
                                var3 + 2.0,
                                var4 + 0.5,
                                var6 - var2 + var5.nextFloat() - 0.5,
                                var8 - var3 - var5.nextFloat() - 1.0F,
                                var7 - var4 + var5.nextFloat() - 0.5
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
    public BlockEntity createBlockEntity(World var1) {
        return new EnchantingTableBlockEntity();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        if (var1 == 0) {
            return this.field_5548;
        } else {
            return var1 == 1 ? this.field_5547 : this.side;
        }
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var1.isClient) {
            return true;
        }

        EnchantingTableBlockEntity var10 = (EnchantingTableBlockEntity)var1.getBlockEntity(var2, var3, var4);
        var5.method_3198(var2, var3, var4, var10.method_4815() ? var10.method_4813() : null);
        return true;
    }

    @Override
    public void onBreak(World var1, int var2, int var3, int var4, LivingEntity var5, ItemStack var6) {
        super.onBreak(var1, var2, var3, var4, var5, var6);
        if (var6.hasCustomName()) {
            ((EnchantingTableBlockEntity)var1.getBlockEntity(var2, var3, var4)).setCustomName(var6.getCustomName());
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.side = var1.registerTexture(this.getTextureName() + "_" + "side");
        this.field_5547 = var1.registerTexture(this.getTextureName() + "_" + "top");
        this.field_5548 = var1.registerTexture(this.getTextureName() + "_" + "bottom");
    }
}

