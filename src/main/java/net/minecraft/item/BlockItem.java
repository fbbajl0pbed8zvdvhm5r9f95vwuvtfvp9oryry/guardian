package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.World;

public class BlockItem extends Item {
    protected final Block block;
    @Environment(EnvType.CLIENT)
    private Texture field_6210;

    public BlockItem(Block var1) {
        this.block = var1;
    }

    public BlockItem setTranslationKey(String var1) {
        super.setTranslationKey(var1);
        return this;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_5463() {
        return this.block.method_4798() != null ? 1 : 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1) {
        return this.field_6210 != null ? this.field_6210 : this.block.getSideTexture(1);
    }

    @Override
    public boolean method_3355(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        Block var11 = var3.getBlock(var4, var5, var6);
        if (var11 == Blocks.SNOW_LAYER && (var3.getBlockData(var4, var5, var6) & 7) < 1) {
            var7 = 1;
        } else if (var11 != Blocks.VINE && var11 != Blocks.TALLGRASS && var11 != Blocks.DEADBUSH) {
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

        if (var5 == 255 && this.block.getMaterial().isSolid()) {
            return false;
        }

        if (var3.method_3602(this.block, var4, var5, var6, false, var7, var2, var1)) {
            int var12 = this.getMeta(var1.getData());
            int var13 = this.block.method_4185(var3, var4, var5, var6, var7, var8, var9, var10, var12);
            if (var3.setBlock(var4, var5, var6, this.block, var13, 3)) {
                if (var3.getBlock(var4, var5, var6) == this.block) {
                    this.block.onBreak(var3, var4, var5, var6, var2, var1);
                    this.block.method_4186(var3, var4, var5, var6, var13);
                }

                var3.playSound(
                    var4 + 0.5F,
                    var5 + 0.5F,
                    var6 + 0.5F,
                    this.block.soundGroup.getPlaceId(),
                    (this.block.soundGroup.getVolume() + 1.0F) / 2.0F,
                    this.block.soundGroup.getPitch() * 0.8F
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
        return this.block.getTranslationKey();
    }

    @Environment(EnvType.CLIENT)
    public boolean method_3463(World var1, int var2, int var3, int var4, int var5, PlayerEntity var6, ItemStack var7) {
        Block var8 = var1.getBlock(var2, var3, var4);
        if (var8 == Blocks.SNOW_LAYER) {
            var5 = 1;
        } else if (var8 != Blocks.VINE && var8 != Blocks.TALLGRASS && var8 != Blocks.DEADBUSH) {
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

        return var1.method_3602(this.block, var2, var3, var4, false, var5, null, var7);
    }

    @Override
    public String getTranslationKey() {
        return this.block.getTranslationKey();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ItemGroup getItemGroup() {
        return this.block.getItemGroup();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        this.block.appendItemStacks(var1, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        String var2 = this.block.method_4798();
        if (var2 != null) {
            this.field_6210 = var1.registerTexture(var2);
        }
    }
}

