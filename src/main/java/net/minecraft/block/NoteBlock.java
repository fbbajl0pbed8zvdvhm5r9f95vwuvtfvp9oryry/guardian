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
    public static final EnumProperty<NoteBlock.C_44753409> INSTRUMENT = EnumProperty.of("instrument", NoteBlock.C_44753409.class);
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");
    public static final IntegerProperty NOTE = IntegerProperty.of("note", 0, 24);

    public NoteBlock() {
        super(Material.WOOD);
        this.setDefaultState(this.stateDefinition.any().set(INSTRUMENT, NoteBlock.C_44753409.HARP).set(NOTE, 0).set(POWERED, false));
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return this.defaultState()
            .set(INSTRUMENT, NoteBlock.C_44753409.m_21939797(blockPlaceContext.getWorld().getBlockState(blockPlaceContext.getPos().down())));
    }

    @Override
    public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, World world, BlockPos blockPos, BlockPos blockPos2) {
        return direction == Direction.DOWN
            ? blockState.set(INSTRUMENT, NoteBlock.C_44753409.m_21939797(blockState2))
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
        world.playSound(null, blockPos, blockState.get(INSTRUMENT).m_08912033(), SoundCategory.RECORDS, 3.0F, f);
        world.addParticle(ParticleTypes.NOTE, blockPos.getX() + 0.5, blockPos.getY() + 1.2, blockPos.getZ() + 0.5, k / 24.0, 0.0, 0.0);
        return true;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, INSTRUMENT, POWERED, NOTE);
    }

    public enum C_44753409 implements StringSerializable {
        HARP("harp", SoundEvents.BLOCK_NOTE_HARP),
        BASEDRUM("basedrum", SoundEvents.BLOCK_NOTE_BASEDRUM),
        SNARE("snare", SoundEvents.BLOCK_NOTE_SNARE),
        HAT("hat", SoundEvents.BLOCK_NOTE_HAT),
        BASS("bass", SoundEvents.BLOCK_NOTE_BASS),
        FLUTE("flute", SoundEvents.BLOCK_NOTE_FLUTE),
        BELL("bell", SoundEvents.BLOCK_NOTE_BELL),
        GUITAR("guitar", SoundEvents.BLOCK_NOTE_GUITAR),
        CHIME("chime", SoundEvents.BLOCK_NOTE_CHIME),
        XYLOPHONE("xylophone", SoundEvents.BLOCK_NOTE_XYLOPHONE);

        private final String f_43578560;
        private final SoundEvent f_83449791;

        C_44753409(String string, SoundEvent soundEvent) {
            this.f_43578560 = string;
            this.f_83449791 = soundEvent;
        }

        @Override
        public String serializeToString() {
            return this.f_43578560;
        }

        public SoundEvent m_08912033() {
            return this.f_83449791;
        }

        public static NoteBlock.C_44753409 m_21939797(BlockState blockState) {
            Material material = blockState.getMaterial();
            if (material == Material.STONE) {
                return BASEDRUM;
            } else if (material == Material.SAND) {
                return SNARE;
            } else if (material == Material.GLASS) {
                return HAT;
            } else if (material == Material.WOOD) {
                return BASS;
            } else {
                Block block = blockState.getBlock();
                if (block == Blocks.CLAY) {
                    return FLUTE;
                } else if (block == Blocks.GOLD_BLOCK) {
                    return BELL;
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
                    return GUITAR;
                } else if (block == Blocks.PACKED_ICE) {
                    return CHIME;
                } else {
                    return block == Blocks.BONE_BLOCK ? XYLOPHONE : HARP;
                }
            }
        }
    }
}

