package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.EnchantingTableBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class EnchantingTableBlock extends BlockWithBlockEntity {
    @Environment(EnvType.CLIENT)
    private Sprite topSprite;
    @Environment(EnvType.CLIENT)
    private Sprite bottomSprite;

    protected EnchantingTableBlock(int var1) {
        super(var1, Material.STONE);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.75F, 1.0F);
        this.setOpacity(0);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, int var2, int var3, int var4, Random var5) {
        super.randomDisplayTick(var1, var2, var3, var4, var5);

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

                            var1.addParticle(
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
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public BlockEntity createBlockEntity(World var1) {
        return new EnchantingTableBlockEntity();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        if (var1 == 0) {
            return this.bottomSprite;
        } else {
            return var1 == 1 ? this.topSprite : this.sprite;
        }
    }

    @Override
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var1.isMultiplayer) {
            return true;
        }

        EnchantingTableBlockEntity var10 = (EnchantingTableBlockEntity)var1.getBlockEntity(var2, var3, var4);
        var5.openEnchantingTableMenu(var2, var3, var4, var10.hasCustomName() ? var10.getCustomName() : null);
        return true;
    }

    @Override
    public void onPlaced(World var1, int var2, int var3, int var4, LivingEntity var5, ItemStack var6) {
        super.onPlaced(var1, var2, var3, var4, var5, var6);
        if (var6.hasCustomHoverName()) {
            ((EnchantingTableBlockEntity)var1.getBlockEntity(var2, var3, var4)).setCustomName(var6.getHoverName());
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite(this.getSpriteName() + "_" + "side");
        this.topSprite = var1.registerSprite(this.getSpriteName() + "_" + "top");
        this.bottomSprite = var1.registerSprite(this.getSpriteName() + "_" + "bottom");
    }
}

