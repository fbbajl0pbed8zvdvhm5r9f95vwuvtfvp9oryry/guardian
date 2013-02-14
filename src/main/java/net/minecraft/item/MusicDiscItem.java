package net.minecraft.item;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.JukeboxBlock;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.world.World;

public class MusicDiscItem extends Item {
    private static final Map<String, MusicDiscItem> RECORD_TYPES = new HashMap<>();
    public final String record;

    protected MusicDiscItem(int var1, String var2) {
        super(var1);
        this.record = var2;
        this.maxStackSize = 1;
        this.setCreativeModeTab(CreativeModeTab.MISC);
        RECORD_TYPES.put(var2, this);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1) {
        return this.sprite;
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        if (var3.getBlock(var4, var5, var6) != Block.JUKEBOX.id || var3.getBlockMetadata(var4, var5, var6) != 0) {
            return false;
        }

        if (var3.isMultiplayer) {
            return true;
        }

        ((JukeboxBlock)Block.JUKEBOX).setRecord(var3, var4, var5, var6, var1);
        var3.doEvent(null, 1005, var4, var5, var6, this.id);
        var1.size--;
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack var1, PlayerEntity var2, List<String> var3, boolean var4) {
        var3.add(this.getDescription());
    }

    @Environment(EnvType.CLIENT)
    public String getDescription() {
        return "C418 - " + this.record;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Rarity getRarity(ItemStack var1) {
        return Rarity.RARE;
    }

    @Environment(EnvType.CLIENT)
    public static MusicDiscItem getByName(String var0) {
        return RECORD_TYPES.get(var0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite("record_" + this.record);
    }
}

