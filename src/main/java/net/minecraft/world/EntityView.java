package net.minecraft.world;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.util.math.Box;

public interface EntityView {
    List<Entity> getEntities(@Nullable Entity entity, Box box, @Nullable Predicate<? super Entity> predicate);

    default List<Entity> getEntities(@Nullable Entity entity, Box box) {
        return this.getEntities(entity, box, EntityFilter.NOT_SPECTATOR);
    }

    default Stream<VoxelShape> getEntityCollisions(@Nullable Entity entity, VoxelShape voxelShape, Set<Entity> set) {
        if (voxelShape.isEmpty()) {
            return Stream.empty();
        }

        Box box = voxelShape.bounds();
        return this.getEntities(entity, box.expand(0.25))
            .stream()
            .filter(entity2 -> !set.contains(entity2) && (entity == null || !entity.hasSameVehicle(entity2)))
            .flatMap(
                entity2 -> Stream.of(entity2.getCollisionShape(), entity == null ? null : entity.getCollisionAgainstShape(entity2))
                    .filter(Objects::nonNull)
                    .filter(box2 -> box2.intersects(box))
                    .map(VoxelShapes::block)
            );
    }
}

