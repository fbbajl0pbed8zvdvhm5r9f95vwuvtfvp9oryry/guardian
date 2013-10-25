package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.itemgroup.ItemGroup;

public class MelonBlock extends Block {
    @Environment(EnvType.CLIENT)
    private Texture field_5571;

    protected MelonBlock() {
        super(Material.PUMPKIN);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        return var1 != 1 && var1 != 0 ? this.side : this.field_5571;
    }

    @Override
    public Item method_398(int var1, Random var2, int var3) {
        return Items.MELON;
    }

    @Override
    public int getDropCount(Random var1) {
        return 3 + var1.nextInt(5);
    }

    @Override
    public int getBonusDrops(int var1, Random var2) {
        int var3 = this.getDropCount(var2) + var2.nextInt(1 + var1);
        if (var3 > 9) {
            var3 = 9;
        }

        return var3;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.side = var1.registerTexture(this.getTextureName() + "_side");
        this.field_5571 = var1.registerTexture(this.getTextureName() + "_top");
    }
}

