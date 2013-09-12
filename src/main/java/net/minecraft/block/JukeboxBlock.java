package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.World;

public class JukeboxBlock extends BlockWithBlockEntity {
    @Environment(EnvType.CLIENT)
    private Sprite topSprite;

    protected JukeboxBlock() {
        super(Material.WOOD);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        return var1 == 1 ? this.topSprite : this.sprite;
    }

    @Override
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var1.getBlockMetadata(var2, var3, var4) == 0) {
            return false;
        }

        this.removeRecord(var1, var2, var3, var4);
        return true;
    }

    public void setRecord(World var1, int var2, int var3, int var4, ItemStack var5) {
        if (!var1.isMultiplayer) {
            JukeboxBlock__JukeboxBlockEntity var6 = (JukeboxBlock__JukeboxBlockEntity)var1.getBlockEntity(var2, var3, var4);
            if (var6 != null) {
                var6.setRecord(var5.copy());
                var1.setBlockMetadata(var2, var3, var4, 1, 2);
            }
        }
    }

    public void removeRecord(World var1, int var2, int var3, int var4) {
        if (!var1.isMultiplayer) {
            JukeboxBlock__JukeboxBlockEntity var5 = (JukeboxBlock__JukeboxBlockEntity)var1.getBlockEntity(var2, var3, var4);
            if (var5 != null) {
                ItemStack var6 = var5.getRecord();
                if (var6 != null) {
                    var1.doEvent(1005, var2, var3, var4, 0);
                    var1.playRecordMusic(null, var2, var3, var4);
                    var5.setRecord(null);
                    var1.setBlockMetadata(var2, var3, var4, 0, 2);
                    float var7 = 0.7F;
                    double var8 = var1.random.nextFloat() * var7 + (1.0F - var7) * 0.5;
                    double var10 = var1.random.nextFloat() * var7 + (1.0F - var7) * 0.2 + 0.6;
                    double var12 = var1.random.nextFloat() * var7 + (1.0F - var7) * 0.5;
                    ItemStack var14 = var6.copy();
                    ItemEntity var15 = new ItemEntity(var1, var2 + var8, var3 + var10, var4 + var12, var14);
                    var15.pickUpDelay = 10;
                    var1.addEntity(var15);
                }
            }
        }
    }

    @Override
    public void onRemoved(World var1, int var2, int var3, int var4, Block var5, int var6) {
        this.removeRecord(var1, var2, var3, var4);
        super.onRemoved(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public void dropItems(World var1, int var2, int var3, int var4, int var5, float var6, int var7) {
        if (!var1.isMultiplayer) {
            super.dropItems(var1, var2, var3, var4, var5, var6, 0);
        }
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new JukeboxBlock__JukeboxBlockEntity();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite(this.getSpriteName() + "_side");
        this.topSprite = var1.registerSprite(this.getSpriteName() + "_top");
    }

    @Override
    public boolean isAnalogSignalSource() {
        return true;
    }

    @Override
    public int getAnalogSignal(World var1, int var2, int var3, int var4, int var5) {
        ItemStack var6 = ((JukeboxBlock__JukeboxBlockEntity)var1.getBlockEntity(var2, var3, var4)).getRecord();
        return var6 == null ? 0 : Item.getId(var6.getItem()) + 1 - Item.getId(Items.RECORD_13);
    }
}

