package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.NoteBlockBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class NoteBlock extends BlockWithEntity {
    private static final List TUNES = Lists.newArrayList("harp", "bd", "snare", "hat", "bassattack");

    public NoteBlock() {
        super(Material.WOOD);
        this.setItemGroup(ItemGroup.REDSTONE);
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        boolean var5 = var1.isReceivingRedstonePower(var2);
        BlockEntity var6 = var1.getBlockEntity(var2);
        if (var6 instanceof NoteBlockBlockEntity) {
            NoteBlockBlockEntity var7 = (NoteBlockBlockEntity)var6;
            if (var7.powered != var5) {
                if (var5) {
                    var7.playNote(var1, var2);
                }

                var7.powered = var5;
            }
        }
    }

    @Override
    public boolean onUse(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (var1.isClient) {
            return true;
        }

        BlockEntity var9 = var1.getBlockEntity(var2);
        if (var9 instanceof NoteBlockBlockEntity) {
            NoteBlockBlockEntity var10 = (NoteBlockBlockEntity)var9;
            var10.increaseNote();
            var10.playNote(var1, var2);
            var4.incrementStat(Stats.NOTEBLOCK_TUNED);
        }

        return true;
    }

    @Override
    public void onBlockBreakStart(World var1, BlockPos var2, PlayerEntity var3) {
        if (!var1.isClient) {
            BlockEntity var4 = var1.getBlockEntity(var2);
            if (var4 instanceof NoteBlockBlockEntity) {
                ((NoteBlockBlockEntity)var4).playNote(var1, var2);
                var3.incrementStat(Stats.NOTEBLOCK_PLAYED);
            }
        }
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new NoteBlockBlockEntity();
    }

    private String getTuneName(int var1) {
        if (var1 < 0 || var1 >= TUNES.size()) {
            var1 = 0;
        }

        return (String)TUNES.get(var1);
    }

    @Override
    public boolean onEvent(World var1, BlockPos var2, BlockState var3, int var4, int var5) {
        float var6 = (float)Math.pow(2.0, (var5 - 12) / 12.0);
        var1.playSound(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "note." + this.getTuneName(var4), 3.0F, var6);
        var1.addParticle(ParticleType.NOTE, var2.getX() + 0.5, var2.getY() + 1.2, var2.getZ() + 0.5, var5 / 24.0, 0.0, 0.0);
        return true;
    }

    @Override
    public int getBlockType() {
        return 3;
    }
}

