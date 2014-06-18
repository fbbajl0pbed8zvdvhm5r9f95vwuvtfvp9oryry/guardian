package net.minecraft.block;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.NoteBlockBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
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
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        boolean var5 = var1.hasNeighborSignal(var2);
        NoteBlockBlockEntity var6 = (NoteBlockBlockEntity)var1.getBlockEntity(var2);
        if (var6 != null && var6.powered != var5) {
            if (var5) {
                var6.playNote(var1, var2);
            }

            var6.powered = var5;
        }
    }

    @Override
    public boolean use(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (var1.isClient) {
            return true;
        }

        NoteBlockBlockEntity var9 = (NoteBlockBlockEntity)var1.getBlockEntity(var2);
        if (var9 != null) {
            var9.tunePitch();
            var9.playNote(var1, var2);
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
    public boolean doEvent(World var1, BlockPos var2, BlockState var3, int var4, int var5) {
        float var6 = (float)Math.pow(2.0, (var5 - 12) / 12.0);
        String var7 = "harp";
        if (var4 == 1) {
            var7 = "bd";
        }

        if (var4 == 2) {
            var7 = "snare";
        }

        if (var4 == 3) {
            var7 = "hat";
        }

        if (var4 == 4) {
            var7 = "bassattack";
        }

        var1.playSound(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "note." + var7, 3.0F, var6);
        var1.addParticle(ParticleType.NOTE, var2.getX() + 0.5, var2.getY() + 1.2, var2.getZ() + 0.5, var5 / 24.0, 0.0, 0.0);
        return true;
    }

    @Override
    public int getRenderType() {
        return 3;
    }
}

