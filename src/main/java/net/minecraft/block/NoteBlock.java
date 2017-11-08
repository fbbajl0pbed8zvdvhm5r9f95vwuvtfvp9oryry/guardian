package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.NoteBlockBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class NoteBlock extends BlockWithBlockEntity {
    private static final List<SoundEvent> INSTRUMENTS = Lists.newArrayList(
        SoundEvents.BLOCK_NOTE_HARP,
        SoundEvents.BLOCK_NOTE_BASEDRUM,
        SoundEvents.BLOCK_NOTE_SNARE,
        SoundEvents.BLOCK_NOTE_HAT,
        SoundEvents.BLOCK_NOTE_BASS,
        SoundEvents.BLOCK_NOTE_FLUTE,
        SoundEvents.BLOCK_NOTE_BELL,
        SoundEvents.BLOCK_NOTE_GUITAR,
        SoundEvents.BLOCK_NOTE_CHIME,
        SoundEvents.BLOCK_NOTE_XYLOPHONE
    );

    public NoteBlock() {
        super(Material.WOOD);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        boolean bl = world.hasNeighborSignal(blockPos);
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof NoteBlockBlockEntity) {
            NoteBlockBlockEntity noteBlockBlockEntity = (NoteBlockBlockEntity)blockEntity;
            if (noteBlockBlockEntity.powered != bl) {
                if (bl) {
                    noteBlockBlockEntity.playNote(world, blockPos);
                }

                noteBlockBlockEntity.powered = bl;
            }
        }
    }

    @Override
    public boolean use(
        World world,
        BlockPos blockPos,
        BlockState blockState,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        if (world.isClient) {
            return true;
        }

        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof NoteBlockBlockEntity) {
            NoteBlockBlockEntity noteBlockBlockEntity = (NoteBlockBlockEntity)blockEntity;
            noteBlockBlockEntity.tunePitch();
            noteBlockBlockEntity.playNote(world, blockPos);
            playerEntity.incrementStat(Stats.NOTE_BLOCKS_TUNED);
        }

        return true;
    }

    @Override
    public void startMining(World world, BlockPos blockPos, PlayerEntity playerEntity) {
        if (!world.isClient) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof NoteBlockBlockEntity) {
                ((NoteBlockBlockEntity)blockEntity).playNote(world, blockPos);
                playerEntity.incrementStat(Stats.NOTE_BLOCKS_PLAYED);
            }
        }
    }

    @Override
    public BlockEntity createBlockEntity(World world, int i) {
        return new NoteBlockBlockEntity();
    }

    private SoundEvent getInstrument(int i) {
        if (i < 0 || i >= INSTRUMENTS.size()) {
            i = 0;
        }

        return INSTRUMENTS.get(i);
    }

    @Override
    public boolean doEvent(BlockState blockState, World world, BlockPos blockPos, int i, int j) {
        float f = (float)Math.pow(2.0, (j - 12) / 12.0);
        world.playSound(null, blockPos, this.getInstrument(i), SoundCategory.RECORDS, 3.0F, f);
        world.addParticle(ParticleTypes.NOTE, blockPos.getX() + 0.5, blockPos.getY() + 1.2, blockPos.getZ() + 0.5, j / 24.0, 0.0, 0.0);
        return true;
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.MODEL;
    }
}

