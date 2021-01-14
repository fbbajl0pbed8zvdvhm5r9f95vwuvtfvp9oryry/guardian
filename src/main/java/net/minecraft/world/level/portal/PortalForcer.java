package net.minecraft.world.level.portal;

import java.util.Comparator;
import java.util.Optional;
import net.minecraft.BlockUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.levelgen.Heightmap;

public class PortalForcer {
    private final ServerLevel level;

    public PortalForcer(ServerLevel serverLevel) {
        this.level = serverLevel;
    }

    public Optional<BlockUtil.FoundRectangle> findPortalAround(BlockPos pos, boolean isNether) {
        PoiManager poiManager = this.level.getPoiManager();
        int i = isNether ? 16 : 128;
        poiManager.ensureLoadedAndValid(this.level, pos, i);
        Optional<PoiRecord> optional = poiManager.getInSquare(poiType -> poiType == PoiType.NETHER_PORTAL, pos, i, PoiManager.Occupancy.ANY)
            .sorted(
                Comparator.<PoiRecord>comparingDouble(poiRecord -> poiRecord.getPos().distSqr(pos)).thenComparingInt(poiRecord -> poiRecord.getPos().getY())
            )
            .filter(poiRecord -> this.level.getBlockState(poiRecord.getPos()).hasProperty(BlockStateProperties.HORIZONTAL_AXIS))
            .findFirst();
        return optional.map(
            poiRecord -> {
                BlockPos blockPos = poiRecord.getPos();
                this.level.getChunkSource().addRegionTicket(TicketType.PORTAL, new ChunkPos(blockPos), 3, blockPos);
                BlockState blockState = this.level.getBlockState(blockPos);
                return BlockUtil.getLargestRectangleAround(
                    blockPos,
                    blockState.getValue(BlockStateProperties.HORIZONTAL_AXIS),
                    21,
                    Direction.Axis.Y,
                    21,
                    blockPosx -> this.level.getBlockState(blockPosx) == blockState
                );
            }
        );
    }

    public Optional<BlockUtil.FoundRectangle> createPortal(BlockPos pos, Direction.Axis axis) {
        Direction direction = Direction.get(Direction.AxisDirection.POSITIVE, axis);
        double d = -1.0;
        BlockPos blockPos = null;
        double e = -1.0;
        BlockPos blockPos2 = null;
        WorldBorder worldBorder = this.level.getWorldBorder();
        int i = this.level.getHeight() - 1;
        BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();

        for (BlockPos.MutableBlockPos mutableBlockPos2 : BlockPos.spiralAround(pos, 16, Direction.EAST, Direction.SOUTH)) {
            int j = Math.min(i, this.level.getHeight(Heightmap.Types.MOTION_BLOCKING, mutableBlockPos2.getX(), mutableBlockPos2.getZ()));
            int k = 1;
            if (worldBorder.isWithinBounds(mutableBlockPos2) && worldBorder.isWithinBounds(mutableBlockPos2.move(direction, 1))) {
                mutableBlockPos2.move(direction.getOpposite(), 1);

                for (int l = j; l >= 0; l--) {
                    mutableBlockPos2.setY(l);
                    if (this.level.isEmptyBlock(mutableBlockPos2)) {
                        int m = l;

                        while (l > 0 && this.level.isEmptyBlock(mutableBlockPos2.move(Direction.DOWN))) {
                            l--;
                        }

                        if (l + 4 <= i) {
                            int n = m - l;
                            if (n <= 0 || n >= 3) {
                                mutableBlockPos2.setY(l);
                                if (this.canHostFrame(mutableBlockPos2, mutableBlockPos, direction, 0)) {
                                    double f = pos.distSqr(mutableBlockPos2);
                                    if (this.canHostFrame(mutableBlockPos2, mutableBlockPos, direction, -1)
                                        && this.canHostFrame(mutableBlockPos2, mutableBlockPos, direction, 1)
                                        && (d == -1.0 || d > f)) {
                                        d = f;
                                        blockPos = mutableBlockPos2.immutable();
                                    }

                                    if (d == -1.0 && (e == -1.0 || e > f)) {
                                        e = f;
                                        blockPos2 = mutableBlockPos2.immutable();
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (d == -1.0 && e != -1.0) {
            blockPos = blockPos2;
            d = e;
        }

        if (d == -1.0) {
            blockPos = new BlockPos(pos.getX(), Mth.clamp(pos.getY(), 70, this.level.getHeight() - 10), pos.getZ()).immutable();
            Direction direction2 = direction.getClockWise();
            if (!worldBorder.isWithinBounds(blockPos)) {
                return Optional.empty();
            }

            for (int o = -1; o < 2; o++) {
                for (int p = 0; p < 2; p++) {
                    for (int q = -1; q < 3; q++) {
                        BlockState blockState = q < 0 ? Blocks.OBSIDIAN.defaultBlockState() : Blocks.AIR.defaultBlockState();
                        mutableBlockPos.setWithOffset(
                            blockPos, p * direction.getStepX() + o * direction2.getStepX(), q, p * direction.getStepZ() + o * direction2.getStepZ()
                        );
                        this.level.setBlockAndUpdate(mutableBlockPos, blockState);
                    }
                }
            }
        }

        for (int r = -1; r < 3; r++) {
            for (int s = -1; s < 4; s++) {
                if (r == -1 || r == 2 || s == -1 || s == 3) {
                    mutableBlockPos.setWithOffset(blockPos, r * direction.getStepX(), s, r * direction.getStepZ());
                    this.level.setBlock(mutableBlockPos, Blocks.OBSIDIAN.defaultBlockState(), 3);
                }
            }
        }

        BlockState blockState2 = Blocks.NETHER_PORTAL.defaultBlockState().setValue(NetherPortalBlock.AXIS, axis);

        for (int t = 0; t < 2; t++) {
            for (int u = 0; u < 3; u++) {
                mutableBlockPos.setWithOffset(blockPos, t * direction.getStepX(), u, t * direction.getStepZ());
                this.level.setBlock(mutableBlockPos, blockState2, 18);
            }
        }

        return Optional.of(new BlockUtil.FoundRectangle(blockPos.immutable(), 2, 3));
    }

    private boolean canHostFrame(BlockPos originalPos, BlockPos.MutableBlockPos offsetPos, Direction direction, int offsetScale) {
        Direction direction2 = direction.getClockWise();

        for (int i = -1; i < 3; i++) {
            for (int j = -1; j < 4; j++) {
                offsetPos.setWithOffset(
                    originalPos,
                    direction.getStepX() * i + direction2.getStepX() * offsetScale,
                    j,
                    direction.getStepZ() * i + direction2.getStepZ() * offsetScale
                );
                if (j < 0 && !this.level.getBlockState(offsetPos).getMaterial().isSolid()) {
                    return false;
                }

                if (j >= 0 && !this.level.isEmptyBlock(offsetPos)) {
                    return false;
                }
            }
        }

        return true;
    }
}

