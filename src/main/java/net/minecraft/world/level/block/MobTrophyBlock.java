package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MobTrophyInfo;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.MobTrophyBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class MobTrophyBlock extends BaseEntityBlock {
    private static final Map<Direction, VoxelShape> SHAPES = Shapes.rotateHorizontal(Block.column(12.0, 0.0, 16.0));
    public static final MapCodec<MobTrophyBlock> CODEC = simpleCodec(MobTrophyBlock::new);
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final EnumProperty<MobTrophyBlock.Grade> GRADE = EnumProperty.create("grade", MobTrophyBlock.Grade.class);

    @Override
    public MapCodec<MobTrophyBlock> codec() {
        return CODEC;
    }

    public MobTrophyBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(GRADE, MobTrophyBlock.Grade.GRASS));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING);
        builder.add(GRADE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext blockPlaceContext) {
        return this.defaultBlockState().setValue(FACING, blockPlaceContext.getHorizontalDirection().getOpposite());
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new MobTrophyBlockEntity(blockPos, blockState);
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader levelReader, BlockPos blockPos, BlockState blockState, boolean bl) {
        ItemStack itemStack = super.getCloneItemStack(levelReader, blockPos, blockState, bl);
        itemStack.set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(GRADE, blockState.getValue(GRADE)));
        return itemStack;
    }

    @Override
    protected VoxelShape getShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext) {
        return SHAPES.get(blockState.getValue(FACING));
    }

    @Override
    protected BlockState rotate(BlockState blockState, Rotation rotation) {
        return blockState.setValue(FACING, rotation.rotate(blockState.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState blockState, Mirror mirror) {
        return blockState.setValue(FACING, mirror.mirror(blockState.getValue(FACING)));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState blockState, Level level, BlockPos blockPos, Player player, BlockHitResult blockHitResult) {
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.getBlockEntity(blockPos, BlockEntityType.MOB_TROPHY)
                .ifPresent(
                    mobTrophyBlockEntity -> {
                        MobTrophyInfo mobTrophyInfo = mobTrophyBlockEntity.getEntityType();
                        if (mobTrophyInfo != null) {
                            mobTrophyInfo.type()
                                .unwrapKey()
                                .ifPresent(
                                    resourceKey -> {
                                        String string = "entity." + resourceKey.location().getPath() + ".";
                                        List<Holder.Reference<SoundEvent>> list = serverLevel.registryAccess()
                                            .lookupOrThrow(Registries.SOUND_EVENT)
                                            .listElements()
                                            .filter(reference -> reference.key().location().getPath().startsWith(string))
                                            .toList();
                                        Util.getRandomSafe(list, level.random)
                                            .ifPresent(reference -> level.playSound(null, blockPos, reference.value(), SoundSource.BLOCKS));
                                    }
                                );
                        }
                    }
                );
        }

        return InteractionResult.PASS;
    }

    public static ItemStack generateForMob(Holder<EntityType<?>> holder, RandomSource randomSource) {
        MobTrophyBlock.Grade grade = MobTrophyBlock.Grade.GRADES.getRandom(randomSource).orElseThrow();
        boolean bl = randomSource.nextFloat() < 0.01;
        ItemStack itemStack = new ItemStack(Items.MOB_TROPHY);
        itemStack.set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(GRADE, grade));
        itemStack.set(DataComponents.MOB_TROPHY_TYPE, new MobTrophyInfo(holder, bl));
        return itemStack;
    }

    public enum Grade implements StringRepresentable {
        GRASS("grass", 5295618),
        STONE("stone", 4673362),
        GOLD("gold", 14594349),
        DIAMOND("diamond", 7269586),
        NETHERITE("netherite", 6445145);

        public static final WeightedList<MobTrophyBlock.Grade> GRADES = WeightedList.of(
            new Weighted<>(GRASS, 100), new Weighted<>(STONE, 50), new Weighted<>(GOLD, 25), new Weighted<>(DIAMOND, 5), new Weighted<>(NETHERITE, 1)
        );
        private final String name;
        private final int color;

        Grade(final String string, final int i) {
            this.name = string;
            this.color = i;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }

        public int color() {
            return this.color;
        }

        public String translationId() {
            return "item.minecraft.mob_trophy.grade." + this.name;
        }
    }
}

