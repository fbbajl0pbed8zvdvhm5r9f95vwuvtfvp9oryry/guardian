package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.World;

public class CraftingTableBlock extends Block {
    @Environment(EnvType.CLIENT)
    private Texture top;
    @Environment(EnvType.CLIENT)
    private Texture front;

    protected CraftingTableBlock(int var1) {
        super(var1, Material.WOOD);
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        if (var1 == 1) {
            return this.top;
        } else if (var1 == 0) {
            return Block.PLANKS.getSideTexture(var1);
        } else {
            return var1 != 2 && var1 != 4 ? this.side : this.front;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.side = var1.registerTexture(this.getTextureName() + "_side");
        this.top = var1.registerTexture(this.getTextureName() + "_top");
        this.front = var1.registerTexture(this.getTextureName() + "_front");
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var1.isClient) {
            return true;
        }

        var5.method_3173(var2, var3, var4);
        return true;
    }
}

