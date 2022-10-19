package net.minecraft.world.level.portal;

import java.util.Comparator;
import java.util.Iterator;
import java.util.Optional;
import net.minecraft.BlockUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.levelgen.Heightmap;

public class PortalForcer {
    private static final int TICKET_RADIUS = 3;
    private static final int SEARCH_RADIUS = 128;
    private static final int CREATE_RADIUS = 16;
    private static final int FRAME_HEIGHT = 5;
    private static final int FRAME_WIDTH = 4;
    private static final int FRAME_BOX = 3;
    private static final int FRAME_HEIGHT_START = -1;
    private static final int FRAME_HEIGHT_END = 4;
    private static final int FRAME_WIDTH_START = -1;
    private static final int FRAME_WIDTH_END = 3;
    private static final int FRAME_BOX_START = -1;
    private static final int FRAME_BOX_END = 2;
    private static final int NOTHING_FOUND = -1;
    private final ServerLevel level;

    public PortalForcer(ServerLevel serverLevel) {
        this.level = serverLevel;
    }

    public Optional<BlockUtil.FoundRectangle> findPortalAround(BlockPos blockPos, boolean bl, WorldBorder worldBorder) {
        PoiManager poiManager = this.level.getPoiManager();
        int i = bl ? 16 : 128;
        poiManager.ensureLoadedAndValid(this.level, blockPos, i);
        Optional<PoiRecord> optional = poiManager.getInSquare((holder) -> {
            return holder.is(PoiTypes.NETHER_PORTAL);
        }, blockPos, i, PoiManager.Occupancy.ANY).filter((poiRecord) -> {
            return worldBorder.isWithinBounds(poiRecord.getPos());
        }).sorted(Comparator.comparingDouble((poiRecord) -> {
            return poiRecord.getPos().distSqr(blockPos);
        }).thenComparingInt((poiRecord) -> {
            return poiRecord.getPos().getY();
        })).filter((poiRecord) -> {
            return this.level.getBlockState(poiRecord.getPos()).hasProperty(BlockStateProperties.HORIZONTAL_AXIS);
        }).findFirst();
        return optional.map((poiRecord) -> {
            BlockPos blockPos = poiRecord.getPos();
            this.level.getChunkSource().addRegionTicket(TicketType.PORTAL, new ChunkPos(blockPos), 3, blockPos);
            BlockState blockState = this.level.getBlockState(blockPos);
            return BlockUtil.getLargestRectangleAround(blockPos, (Direction.Axis)blockState.getValue(BlockStateProperties.HORIZONTAL_AXIS), 21, Direction.Axis.Y, 21, (blockPosx) -> {
                return this.level.getBlockState(blockPosx) == blockState;
            });
        });
    }

    public Optional<BlockUtil.FoundRectangle> createPortal(BlockPos blockPos, Direction.Axis axis) {
        Direction direction = Direction.get(Direction.AxisDirection.POSITIVE, axis);
        double d = -1.0;
        BlockPos blockPos2 = null;
        double e = -1.0;
        BlockPos blockPos3 = null;
        WorldBorder worldBorder = this.level.getWorldBorder();
        int i = Math.min(this.level.getMaxBuildHeight(), this.level.getMinBuildHeight() + this.level.getLogicalHeight()) - 1;
        BlockPos.MutableBlockPos mutableBlockPos = blockPos.mutable();
        Iterator var13 = BlockPos.spiralAround(blockPos, 16, Direction.EAST, Direction.SOUTH).iterator();

        while(true) {
            BlockPos.MutableBlockPos mutableBlockPos2;
            int w;
            int l;
            int s;
            do {
                do {
                    if (!var13.hasNext()) {
                        if (d == -1.0 && e != -1.0) {
                            blockPos2 = blockPos3;
                            d = e;
                        }

                        int t;
                        int v;
                        if (d == -1.0) {
                            t = Math.max(this.level.getMinBuildHeight() - -1, 70);
                            v = i - 9;
                            if (v < t) {
                                return Optional.empty();
                            }

                            blockPos2 = (new BlockPos(blockPos.getX(), Mth.clamp(blockPos.getY(), t, v), blockPos.getZ())).immutable();
                            Direction direction2 = direction.getClockWise();
                            if (!worldBorder.isWithinBounds(blockPos2)) {
                                return Optional.empty();
                            }

                            for(int q = -1; q < 2; ++q) {
                                for(l = 0; l < 2; ++l) {
                                    for(s = -1; s < 3; ++s) {
                                        BlockState blockState = s < 0 ? Blocks.OBSIDIAN.defaultBlockState() : Blocks.AIR.defaultBlockState();
                                        mutableBlockPos.setWithOffset(blockPos2, l * direction.getStepX() + q * direction2.getStepX(), s, l * direction.getStepZ() + q * direction2.getStepZ());
                                        this.level.setBlockAndUpdate(mutableBlockPos, blockState);
                                    }
                                }
                            }
                        }

                        for(t = -1; t < 3; ++t) {
                            for(v = -1; v < 4; ++v) {
                                if (t == -1 || t == 2 || v == -1 || v == 3) {
                                    mutableBlockPos.setWithOffset(blockPos2, t * direction.getStepX(), v, t * direction.getStepZ());
                                    this.level.setBlock(mutableBlockPos, Blocks.OBSIDIAN.defaultBlockState(), 3);
                                }
                            }
                        }

                        BlockState blockState2 = (BlockState)Blocks.NETHER_PORTAL.defaultBlockState().setValue(NetherPortalBlock.AXIS, axis);

                        for(v = 0; v < 2; ++v) {
                            for(w = 0; w < 3; ++w) {
                                mutableBlockPos.setWithOffset(blockPos2, v * direction.getStepX(), w, v * direction.getStepZ());
                                this.level.setBlock(mutableBlockPos, blockState2, 18);
                            }
                        }

                        return Optional.of(new BlockUtil.FoundRectangle(blockPos2.immutable(), 2, 3));
                    }

                    mutableBlockPos2 = (BlockPos.MutableBlockPos)var13.next();
                    w = Math.min(i, this.level.getHeight(Heightmap.Types.MOTION_BLOCKING, mutableBlockPos2.getX(), mutableBlockPos2.getZ()));
                    int k = true;
                } while(!worldBorder.isWithinBounds((BlockPos)mutableBlockPos2));
            } while(!worldBorder.isWithinBounds((BlockPos)mutableBlockPos2.move(direction, 1)));

            mutableBlockPos2.move(direction.getOpposite(), 1);

            for(l = w; l >= this.level.getMinBuildHeight(); --l) {
                mutableBlockPos2.setY(l);
                if (this.canPortalReplaceBlock(mutableBlockPos2)) {
                    for(s = l; l > this.level.getMinBuildHeight() && this.canPortalReplaceBlock(mutableBlockPos2.move(Direction.DOWN)); --l) {
                    }

                    if (l + 4 <= i) {
                        int n = s - l;
                        if (n <= 0 || n >= 3) {
                            mutableBlockPos2.setY(l);
                            if (this.canHostFrame(mutableBlockPos2, mutableBlockPos, direction, 0)) {
                                double f = blockPos.distSqr(mutableBlockPos2);
                                if (this.canHostFrame(mutableBlockPos2, mutableBlockPos, direction, -1) && this.canHostFrame(mutableBlockPos2, mutableBlockPos, direction, 1) && (d == -1.0 || d > f)) {
                                    d = f;
                                    blockPos2 = mutableBlockPos2.immutable();
                                }

                                if (d == -1.0 && (e == -1.0 || e > f)) {
                                    e = f;
                                    blockPos3 = mutableBlockPos2.immutable();
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private boolean canPortalReplaceBlock(BlockPos.MutableBlockPos mutableBlockPos) {
        BlockState blockState = this.level.getBlockState(mutableBlockPos);
        return blockState.canBeReplaced() && blockState.getFluidState().isEmpty();
    }

    private boolean canHostFrame(BlockPos blockPos, BlockPos.MutableBlockPos mutableBlockPos, Direction direction, int i) {
        Direction direction2 = direction.getClockWise();

        for(int j = -1; j < 3; ++j) {
            for(int k = -1; k < 4; ++k) {
                mutableBlockPos.setWithOffset(blockPos, direction.getStepX() * j + direction2.getStepX() * i, k, direction.getStepZ() * j + direction2.getStepZ() * i);
                if (k < 0 && !this.level.getBlockState(mutableBlockPos).getMaterial().isSolid()) {
                    return false;
                }

                if (k >= 0 && !this.canPortalReplaceBlock(mutableBlockPos)) {
                    return false;
                }
            }
        }

        return true;
    }
}

