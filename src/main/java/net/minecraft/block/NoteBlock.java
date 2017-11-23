package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class NoteBlock extends Block {
    public static final EnumProperty<NoteBlock.C_2808555> INSTRUMENT = EnumProperty.of("instrument", NoteBlock.C_2808555.class);
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");
    public static final IntegerProperty NOTE = IntegerProperty.of("note", 0, 24);

    public NoteBlock() {
        super(Material.WOOD);
        this.setDefaultState(this.stateDefinition.any().set(INSTRUMENT, NoteBlock.C_2808555.f_1487142).set(NOTE, 0).set(POWERED, false));
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return this.defaultState()
            .set(INSTRUMENT, NoteBlock.C_2808555.m_8350379(blockPlaceContext.getWorld().getBlockState(blockPlaceContext.getPos().down())));
    }

    @Override
    public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, World world, BlockPos blockPos, BlockPos blockPos2) {
        return direction == Direction.DOWN
            ? blockState.set(INSTRUMENT, NoteBlock.C_2808555.m_8350379(blockState2))
            : super.updateShape(blockState, direction, blockState2, world, blockPos, blockPos2);
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        boolean bl = world.hasNeighborSignal(blockPos);
        if (bl != blockState.get(POWERED)) {
            if (bl && world.getBlockState(blockPos.up()).isAir()) {
                this.playNote(world, blockPos);
            }

            world.setBlockState(blockPos, blockState.set(POWERED, bl), 3);
        }
    }

    private void playNote(World world, BlockPos blockPos) {
        world.addBlockEvent(blockPos, this, 0, 0);
    }

    @Override
    public boolean use(
        BlockState blockState,
        World world,
        BlockPos blockPos,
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

        blockState = blockState.next(NOTE);
        world.setBlockState(blockPos, blockState, 3);
        this.playNote(world, blockPos);
        playerEntity.incrementStat(Stats.NOTE_BLOCKS_TUNED);
        return true;
    }

    @Override
    public void startMining(BlockState blockState, World world, BlockPos blockPos, PlayerEntity playerEntity) {
        if (!world.isClient) {
            this.playNote(world, blockPos);
            playerEntity.incrementStat(Stats.NOTE_BLOCKS_PLAYED);
        }
    }

    @Override
    public boolean doEvent(BlockState blockState, World world, BlockPos blockPos, int i, int j) {
        int k = blockState.get(NOTE);
        float f = (float)Math.pow(2.0, (k - 12) / 12.0);
        world.playSound(null, blockPos, blockState.get(INSTRUMENT).m_1329511(), SoundCategory.RECORDS, 3.0F, f);
        world.addParticle(ParticleTypes.NOTE, blockPos.getX() + 0.5, blockPos.getY() + 1.2, blockPos.getZ() + 0.5, k / 24.0, 0.0, 0.0);
        return true;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, INSTRUMENT, POWERED, NOTE);
    }

    public enum C_2808555 implements StringSerializable {
        f_1487142("harp", SoundEvents.BLOCK_NOTE_HARP),
        f_6667972("basedrum", SoundEvents.BLOCK_NOTE_BASEDRUM),
        f_9652442("snare", SoundEvents.BLOCK_NOTE_SNARE),
        f_5758715("hat", SoundEvents.BLOCK_NOTE_HAT),
        f_2901344("bass", SoundEvents.BLOCK_NOTE_BASS),
        f_1021902("flute", SoundEvents.BLOCK_NOTE_FLUTE),
        f_7982031("bell", SoundEvents.BLOCK_NOTE_BELL),
        f_8180269("guitar", SoundEvents.BLOCK_NOTE_GUITAR),
        f_6978133("chime", SoundEvents.BLOCK_NOTE_CHIME),
        f_2989852("xylophone", SoundEvents.BLOCK_NOTE_XYLOPHONE);

        private final String f_6056011;
        private final SoundEvent f_5290792;

        C_2808555(String string, SoundEvent soundEvent) {
            this.f_6056011 = string;
            this.f_5290792 = soundEvent;
        }

        @Override
        public String serializeToString() {
            return this.f_6056011;
        }

        public SoundEvent m_1329511() {
            return this.f_5290792;
        }

        public static NoteBlock.C_2808555 m_8350379(BlockState blockState) {
            Material material = blockState.getMaterial();
            if (material == Material.STONE) {
                return f_6667972;
            } else if (material == Material.SAND) {
                return f_9652442;
            } else if (material == Material.GLASS) {
                return f_5758715;
            } else if (material == Material.WOOD) {
                return f_2901344;
            } else {
                Block block = blockState.getBlock();
                if (block == Blocks.CLAY) {
                    return f_1021902;
                } else if (block == Blocks.GOLD_BLOCK) {
                    return f_7982031;
                } else if (block == Blocks.WHITE_WOOL
                    || block == Blocks.ORANGE_WOOL
                    || block == Blocks.MAGENTA_WOOL
                    || block == Blocks.LIGHT_BLUE_WOOL
                    || block == Blocks.YELLOW_WOOL
                    || block == Blocks.LIME_WOOL
                    || block == Blocks.PINK_WOOL
                    || block == Blocks.GRAY_WOOL
                    || block == Blocks.LIGHT_GRAY_WOOL
                    || block == Blocks.CYAN_WOOL
                    || block == Blocks.PURPLE_WOOL
                    || block == Blocks.BLUE_WOOL
                    || block == Blocks.BROWN_WOOL
                    || block == Blocks.GREEN_WOOL
                    || block == Blocks.RED_WOOL
                    || block == Blocks.BLACK_WOOL) {
                    return f_8180269;
                } else if (block == Blocks.PACKED_ICE) {
                    return f_6978133;
                } else {
                    return block == Blocks.BONE_BLOCK ? f_2989852 : f_1487142;
                }
            }
        }
    }
}

