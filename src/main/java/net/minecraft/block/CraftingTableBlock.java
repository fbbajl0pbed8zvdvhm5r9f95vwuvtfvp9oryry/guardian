package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class CraftingTableBlock extends Block {
    @Environment(EnvType.CLIENT)
    private Sprite spriteSide;
    @Environment(EnvType.CLIENT)
    private Sprite spriteFront;

    protected CraftingTableBlock() {
        super(Material.WOOD);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        if (var1 == Direction.UP) {
            return this.spriteSide;
        } else if (var1 == Direction.DOWN) {
            return Blocks.PLANKS.getSprite(var1);
        } else {
            return var1 != Direction.NORTH && var1 != Direction.WEST ? this.sprite : this.spriteFront;
        }
    }

    @Override
    public int getRenderType() {
        return 43;
    }

    @Override
    public boolean use(World var1, BlockPos var2, PlayerEntity var3, Direction var4, float var5, float var6, float var7) {
        if (var1.isClient) {
            return true;
        }

        var3.openMenu(new CraftingTableBlock__MenuProvider(var1, var2));
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite(this.getSpriteName() + "_side");
        this.spriteSide = var1.registerSprite(this.getSpriteName() + "_top");
        this.spriteFront = var1.registerSprite(this.getSpriteName() + "_front");
    }
}

