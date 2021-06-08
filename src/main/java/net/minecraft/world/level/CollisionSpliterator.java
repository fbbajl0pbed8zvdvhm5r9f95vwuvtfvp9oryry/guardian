package net.minecraft.world.level;

import java.util.Objects;
import java.util.Spliterators.AbstractSpliterator;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Cursor3D;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CollisionSpliterator extends AbstractSpliterator<VoxelShape> {
    @Nullable
    private final Entity source;
    private final AABB box;
    private final CollisionContext context;
    private final Cursor3D cursor;
    private final BlockPos.MutableBlockPos pos;
    private final VoxelShape entityShape;
    private final CollisionGetter collisionGetter;
    private boolean needsBorderCheck;
    private final BiPredicate<BlockState, BlockPos> predicate;

    public CollisionSpliterator(CollisionGetter getter, @Nullable Entity entity, AABB collisionBox) {
        this(getter, entity, collisionBox, (blockState, blockPos) -> true);
    }

    public CollisionSpliterator(CollisionGetter collisionGetter, @Nullable Entity source, AABB box, BiPredicate<BlockState, BlockPos> predicate) {
        super(Long.MAX_VALUE, 1280);
        this.context = source == null ? CollisionContext.empty() : CollisionContext.of(source);
        this.pos = new BlockPos.MutableBlockPos();
        this.entityShape = Shapes.create(box);
        this.collisionGetter = collisionGetter;
        this.needsBorderCheck = source != null;
        this.source = source;
        this.box = box;
        this.predicate = predicate;
        int i = Mth.floor(box.minX - 1.0E-7) - 1;
        int j = Mth.floor(box.maxX + 1.0E-7) + 1;
        int k = Mth.floor(box.minY - 1.0E-7) - 1;
        int l = Mth.floor(box.maxY + 1.0E-7) + 1;
        int m = Mth.floor(box.minZ - 1.0E-7) - 1;
        int n = Mth.floor(box.maxZ + 1.0E-7) + 1;
        this.cursor = new Cursor3D(i, k, m, j, l, n);
    }

    @Override
    public boolean tryAdvance(Consumer<? super VoxelShape> consumer) {
        return this.needsBorderCheck && this.worldBorderCheck(consumer) || this.collisionCheck(consumer);
    }

    boolean collisionCheck(Consumer<? super VoxelShape> consumer) {
        while (this.cursor.advance()) {
            int i = this.cursor.nextX();
            int j = this.cursor.nextY();
            int k = this.cursor.nextZ();
            int l = this.cursor.getNextType();
            if (l != 3) {
                BlockGetter blockGetter = this.getChunk(i, k);
                if (blockGetter != null) {
                    this.pos.set(i, j, k);
                    BlockState blockState = blockGetter.getBlockState(this.pos);
                    if (this.predicate.test(blockState, this.pos)
                        && (l != 1 || blockState.hasLargeCollisionShape())
                        && (l != 2 || blockState.is(Blocks.MOVING_PISTON))) {
                        VoxelShape voxelShape = blockState.getCollisionShape(this.collisionGetter, this.pos, this.context);
                        if (voxelShape == Shapes.block()) {
                            if (this.box.intersects(i, j, k, i + 1.0, j + 1.0, k + 1.0)) {
                                consumer.accept(voxelShape.move(i, j, k));
                                return true;
                            }
                        } else {
                            VoxelShape voxelShape2 = voxelShape.move(i, j, k);
                            if (Shapes.joinIsNotEmpty(voxelShape2, this.entityShape, BooleanOp.AND)) {
                                consumer.accept(voxelShape2);
                                return true;
                            }
                        }
                    }
                }
            }
        }

        return false;
    }

    @Nullable
    private BlockGetter getChunk(int x, int z) {
        int i = SectionPos.blockToSectionCoord(x);
        int j = SectionPos.blockToSectionCoord(z);
        return this.collisionGetter.getChunkForCollisions(i, j);
    }

    boolean worldBorderCheck(Consumer<? super VoxelShape> consumer) {
        Objects.requireNonNull(this.source);
        this.needsBorderCheck = false;
        WorldBorder worldBorder = this.collisionGetter.getWorldBorder();
        AABB aABB = this.source.getBoundingBox();
        if (!isBoxFullyWithinWorldBorder(worldBorder, aABB)) {
            VoxelShape voxelShape = worldBorder.getCollisionShape();
            if (!isOutsideBorder(voxelShape, aABB) && isCloseToBorder(voxelShape, aABB)) {
                consumer.accept(voxelShape);
                return true;
            }
        }

        return false;
    }

    private static boolean isCloseToBorder(VoxelShape shape, AABB collisionBox) {
        return Shapes.joinIsNotEmpty(shape, Shapes.create(collisionBox.inflate(1.0E-7)), BooleanOp.AND);
    }

    private static boolean isOutsideBorder(VoxelShape shape, AABB collisionBox) {
        return Shapes.joinIsNotEmpty(shape, Shapes.create(collisionBox.deflate(1.0E-7)), BooleanOp.AND);
    }

    public static boolean isBoxFullyWithinWorldBorder(WorldBorder border, AABB collisionBox) {
        double d = Mth.floor(border.getMinX());
        double e = Mth.floor(border.getMinZ());
        double f = Mth.ceil(border.getMaxX());
        double g = Mth.ceil(border.getMaxZ());
        return collisionBox.minX > d
            && collisionBox.minX < f
            && collisionBox.minZ > e
            && collisionBox.minZ < g
            && collisionBox.maxX > d
            && collisionBox.maxX < f
            && collisionBox.maxZ > e
            && collisionBox.maxZ < g;
    }
}

