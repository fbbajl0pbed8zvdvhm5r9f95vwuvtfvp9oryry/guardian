package net.minecraft.item;

import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.JukeboxBlock;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.locale.I18n;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class MusicDiscItem extends Item {
    private static final Map RECORD_TYPES = Maps.newHashMap();
    public final String record;

    protected MusicDiscItem(String var1) {
        this.record = var1;
        this.maxStackSize = 1;
        this.setCreativeModeTab(CreativeModeTab.MISC);
        RECORD_TYPES.put(var1, this);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1) {
        return this.sprite;
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        if (var3.getBlock(var4) != Blocks.JUKEBOX || var3.getBlockMetadata(var4) != 0) {
            return false;
        }

        if (var3.isClient) {
            return true;
        }

        ((JukeboxBlock)Blocks.JUKEBOX).setRecord(var3, var4, var1);
        var3.doEvent(null, 1005, var4, Item.getId(this));
        var1.size--;
        return true;
    }

    @Override
    public Rarity getRarity(ItemStack var1) {
        return Rarity.RARE;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack var1, PlayerEntity var2, List var3, boolean var4) {
        var3.add(this.getDescription());
    }

    @Environment(EnvType.CLIENT)
    public String getDescription() {
        return I18n.translate("item.record." + this.record + ".desc");
    }

    @Environment(EnvType.CLIENT)
    public static MusicDiscItem getByName(String var0) {
        return (MusicDiscItem)RECORD_TYPES.get(var0);
    }
}

