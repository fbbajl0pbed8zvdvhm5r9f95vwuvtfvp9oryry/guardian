package net.minecraft.item;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.JukeboxBlock;
import net.minecraft.client.Texture;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.Rarity;
import net.minecraft.world.World;

public class MusicDiscItem extends Item {
    private static final Map records = new HashMap();
    public final String recordType;

    protected MusicDiscItem(String var1) {
        this.recordType = var1;
        this.maxCount = 1;
        this.setItemGroup(ItemGroup.MISC);
        records.put(var1, this);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1) {
        return this.texture;
    }

    @Override
    public boolean method_3355(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        if (var3.getBlock(var4, var5, var6) != Blocks.JUKEBOX || var3.getBlockData(var4, var5, var6) != 0) {
            return false;
        }

        if (var3.isClient) {
            return true;
        }

        ((JukeboxBlock)Blocks.JUKEBOX).method_369(var3, var4, var5, var6, var1);
        var3.dispatchEvent(null, 1005, var4, var5, var6, Item.getRawId(this));
        var1.count--;
        return true;
    }

    @Override
    public Rarity getRarity(ItemStack var1) {
        return Rarity.RARE;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendTooltip(ItemStack var1, PlayerEntity var2, List var3, boolean var4) {
        var3.add(this.getDescription());
    }

    @Environment(EnvType.CLIENT)
    public String getDescription() {
        return CommonI18n.translate("item.record." + this.recordType + ".desc");
    }

    @Environment(EnvType.CLIENT)
    public static MusicDiscItem getByName(String var0) {
        return (MusicDiscItem)records.get(var0);
    }
}

