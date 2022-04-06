package net.minecraft.world.level.block;

import com.google.common.annotations.VisibleForTesting;
import java.util.Objects;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

public class MultifaceSpreader {
    public static final SpreadType[] DEFAULT_SPREAD_ORDER;
    private final SpreadConfig config;

    public MultifaceSpreader(MultifaceBlock multifaceBlock) {
        this((SpreadConfig)(new DefaultSpreaderConfig(multifaceBlock)));
    }

    public MultifaceSpreader(SpreadConfig spreadConfig) {
        this.config = spreadConfig;
    }

    public boolean canSpreadInAnyDirection(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, Direction direction) {
        return Direction.stream().anyMatch((direction2) -> {
            SpreadConfig var10006 = this.config;
            Objects.requireNonNull(var10006);
            return this.getSpreadFromFaceTowardDirection(blockState, blockGetter, blockPos, direction, direction2, var10006::canSpreadInto).isPresent();
        });
    }

    public Optional<SpreadPos> spreadFromRandomFaceTowardRandomDirection(BlockState blockState, LevelAccessor levelAccessor, BlockPos blockPos, RandomSource randomSource) {
        return (Optional)Direction.allShuffled(randomSource).stream().filter((direction) -> {
            return this.config.canSpreadFrom(blockState, direction);
        }).map((direction) -> {
            return this.spreadFromFaceTowardRandomDirection(blockState, levelAccessor, blockPos, direction, randomSource, false);
        }).filter(Optional::isPresent).findFirst().orElse(Optional.empty());
    }

    public long spreadAll(BlockState blockState, LevelAccessor levelAccessor, BlockPos blockPos, boolean bl) {
        return (Long)Direction.stream().filter((direction) -> {
            return this.config.canSpreadFrom(blockState, direction);
        }).map((direction) -> {
            return this.spreadFromFaceTowardAllDirections(blockState, levelAccessor, blockPos, direction, bl);
        }).reduce(0L, Long::sum);
    }

    public Optional<SpreadPos> spreadFromFaceTowardRandomDirection(BlockState blockState, LevelAccessor levelAccessor, BlockPos blockPos, Direction direction, RandomSource randomSource, boolean bl) {
        return (Optional)Direction.allShuffled(randomSource).stream().map((direction2) -> {
            return this.spreadFromFaceTowardDirection(blockState, levelAccessor, blockPos, direction, direction2, bl);
        }).filter(Optional::isPresent).findFirst().orElse(Optional.empty());
    }

    private long spreadFromFaceTowardAllDirections(BlockState blockState, LevelAccessor levelAccessor, BlockPos blockPos, Direction direction, boolean bl) {
        return Direction.stream().map((direction2) -> {
            return this.spreadFromFaceTowardDirection(blockState, levelAccessor, blockPos, direction, direction2, bl);
        }).filter(Optional::isPresent).count();
    }

    @VisibleForTesting
    public Optional<SpreadPos> spreadFromFaceTowardDirection(BlockState blockState, LevelAccessor levelAccessor, BlockPos blockPos, Direction direction, Direction direction2, boolean bl) {
        SpreadConfig var10006 = this.config;
        Objects.requireNonNull(var10006);
        return this.getSpreadFromFaceTowardDirection(blockState, levelAccessor, blockPos, direction, direction2, var10006::canSpreadInto).flatMap((spreadPos) -> {
            return this.spreadToFace(levelAccessor, spreadPos, bl);
        });
    }

    public Optional<SpreadPos> getSpreadFromFaceTowardDirection(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, Direction direction, Direction direction2, SpreadPredicate spreadPredicate) {
        if (direction2.getAxis() == direction.getAxis()) {
            return Optional.empty();
        } else if (!this.config.isOtherBlockValidAsSource(blockState) && (!this.config.hasFace(blockState, direction) || this.config.hasFace(blockState, direction2))) {
            return Optional.empty();
        } else {
            SpreadType[] var7 = this.config.getSpreadTypes();
            int var8 = var7.length;

            for(int var9 = 0; var9 < var8; ++var9) {
                SpreadType spreadType = var7[var9];
                SpreadPos spreadPos = spreadType.getSpreadPos(blockPos, direction2, direction);
                if (spreadPredicate.test(blockGetter, blockPos, spreadPos)) {
                    return Optional.of(spreadPos);
                }
            }

            return Optional.empty();
        }
    }

    public Optional<SpreadPos> spreadToFace(LevelAccessor levelAccessor, SpreadPos spreadPos, boolean bl) {
        BlockState blockState = levelAccessor.getBlockState(spreadPos.pos());
        return this.config.placeBlock(levelAccessor, spreadPos, blockState, bl) ? Optional.of(spreadPos) : Optional.empty();
    }

    static {
        DEFAULT_SPREAD_ORDER = new SpreadType[]{MultifaceSpreader.SpreadType.SAME_POSITION, MultifaceSpreader.SpreadType.SAME_PLANE, MultifaceSpreader.SpreadType.WRAP_AROUND};
    }

    public static class DefaultSpreaderConfig implements SpreadConfig {
        protected MultifaceBlock block;

        public DefaultSpreaderConfig(MultifaceBlock multifaceBlock) {
            this.block = multifaceBlock;
        }

        @Nullable
        public BlockState getStateForPlacement(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, Direction direction) {
            return this.block.getStateForPlacement(blockState, blockGetter, blockPos, direction);
        }

        protected boolean stateCanBeReplaced(BlockGetter blockGetter, BlockPos blockPos, BlockPos blockPos2, Direction direction, BlockState blockState) {
            return blockState.isAir() || blockState.is(this.block) || blockState.is(Blocks.WATER) && blockState.getFluidState().isSource();
        }

        public boolean canSpreadInto(BlockGetter blockGetter, BlockPos blockPos, SpreadPos spreadPos) {
            BlockState blockState = blockGetter.getBlockState(spreadPos.pos());
            return this.stateCanBeReplaced(blockGetter, blockPos, spreadPos.pos(), spreadPos.face(), blockState) && this.block.isValidStateForPlacement(blockGetter, blockState, spreadPos.pos(), spreadPos.face());
        }
    }

    public interface SpreadConfig {
        @Nullable
        BlockState getStateForPlacement(BlockState var1, BlockGetter var2, BlockPos var3, Direction var4);

        boolean canSpreadInto(BlockGetter var1, BlockPos var2, SpreadPos var3);

        default SpreadType[] getSpreadTypes() {
            return MultifaceSpreader.DEFAULT_SPREAD_ORDER;
        }

        default boolean hasFace(BlockState blockState, Direction direction) {
            return MultifaceBlock.hasFace(blockState, direction);
        }

        default boolean isOtherBlockValidAsSource(BlockState blockState) {
            return false;
        }

        default boolean canSpreadFrom(BlockState blockState, Direction direction) {
            return this.isOtherBlockValidAsSource(blockState) || this.hasFace(blockState, direction);
        }

        default boolean placeBlock(LevelAccessor levelAccessor, SpreadPos spreadPos, BlockState blockState, boolean bl) {
            BlockState blockState2 = this.getStateForPlacement(blockState, levelAccessor, spreadPos.pos(), spreadPos.face());
            if (blockState2 != null) {
                if (bl) {
                    levelAccessor.getChunk(spreadPos.pos()).markPosForPostprocessing(spreadPos.pos());
                }

                return levelAccessor.setBlock(spreadPos.pos(), blockState2, 2);
            } else {
                return false;
            }
        }
    }

    @FunctionalInterface
    public interface SpreadPredicate {
        boolean test(BlockGetter var1, BlockPos var2, SpreadPos var3);
    }

    public static enum SpreadType {
        SAME_POSITION {
            public SpreadPos getSpreadPos(BlockPos blockPos, Direction direction, Direction direction2) {
                return new SpreadPos(blockPos, direction);
            }
        },
        SAME_PLANE {
            public SpreadPos getSpreadPos(BlockPos blockPos, Direction direction, Direction direction2) {
                return new SpreadPos(blockPos.relative(direction), direction2);
            }
        },
        WRAP_AROUND {
            public SpreadPos getSpreadPos(BlockPos blockPos, Direction direction, Direction direction2) {
                return new SpreadPos(blockPos.relative(direction).relative(direction2), direction.getOpposite());
            }
        };

        public abstract SpreadPos getSpreadPos(BlockPos var1, Direction var2, Direction var3);
    }

    public static record SpreadPos(BlockPos pos, Direction face) {
        public SpreadPos(BlockPos blockPos, Direction direction) {
            this.pos = blockPos;
            this.face = direction;
        }

        public BlockPos pos() {
            return this.pos;
        }

        public Direction face() {
            return this.face;
        }
    }
}

