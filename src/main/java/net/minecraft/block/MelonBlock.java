package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.Direction;

public class MelonBlock extends Block {
    @Environment(EnvType.CLIENT)
    private Sprite topSprite;

    protected MelonBlock() {
        super(Material.PUMPKIN);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        return var1 != Direction.UP && var1 != Direction.DOWN ? this.sprite : this.topSprite;
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Items.MELON;
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 3 + var1.nextInt(5);
    }

    @Override
    public int getDropCount(int var1, Random var2) {
        int var3 = this.getBaseDropCount(var2) + var2.nextInt(1 + var1);
        if (var3 > 9) {
            var3 = 9;
        }

        return var3;
    }

    @Override
    public int getRenderType() {
        return 43;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite(this.getSpriteName() + "_side");
        this.topSprite = var1.registerSprite(this.getSpriteName() + "_top");
    }
}

