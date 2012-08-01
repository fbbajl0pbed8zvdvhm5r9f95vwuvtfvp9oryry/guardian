package net.minecraft.block;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.NoteBlockBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.world.World;

public class NoteBlock extends BlockWithBlockEntity {
    public NoteBlock(int var1) {
        super(var1, 74, Material.WOOD);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public int getSprite(int var1) {
        return this.sprite;
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, int var5) {
        if (var5 > 0) {
            boolean var6 = var1.hasNeighborSignal(var2, var3, var4);
            NoteBlockBlockEntity var7 = (NoteBlockBlockEntity)var1.getBlockEntity(var2, var3, var4);
            if (var7 != null && var7.powered != var6) {
                if (var6) {
                    var7.playNote(var1, var2, var3, var4);
                }

                var7.powered = var6;
            }
        }
    }

    @Override
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var1.isMultiplayer) {
            return true;
        }

        NoteBlockBlockEntity var10 = (NoteBlockBlockEntity)var1.getBlockEntity(var2, var3, var4);
        if (var10 != null) {
            var10.tunePitch();
            var10.playNote(var1, var2, var3, var4);
        }

        return true;
    }

    @Override
    public void startMining(World var1, int var2, int var3, int var4, PlayerEntity var5) {
        if (!var1.isMultiplayer) {
            NoteBlockBlockEntity var6 = (NoteBlockBlockEntity)var1.getBlockEntity(var2, var3, var4);
            if (var6 != null) {
                var6.playNote(var1, var2, var3, var4);
            }
        }
    }

    @Override
    public BlockEntity createBlockEntity(World var1) {
        return new NoteBlockBlockEntity();
    }

    @Override
    public void doEvent(World var1, int var2, int var3, int var4, int var5, int var6) {
        float var7 = (float)Math.pow(2.0, (var6 - 12) / 12.0);
        String var8 = "harp";
        if (var5 == 1) {
            var8 = "bd";
        }

        if (var5 == 2) {
            var8 = "snare";
        }

        if (var5 == 3) {
            var8 = "hat";
        }

        if (var5 == 4) {
            var8 = "bassattack";
        }

        var1.playSound(var2 + 0.5, var3 + 0.5, var4 + 0.5, "note." + var8, 3.0F, var7);
        var1.addParticle("note", var2 + 0.5, var3 + 1.2, var4 + 0.5, var6 / 24.0, 0.0, 0.0);
    }
}

