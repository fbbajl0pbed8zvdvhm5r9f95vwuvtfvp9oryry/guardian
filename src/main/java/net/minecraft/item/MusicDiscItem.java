package net.minecraft.item;

import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.JukeboxBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.stat.Stats;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.Rarity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class MusicDiscItem extends Item {
    private static final Map records = Maps.newHashMap();
    public final String recordType;

    protected MusicDiscItem(String var1) {
        this.recordType = var1;
        this.maxCount = 1;
        this.setItemGroup(ItemGroup.MISC);
        records.put("records." + var1, this);
    }

    @Override
    public boolean use(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        BlockState var9 = var3.getBlockState(var4);
        if (var9.getBlock() != Blocks.JUKEBOX || (Boolean)var9.get(JukeboxBlock.HAS_RECORD)) {
            return false;
        }

        if (var3.isClient) {
            return true;
        }

        ((JukeboxBlock)Blocks.JUKEBOX).setRecord(var3, var4, var9, var1);
        var3.syncWorldEvent(null, 1005, var4, Item.getRawId(this));
        var1.count--;
        var2.incrementStat(Stats.RECORD_PLAYED);
        return true;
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

    @Override
    public Rarity getRarity(ItemStack var1) {
        return Rarity.RARE;
    }

    @Environment(EnvType.CLIENT)
    public static MusicDiscItem getByName(String var0) {
        return (MusicDiscItem)records.get(var0);
    }
}

