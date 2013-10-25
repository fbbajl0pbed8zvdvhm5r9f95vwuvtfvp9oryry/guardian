package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.World;

public class QuartzBlock extends Block {
    public static final String[] field_7481 = new String[]{"default", "chiseled", "lines"};
    private static final String[] field_5582 = new String[]{"side", "chiseled", "lines", null, null};
    @Environment(EnvType.CLIENT)
    private Texture[] field_5585;
    @Environment(EnvType.CLIENT)
    private Texture field_5586;
    @Environment(EnvType.CLIENT)
    private Texture field_5587;
    @Environment(EnvType.CLIENT)
    private Texture field_5583;
    @Environment(EnvType.CLIENT)
    private Texture field_5584;

    public QuartzBlock() {
        super(Material.STONE);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        if (var2 != 2 && var2 != 3 && var2 != 4) {
            if (var1 != 1 && (var1 != 0 || var2 != 1)) {
                if (var1 == 0) {
                    return this.field_5584;
                }

                if (var2 < 0 || var2 >= this.field_5585.length) {
                    var2 = 0;
                }

                return this.field_5585[var2];
            } else {
                return var2 == 1 ? this.field_5586 : this.field_5583;
            }
        } else if (var2 != 2 || var1 != 1 && var1 != 0) {
            if (var2 != 3 || var1 != 5 && var1 != 4) {
                return var2 != 4 || var1 != 2 && var1 != 3 ? this.field_5585[var2] : this.field_5587;
            } else {
                return this.field_5587;
            }
        } else {
            return this.field_5587;
        }
    }

    @Override
    public int method_4185(World var1, int var2, int var3, int var4, int var5, float var6, float var7, float var8, int var9) {
        if (var9 == 2) {
            switch (var5) {
                case 0:
                case 1:
                    var9 = 2;
                    break;
                case 2:
                case 3:
                    var9 = 4;
                    break;
                case 4:
                case 5:
                    var9 = 3;
            }
        }

        return var9;
    }

    @Override
    public int method_431(int var1) {
        return var1 != 3 && var1 != 4 ? var1 : 2;
    }

    @Override
    protected ItemStack method_448(int var1) {
        return var1 != 3 && var1 != 4 ? super.method_448(var1) : new ItemStack(Item.fromBlock(this), 1, 2);
    }

    @Override
    public int getBlockType() {
        return 39;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
        var3.add(new ItemStack(var1, 1, 2));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.field_5585 = new Texture[field_5582.length];

        for (int var2 = 0; var2 < this.field_5585.length; var2++) {
            if (field_5582[var2] == null) {
                this.field_5585[var2] = this.field_5585[var2 - 1];
            } else {
                this.field_5585[var2] = var1.registerTexture(this.getTextureName() + "_" + field_5582[var2]);
            }
        }

        this.field_5583 = var1.registerTexture(this.getTextureName() + "_" + "top");
        this.field_5586 = var1.registerTexture(this.getTextureName() + "_" + "chiseled_top");
        this.field_5587 = var1.registerTexture(this.getTextureName() + "_" + "lines_top");
        this.field_5584 = var1.registerTexture(this.getTextureName() + "_" + "bottom");
    }

    @Override
    public MaterialColor getMapColor(int var1) {
        return MaterialColor.QUARTZ;
    }
}

