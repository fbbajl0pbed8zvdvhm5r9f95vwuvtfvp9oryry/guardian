package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.world.World;

public class BlockItem extends Item {
    private int block;
    @Environment(EnvType.CLIENT)
    private Sprite blockSprite;

    public BlockItem(int var1) {
        super(var1);
        this.block = var1 + 256;
    }

    public int getBlock() {
        return this.block;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getAtlasType() {
        return Block.BY_ID[this.block].getItemSpriteName() != null ? 1 : 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1) {
        return this.blockSprite != null ? this.blockSprite : Block.BY_ID[this.block].getSprite(1);
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        int var11 = var3.getBlock(var4, var5, var6);
        if (var11 == Block.SNOW_LAYER.id && (var3.getBlockMetadata(var4, var5, var6) & 7) < 1) {
            var7 = 1;
        } else if (var11 != Block.VINE.id && var11 != Block.TALLGRASS.id && var11 != Block.DEADBUSH.id) {
            if (var7 == 0) {
                var5--;
            }

            if (var7 == 1) {
                var5++;
            }

            if (var7 == 2) {
                var6--;
            }

            if (var7 == 3) {
                var6++;
            }

            if (var7 == 4) {
                var4--;
            }

            if (var7 == 5) {
                var4++;
            }
        }

        if (var1.size == 0) {
            return false;
        }

        if (!var2.canUseItemOn(var4, var5, var6, var7, var1)) {
            return false;
        }

        if (var5 == 255 && Block.BY_ID[this.block].material.isSolid()) {
            return false;
        }

        if (var3.canPlace(this.block, var4, var5, var6, false, var7, var2, var1)) {
            Block var12 = Block.BY_ID[this.block];
            int var13 = this.getBlockMetadata(var1.getMetadata());
            int var14 = Block.BY_ID[this.block].getPlacementMetadata(var3, var4, var5, var6, var7, var8, var9, var10, var13);
            if (var3.setBlockWithMetadata(var4, var5, var6, this.block, var14, 3)) {
                if (var3.getBlock(var4, var5, var6) == this.block) {
                    Block.BY_ID[this.block].onPlaced(var3, var4, var5, var6, var2, var1);
                    Block.BY_ID[this.block].onPlaced(var3, var4, var5, var6, var14);
                }

                var3.playSound(
                    var4 + 0.5F, var5 + 0.5F, var6 + 0.5F, var12.sounds.getPlacing(), (var12.sounds.getVolume() + 1.0F) / 2.0F, var12.sounds.getPitch() * 0.8F
                );
                var1.size--;
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        return Block.BY_ID[this.block].getTranslationKey();
    }

    @Environment(EnvType.CLIENT)
    public boolean onPlace(World var1, int var2, int var3, int var4, int var5, PlayerEntity var6, ItemStack var7) {
        int var8 = var1.getBlock(var2, var3, var4);
        if (var8 == Block.SNOW_LAYER.id) {
            var5 = 1;
        } else if (var8 != Block.VINE.id && var8 != Block.TALLGRASS.id && var8 != Block.DEADBUSH.id) {
            if (var5 == 0) {
                var3--;
            }

            if (var5 == 1) {
                var3++;
            }

            if (var5 == 2) {
                var4--;
            }

            if (var5 == 3) {
                var4++;
            }

            if (var5 == 4) {
                var2--;
            }

            if (var5 == 5) {
                var2++;
            }
        }

        return var1.canPlace(this.getBlock(), var2, var3, var4, false, var5, null, var7);
    }

    @Override
    public String getTranslationKey() {
        return Block.BY_ID[this.block].getTranslationKey();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public CreativeModeTab getCreativeModeTab() {
        return Block.BY_ID[this.block].getCreativeModeTab();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(int var1, CreativeModeTab var2, List<ItemStack> var3) {
        Block.BY_ID[this.block].addToCreativeMenu(var1, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        String var2 = Block.BY_ID[this.block].getItemSpriteName();
        if (var2 != null) {
            this.blockSprite = var1.registerSprite(var2);
        }
    }
}

