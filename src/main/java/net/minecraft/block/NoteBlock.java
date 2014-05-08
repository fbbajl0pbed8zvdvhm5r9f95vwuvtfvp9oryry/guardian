package net.minecraft.block;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.NoteBlockBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class NoteBlock extends BlockWithBlockEntity {
    public NoteBlock() {
        super(Material.WOOD);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        boolean var4 = var1.hasNeighborSignal(var2);
        NoteBlockBlockEntity var5 = (NoteBlockBlockEntity)var1.getBlockEntity(var2);
        if (var5 != null && var5.powered != var4) {
            if (var4) {
                var5.playNote(var1, var2);
            }

            var5.powered = var4;
        }
    }

    @Override
    public boolean use(World var1, BlockPos var2, PlayerEntity var3, Direction var4, float var5, float var6, float var7) {
        if (var1.isClient) {
            return true;
        }

        NoteBlockBlockEntity var8 = (NoteBlockBlockEntity)var1.getBlockEntity(var2);
        if (var8 != null) {
            var8.tunePitch();
            var8.playNote(var1, var2);
        }

        return true;
    }

    @Override
    public void startMining(World var1, BlockPos var2, PlayerEntity var3) {
        if (!var1.isClient) {
            NoteBlockBlockEntity var4 = (NoteBlockBlockEntity)var1.getBlockEntity(var2);
            if (var4 != null) {
                var4.playNote(var1, var2);
            }
        }
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new NoteBlockBlockEntity();
    }

    @Override
    public boolean doEvent(World var1, BlockPos var2, int var3, int var4) {
        float var5 = (float)Math.pow(2.0, (var4 - 12) / 12.0);
        String var6 = "harp";
        if (var3 == 1) {
            var6 = "bd";
        }

        if (var3 == 2) {
            var6 = "snare";
        }

        if (var3 == 3) {
            var6 = "hat";
        }

        if (var3 == 4) {
            var6 = "bassattack";
        }

        var1.playSound(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "note." + var6, 3.0F, var5);
        var1.addParticle(ParticleType.NOTE, var2.getX() + 0.5, var2.getY() + 1.2, var2.getZ() + 0.5, var4 / 24.0, 0.0, 0.0);
        return true;
    }

    @Override
    public int getRenderType() {
        return 3;
    }
}

