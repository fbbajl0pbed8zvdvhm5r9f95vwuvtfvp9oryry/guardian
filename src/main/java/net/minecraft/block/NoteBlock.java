package net.minecraft.block;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.NoteBlockBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.World;

public class NoteBlock extends BlockWithEntity {
    public NoteBlock(int var1) {
        super(var1, 74, Material.WOOD);
        this.setItemGroup(ItemGroup.REDSTONE);
    }

    @Override
    public int method_395(int var1) {
        return this.field_439;
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, int var5) {
        if (var5 > 0) {
            boolean var6 = var1.isAnyFacePowered(var2, var3, var4);
            NoteBlockBlockEntity var7 = (NoteBlockBlockEntity)var1.getBlockEntity(var2, var3, var4);
            if (var7 != null && var7.powered != var6) {
                if (var6) {
                    var7.method_533(var1, var2, var3, var4);
                }

                var7.powered = var6;
            }
        }
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var1.isClient) {
            return true;
        }

        NoteBlockBlockEntity var10 = (NoteBlockBlockEntity)var1.getBlockEntity(var2, var3, var4);
        if (var10 != null) {
            var10.increaseNote();
            var10.method_533(var1, var2, var3, var4);
        }

        return true;
    }

    @Override
    public void onBlockBreakStart(World var1, int var2, int var3, int var4, PlayerEntity var5) {
        if (!var1.isClient) {
            NoteBlockBlockEntity var6 = (NoteBlockBlockEntity)var1.getBlockEntity(var2, var3, var4);
            if (var6 != null) {
                var6.method_533(var1, var2, var3, var4);
            }
        }
    }

    @Override
    public BlockEntity method_309(World var1) {
        return new NoteBlockBlockEntity();
    }

    @Override
    public void method_435(World var1, int var2, int var3, int var4, int var5, int var6) {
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
        var1.spawnParticle("note", var2 + 0.5, var3 + 1.2, var4 + 0.5, var6 / 24.0, 0.0, 0.0);
    }
}

