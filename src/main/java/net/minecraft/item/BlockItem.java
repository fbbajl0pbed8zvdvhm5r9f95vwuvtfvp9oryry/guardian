package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class BlockItem extends Item {
    protected final Block block;
    @Environment(EnvType.CLIENT)
    private Sprite blockSprite;

    public BlockItem(Block var1) {
        this.block = var1;
    }

    public BlockItem setKey(String var1) {
        super.setKey(var1);
        return this;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getAtlasType() {
        return this.block.getItemSpriteName() != null ? 1 : 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1) {
        return this.blockSprite != null ? this.blockSprite : this.block.getSprite(Direction.UP);
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        Block var9 = var3.getBlock(var4);
        if (var9 == Blocks.SNOW_LAYER && (var3.getBlockMetadata(var4) & 7) < 1) {
            var5 = Direction.UP;
        } else if (var9 != Blocks.VINE && var9 != Blocks.TALLGRASS && var9 != Blocks.DEADBUSH) {
            var4 = var4.offset(var5);
        }

        if (var1.size == 0) {
            return false;
        }

        if (!var2.canUseItemOn(var4, var5, var1)) {
            return false;
        }

        if (var4.getY() == 255 && this.block.getMaterial().isSolid()) {
            return false;
        }

        if (var3.canPlace(this.block, var4, false, var5, null, var1)) {
            int var10 = this.getBlockMetadata(var1.getMetadata());
            int var11 = this.block.getPlacementMetadata(var3, var4, var5, var6, var7, var8, var10);
            if (var3.setBlockWithMetadata(var4, this.block, var11, 3)) {
                if (var3.getBlock(var4) == this.block) {
                    this.block.onPlaced(var3, var4, var2, var1);
                    this.block.onPlaced(var3, var4, var11);
                }

                var3.playSound(
                    var4.getX() + 0.5F,
                    var4.getY() + 0.5F,
                    var4.getZ() + 0.5F,
                    this.block.sounds.getPlacing(),
                    (this.block.sounds.getVolume() + 1.0F) / 2.0F,
                    this.block.sounds.getPitch() * 0.8F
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
        return this.block.getTranslationKey();
    }

    @Environment(EnvType.CLIENT)
    public boolean onPlace(World var1, BlockPos var2, Direction var3, PlayerEntity var4, ItemStack var5) {
        Block var6 = var1.getBlock(var2);
        if (var6 == Blocks.SNOW_LAYER) {
            var3 = Direction.UP;
        } else if (var6 != Blocks.VINE && var6 != Blocks.TALLGRASS && var6 != Blocks.DEADBUSH) {
            var2 = var2.offset(var3);
        }

        return var1.canPlace(this.block, var2, false, var3, null, var5);
    }

    @Override
    public String getTranslationKey() {
        return this.block.getTranslationKey();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public CreativeModeTab getCreativeModeTab() {
        return this.block.getCreativeModeTab();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        this.block.addToCreativeMenu(var1, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        String var2 = this.block.getItemSpriteName();
        if (var2 != null) {
            this.blockSprite = var1.registerSprite(var2);
        }
    }
}

