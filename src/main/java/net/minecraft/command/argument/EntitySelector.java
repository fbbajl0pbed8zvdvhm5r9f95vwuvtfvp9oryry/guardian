package net.minecraft.command.argument;

import com.google.common.collect.Lists;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.advancement.criterion.NumberPredicate;
import net.minecraft.entity.Entity;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.text.TextUtils;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class EntitySelector {
    private final int max;
    private final boolean allowNonPlayers;
    private final boolean restrictOtherWorlds;
    private final Predicate<Entity> predicate;
    private final NumberPredicate range;
    private final Function<Vec3d, Vec3d> position;
    @Nullable
    private final Box bounds;
    private final BiConsumer<Vec3d, List<? extends Entity>> order;
    private final boolean allowSelf;
    @Nullable
    private final String name;
    @Nullable
    private final UUID uuid;
    private final Class<? extends Entity> type;
    private final boolean selector;

    public EntitySelector(
        int i,
        boolean bl,
        boolean bl2,
        Predicate<Entity> predicate,
        NumberPredicate numberPredicate,
        Function<Vec3d, Vec3d> function,
        @Nullable Box box,
        BiConsumer<Vec3d, List<? extends Entity>> biConsumer,
        boolean bl3,
        @Nullable String string,
        @Nullable UUID uUID,
        Class<? extends Entity> class_,
        boolean bl4
    ) {
        this.max = i;
        this.allowNonPlayers = bl;
        this.restrictOtherWorlds = bl2;
        this.predicate = predicate;
        this.range = numberPredicate;
        this.position = function;
        this.bounds = box;
        this.order = biConsumer;
        this.allowSelf = bl3;
        this.name = string;
        this.uuid = uUID;
        this.type = class_;
        this.selector = bl4;
    }

    public int getMax() {
        return this.max;
    }

    public boolean hasNonPlayers() {
        return this.allowNonPlayers;
    }

    public boolean hasSelf() {
        return this.allowSelf;
    }

    public boolean isRestrictOtherWorlds() {
        return this.restrictOtherWorlds;
    }

    private void checkPermissions(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
        if (this.selector && !commandSourceStack.hasPermissions(2)) {
            throw EntityArgument.SELECTOR_NOT_ALLOWED_EXCEPTION.create();
        }
    }

    public Entity findSingleEntity(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
        this.checkPermissions(commandSourceStack);
        List<? extends Entity> list = this.findEntities(commandSourceStack);
        if (list.isEmpty()) {
            throw EntityArgument.ENTITY_NOT_FOUND_EXCEPTION.create();
        } else if (list.size() > 1) {
            throw EntityArgument.TOO_MANY_ENTITIES_EXCEPTION.create();
        } else {
            return list.get(0);
        }
    }

    public List<? extends Entity> findEntities(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
        this.checkPermissions(commandSourceStack);
        if (!this.allowNonPlayers) {
            return this.findPlayers(commandSourceStack);
        }

        if (this.name != null) {
            ServerPlayerEntity serverPlayerEntity = commandSourceStack.getServer().getPlayerManager().get(this.name);
            return serverPlayerEntity == null ? Collections.emptyList() : Lists.newArrayList(serverPlayerEntity);
        }

        if (this.uuid != null) {
            for (ServerWorld serverWorld : commandSourceStack.getServer().worlds) {
                Entity entity = serverWorld.getEntity(this.uuid);
                if (entity != null) {
                    return Lists.newArrayList(entity);
                }
            }

            return Collections.emptyList();
        } else {
            Vec3d vec3d = this.position.apply(commandSourceStack.getPos());
            Predicate<Entity> predicate = this.getPredicate(vec3d);
            if (this.allowSelf) {
                return commandSourceStack.getEntity() != null && predicate.test(commandSourceStack.getEntity())
                    ? Lists.newArrayList(commandSourceStack.getEntity())
                    : Collections.emptyList();
            }

            List<Entity> list = Lists.newArrayList();
            if (this.isRestrictOtherWorlds()) {
                this.collectEntities(list, commandSourceStack.getWorld(), vec3d, predicate);
            } else {
                for (ServerWorld serverWorld2 : commandSourceStack.getServer().worlds) {
                    this.collectEntities(list, serverWorld2, vec3d, predicate);
                }
            }

            return this.sortAndLimit(vec3d, list);
        }
    }

    private void collectEntities(List<Entity> list, ServerWorld serverWorld, Vec3d vec3d, Predicate<Entity> predicate) {
        if (this.bounds != null) {
            list.addAll(serverWorld.getEntitiesOfType(this.type, this.bounds.move(vec3d), predicate::test));
        } else {
            list.addAll(serverWorld.getEntities(this.type, predicate::test));
        }
    }

    public ServerPlayerEntity findSinglePlayer(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
        this.checkPermissions(commandSourceStack);
        List<ServerPlayerEntity> list = this.findPlayers(commandSourceStack);
        if (list.size() != 1) {
            throw EntityArgument.PLAYER_NOT_FOUND_EXCEPTION.create();
        } else {
            return list.get(0);
        }
    }

    public List<ServerPlayerEntity> findPlayers(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
        this.checkPermissions(commandSourceStack);
        if (this.name != null) {
            ServerPlayerEntity serverPlayerEntity = commandSourceStack.getServer().getPlayerManager().get(this.name);
            return serverPlayerEntity == null ? Collections.emptyList() : Lists.newArrayList(serverPlayerEntity);
        }

        if (this.uuid != null) {
            ServerPlayerEntity serverPlayerEntity2 = commandSourceStack.getServer().getPlayerManager().get(this.uuid);
            return serverPlayerEntity2 == null ? Collections.emptyList() : Lists.newArrayList(serverPlayerEntity2);
        }

        Vec3d vec3d = this.position.apply(commandSourceStack.getPos());
        Predicate<Entity> predicate = this.getPredicate(vec3d);
        if (this.allowSelf) {
            if (commandSourceStack.getEntity() instanceof ServerPlayerEntity) {
                ServerPlayerEntity serverPlayerEntity3 = (ServerPlayerEntity)commandSourceStack.getEntity();
                if (predicate.test(serverPlayerEntity3)) {
                    return Lists.newArrayList(serverPlayerEntity3);
                }
            }

            return Collections.emptyList();
        } else {
            List<ServerPlayerEntity> list;
            if (this.isRestrictOtherWorlds()) {
                list = commandSourceStack.getWorld().getPlayers(ServerPlayerEntity.class, predicate::test);
            } else {
                list = Lists.newArrayList();

                for (ServerPlayerEntity serverPlayerEntity4 : commandSourceStack.getServer().getPlayerManager().getAll()) {
                    if (predicate.test(serverPlayerEntity4)) {
                        list.add(serverPlayerEntity4);
                    }
                }
            }

            return this.sortAndLimit(vec3d, list);
        }
    }

    private Predicate<Entity> getPredicate(Vec3d vec3d) {
        Predicate<Entity> predicate = this.predicate;
        if (this.bounds != null) {
            Box box = this.bounds.move(vec3d);
            predicate = predicate.and(entity -> box.intersects(entity.getShape()));
        }

        if (this.range != NumberPredicate.ANY) {
            double d = this.range.getMin() == null ? 0.0 : this.range.getMin() * this.range.getMin();
            double e = this.range.getMax() == null ? 0.0 : this.range.getMax() * this.range.getMax();
            predicate = predicate.and(entity -> {
                double f = entity.squaredDistanceTo(vec3d);
                return (this.range.getMin() == null || f >= d) && (this.range.getMax() == null || f <= e);
            });
        }

        return predicate;
    }

    private <T extends Entity> List<T> sortAndLimit(Vec3d vec3d, List<T> list) {
        if (list.size() > 1) {
            this.order.accept(vec3d, list);
        }

        return list.subList(0, Math.min(this.max, list.size()));
    }

    public static Text joinNames(List<? extends Entity> list) {
        return TextUtils.join(list, Entity::getDisplayName);
    }
}

