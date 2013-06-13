package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.world.World;

public class CraftingTableBlock extends Block {
    @Environment(EnvType.CLIENT)
    private Sprite spriteSide;
    @Environment(EnvType.CLIENT)
    private Sprite spriteFront;

    protected CraftingTableBlock(int var1) {
        super(var1, Material.WOOD);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        if (var1 == 1) {
            return this.spriteSide;
        } else if (var1 == 0) {
            return Block.PLANKS.getSprite(var1);
        } else {
            return var1 != 2 && var1 != 4 ? this.sprite : this.spriteFront;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite(this.getSpriteName() + "_side");
        this.spriteSide = var1.registerSprite(this.getSpriteName() + "_top");
        this.spriteFront = var1.registerSprite(this.getSpriteName() + "_front");
    }

    @Override
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var1.isMultiplayer) {
            return true;
        }

        var5.openCraftingTableMenu(var2, var3, var4);
        return true;
    }
}

