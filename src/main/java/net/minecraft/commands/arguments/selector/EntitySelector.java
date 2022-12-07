package net.minecraft.commands.arguments.selector;

import com.google.common.collect.Lists;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class EntitySelector {
    public static final int INFINITE = Integer.MAX_VALUE;
    public static final BiConsumer<Vec3, List<? extends Entity>> ORDER_ARBITRARY = (vec3, list) -> {};
    private static final EntityTypeTest<Entity, ?> ANY_TYPE = new EntityTypeTest<Entity, Entity>() {
        public Entity tryCast(Entity entity) {
            return entity;
        }

        @Override
        public Class<? extends Entity> getBaseClass() {
            return Entity.class;
        }
    };
    private final int maxResults;
    private final boolean includesEntities;
    private final boolean worldLimited;
    private final Predicate<Entity> predicate;
    private final MinMaxBounds.Doubles range;
    private final Function<Vec3, Vec3> position;
    @Nullable
    private final AABB aabb;
    private final BiConsumer<Vec3, List<? extends Entity>> order;
    private final boolean currentEntity;
    @Nullable
    private final String playerName;
    @Nullable
    private final UUID entityUUID;
    private final EntityTypeTest<Entity, ?> type;
    private final boolean usesSelector;

    public EntitySelector(
        int maxResults,
        boolean includeEntities,
        boolean worldLimited,
        Predicate<Entity> predicate,
        MinMaxBounds.Doubles range,
        Function<Vec3, Vec3> positions,
        @Nullable AABB aabb,
        BiConsumer<Vec3, List<? extends Entity>> order,
        boolean currentEntity,
        @Nullable String playerName,
        @Nullable UUID entityUUID,
        @Nullable EntityType<?> type,
        boolean usesSelector
    ) {
        this.maxResults = maxResults;
        this.includesEntities = includeEntities;
        this.worldLimited = worldLimited;
        this.predicate = predicate;
        this.range = range;
        this.position = positions;
        this.aabb = aabb;
        this.order = order;
        this.currentEntity = currentEntity;
        this.playerName = playerName;
        this.entityUUID = entityUUID;
        this.type = type == null ? ANY_TYPE : type;
        this.usesSelector = usesSelector;
    }

    public int getMaxResults() {
        return this.maxResults;
    }

    public boolean includesEntities() {
        return this.includesEntities;
    }

    public boolean isSelfSelector() {
        return this.currentEntity;
    }

    public boolean isWorldLimited() {
        return this.worldLimited;
    }

    public boolean usesSelector() {
        return this.usesSelector;
    }

    private void checkPermissions(CommandSourceStack source) throws CommandSyntaxException {
        if (this.usesSelector && !source.hasPermission(2)) {
            throw EntityArgument.ERROR_SELECTORS_NOT_ALLOWED.create();
        }
    }

    public Entity findSingleEntity(CommandSourceStack source) throws CommandSyntaxException {
        this.checkPermissions(source);
        List<? extends Entity> list = this.findEntities(source);
        if (list.isEmpty()) {
            throw EntityArgument.NO_ENTITIES_FOUND.create();
        } else if (list.size() > 1) {
            throw EntityArgument.ERROR_NOT_SINGLE_ENTITY.create();
        } else {
            return list.get(0);
        }
    }

    public List<? extends Entity> findEntities(CommandSourceStack source) throws CommandSyntaxException {
        return this.findEntitiesRaw(source).stream().filter(entity -> entity.getType().isEnabled(source.enabledFeatures())).toList();
    }

    private List<? extends Entity> findEntitiesRaw(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
        this.checkPermissions(commandSourceStack);
        if (!this.includesEntities) {
            return this.findPlayers(commandSourceStack);
        }

        if (this.playerName != null) {
            ServerPlayer serverPlayer = commandSourceStack.getServer().getPlayerList().getPlayerByName(this.playerName);
            return serverPlayer == null ? Collections.emptyList() : Lists.newArrayList(serverPlayer);
        }

        if (this.entityUUID != null) {
            for (ServerLevel serverLevel : commandSourceStack.getServer().getAllLevels()) {
                Entity entity = serverLevel.getEntity(this.entityUUID);
                if (entity != null) {
                    return Lists.newArrayList(entity);
                }
            }

            return Collections.emptyList();
        } else {
            Vec3 vec3 = this.position.apply(commandSourceStack.getPosition());
            Predicate<Entity> predicate = this.getPredicate(vec3);
            if (this.currentEntity) {
                return commandSourceStack.getEntity() != null && predicate.test(commandSourceStack.getEntity())
                    ? Lists.newArrayList(commandSourceStack.getEntity())
                    : Collections.emptyList();
            }

            List<Entity> list = Lists.newArrayList();
            if (this.isWorldLimited()) {
                this.addEntities(list, commandSourceStack.getLevel(), vec3, predicate);
            } else {
                for (ServerLevel serverLevel2 : commandSourceStack.getServer().getAllLevels()) {
                    this.addEntities(list, serverLevel2, vec3, predicate);
                }
            }

            return this.sortAndLimit(vec3, list);
        }
    }

    /**
     * Gets all entities matching this selector, and adds them to the passed list.
     */
    private void addEntities(List<Entity> result, ServerLevel level, Vec3 pos, Predicate<Entity> predicate) {
        int i = this.getResultLimit();
        if (result.size() < i) {
            if (this.aabb != null) {
                level.getEntities(this.type, this.aabb.move(pos), predicate, result, i);
            } else {
                level.getEntities(this.type, predicate, result, i);
            }
        }
    }

    private int getResultLimit() {
        return this.order == ORDER_ARBITRARY ? this.maxResults : Integer.MAX_VALUE;
    }

    public ServerPlayer findSinglePlayer(CommandSourceStack source) throws CommandSyntaxException {
        this.checkPermissions(source);
        List<ServerPlayer> list = this.findPlayers(source);
        if (list.size() != 1) {
            throw EntityArgument.NO_PLAYERS_FOUND.create();
        } else {
            return list.get(0);
        }
    }

    public List<ServerPlayer> findPlayers(CommandSourceStack source) throws CommandSyntaxException {
        this.checkPermissions(source);
        if (this.playerName != null) {
            ServerPlayer serverPlayer = source.getServer().getPlayerList().getPlayerByName(this.playerName);
            return serverPlayer == null ? Collections.emptyList() : Lists.newArrayList(serverPlayer);
        }

        if (this.entityUUID != null) {
            ServerPlayer serverPlayer2 = source.getServer().getPlayerList().getPlayer(this.entityUUID);
            return serverPlayer2 == null ? Collections.emptyList() : Lists.newArrayList(serverPlayer2);
        }

        Vec3 vec3 = this.position.apply(source.getPosition());
        Predicate<Entity> predicate = this.getPredicate(vec3);
        if (this.currentEntity) {
            if (source.getEntity() instanceof ServerPlayer) {
                ServerPlayer serverPlayer3 = (ServerPlayer)source.getEntity();
                if (predicate.test(serverPlayer3)) {
                    return Lists.newArrayList(serverPlayer3);
                }
            }

            return Collections.emptyList();
        } else {
            int i = this.getResultLimit();
            List<ServerPlayer> list;
            if (this.isWorldLimited()) {
                list = source.getLevel().getPlayers(predicate, i);
            } else {
                list = Lists.newArrayList();

                for (ServerPlayer serverPlayer4 : source.getServer().getPlayerList().getPlayers()) {
                    if (predicate.test(serverPlayer4)) {
                        list.add(serverPlayer4);
                        if (list.size() >= i) {
                            return list;
                        }
                    }
                }
            }

            return this.sortAndLimit(vec3, list);
        }
    }

    /**
     * Returns a modified version of the predicate on this selector that also checks the AABB and distance.
     */
    private Predicate<Entity> getPredicate(Vec3 pos) {
        Predicate<Entity> predicate = this.predicate;
        if (this.aabb != null) {
            AABB aABB = this.aabb.move(pos);
            predicate = predicate.and(entity -> aABB.intersects(entity.getBoundingBox()));
        }

        if (!this.range.isAny()) {
            predicate = predicate.and(entity -> this.range.matchesSqr(entity.distanceToSqr(pos)));
        }

        return predicate;
    }

    private <T extends Entity> List<T> sortAndLimit(Vec3 pos, List<T> entities) {
        if (entities.size() > 1) {
            this.order.accept(pos, entities);
        }

        return entities.subList(0, Math.min(this.maxResults, entities.size()));
    }

    public static Component joinNames(List<? extends Entity> names) {
        return ComponentUtils.formatList(names, Entity::getDisplayName);
    }
}

