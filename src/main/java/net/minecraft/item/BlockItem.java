package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.World;

public class BlockItem extends Item {
    private int blockItemId;
    @Environment(EnvType.CLIENT)
    private Texture field_6210;

    public BlockItem(int var1) {
        super(var1);
        this.blockItemId = var1 + 256;
    }

    public int method_3464() {
        return this.blockItemId;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_5463() {
        return Block.BLOCKS[this.blockItemId].method_4798() != null ? 1 : 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1) {
        return this.field_6210 != null ? this.field_6210 : Block.BLOCKS[this.blockItemId].getSideTexture(1);
    }

    @Override
    public boolean method_3355(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        int var11 = var3.getBlock(var4, var5, var6);
        if (var11 == Block.SNOW_LAYER.id && (var3.getBlockData(var4, var5, var6) & 7) < 1) {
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

        if (var1.count == 0) {
            return false;
        }

        if (!var2.method_4570(var4, var5, var6, var7, var1)) {
            return false;
        }

        if (var5 == 255 && Block.BLOCKS[this.blockItemId].material.isSolid()) {
            return false;
        }

        if (var3.method_3602(this.blockItemId, var4, var5, var6, false, var7, var2, var1)) {
            Block var12 = Block.BLOCKS[this.blockItemId];
            int var13 = this.getMeta(var1.getData());
            int var14 = Block.BLOCKS[this.blockItemId].method_4185(var3, var4, var5, var6, var7, var8, var9, var10, var13);
            if (var3.method_4721(var4, var5, var6, this.blockItemId, var14, 3)) {
                if (var3.getBlock(var4, var5, var6) == this.blockItemId) {
                    Block.BLOCKS[this.blockItemId].method_419(var3, var4, var5, var6, var2, var1);
                    Block.BLOCKS[this.blockItemId].method_4186(var3, var4, var5, var6, var14);
                }

                var3.playSound(
                    var4 + 0.5F,
                    var5 + 0.5F,
                    var6 + 0.5F,
                    var12.soundGroup.getPlaceId(),
                    (var12.soundGroup.getVolume() + 1.0F) / 2.0F,
                    var12.soundGroup.getPitch() * 0.8F
                );
                var1.count--;
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        return Block.BLOCKS[this.blockItemId].getTranslationKey();
    }

    @Environment(EnvType.CLIENT)
    public boolean method_3463(World var1, int var2, int var3, int var4, int var5, PlayerEntity var6, ItemStack var7) {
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

        return var1.method_3602(this.method_3464(), var2, var3, var4, false, var5, null, var7);
    }

    @Override
    public String getTranslationKey() {
        return Block.BLOCKS[this.blockItemId].getTranslationKey();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ItemGroup getItemGroup() {
        return Block.BLOCKS[this.blockItemId].getItemGroup();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void method_3345(int var1, ItemGroup var2, List var3) {
        Block.BLOCKS[this.blockItemId].appendItemStacks(var1, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        String var2 = Block.BLOCKS[this.blockItemId].method_4798();
        if (var2 != null) {
            this.field_6210 = var1.registerTexture(var2);
        }
    }
}

