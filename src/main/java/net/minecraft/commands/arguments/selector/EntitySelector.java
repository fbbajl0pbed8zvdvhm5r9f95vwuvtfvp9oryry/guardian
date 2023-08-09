package net.minecraft.commands.arguments.selector;

import com.google.common.collect.Lists;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collections;
import java.util.Iterator;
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
    public static final BiConsumer<Vec3, List<? extends Entity>> ORDER_ARBITRARY = (vec3, list) -> {
    };
    private static final EntityTypeTest<Entity, ?> ANY_TYPE = new EntityTypeTest<Entity, Entity>() {
        public Entity tryCast(Entity entity) {
            return entity;
        }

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

    public EntitySelector(int i, boolean bl, boolean bl2, Predicate<Entity> predicate, MinMaxBounds.Doubles doubles, Function<Vec3, Vec3> function, @Nullable AABB aABB, BiConsumer<Vec3, List<? extends Entity>> biConsumer, boolean bl3, @Nullable String string, @Nullable UUID uUID, @Nullable EntityType<?> entityType, boolean bl4) {
        this.maxResults = i;
        this.includesEntities = bl;
        this.worldLimited = bl2;
        this.predicate = predicate;
        this.range = doubles;
        this.position = function;
        this.aabb = aABB;
        this.order = biConsumer;
        this.currentEntity = bl3;
        this.playerName = string;
        this.entityUUID = uUID;
        this.type = (EntityTypeTest)(entityType == null ? ANY_TYPE : entityType);
        this.usesSelector = bl4;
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

    private void checkPermissions(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
        if (this.usesSelector && !commandSourceStack.hasPermission(2)) {
            throw EntityArgument.ERROR_SELECTORS_NOT_ALLOWED.create();
        }
    }

    public Entity findSingleEntity(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
        this.checkPermissions(commandSourceStack);
        List<? extends Entity> list = this.findEntities(commandSourceStack);
        if (list.isEmpty()) {
            throw EntityArgument.NO_ENTITIES_FOUND.create();
        } else if (list.size() > 1) {
            throw EntityArgument.ERROR_NOT_SINGLE_ENTITY.create();
        } else {
            return (Entity)list.get(0);
        }
    }

    public List<? extends Entity> findEntities(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
        return this.findEntitiesRaw(commandSourceStack).stream().filter((entity) -> {
            return entity.getType().isEnabled(commandSourceStack.enabledFeatures());
        }).toList();
    }

    private List<? extends Entity> findEntitiesRaw(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
        this.checkPermissions(commandSourceStack);
        if (!this.includesEntities) {
            return this.findPlayers(commandSourceStack);
        } else if (this.playerName != null) {
            ServerPlayer serverPlayer = commandSourceStack.getServer().getPlayerList().getPlayerByName(this.playerName);
            return (List)(serverPlayer == null ? Collections.emptyList() : Lists.newArrayList((Object[])(serverPlayer)));
        } else if (this.entityUUID != null) {
            Iterator var7 = commandSourceStack.getServer().getAllLevels().iterator();

            Entity entity;
            do {
                if (!var7.hasNext()) {
                    return Collections.emptyList();
                }

                ServerLevel serverLevel = (ServerLevel)var7.next();
                entity = serverLevel.getEntity(this.entityUUID);
            } while(entity == null);

            return Lists.newArrayList((Object[])(entity));
        } else {
            Vec3 vec3 = (Vec3)this.position.apply(commandSourceStack.getPosition());
            Predicate<Entity> predicate = this.getPredicate(vec3);
            if (this.currentEntity) {
                return (List)(commandSourceStack.getEntity() != null && predicate.test(commandSourceStack.getEntity()) ? Lists.newArrayList((Object[])(commandSourceStack.getEntity())) : Collections.emptyList());
            } else {
                List<Entity> list = Lists.newArrayList();
                if (this.isWorldLimited()) {
                    this.addEntities(list, commandSourceStack.getLevel(), vec3, predicate);
                } else {
                    Iterator var5 = commandSourceStack.getServer().getAllLevels().iterator();

                    while(var5.hasNext()) {
                        ServerLevel serverLevel2 = (ServerLevel)var5.next();
                        this.addEntities(list, serverLevel2, vec3, predicate);
                    }
                }

                return this.sortAndLimit(vec3, list);
            }
        }
    }

    private void addEntities(List<Entity> list, ServerLevel serverLevel, Vec3 vec3, Predicate<Entity> predicate) {
        int i = this.getResultLimit();
        if (list.size() < i) {
            if (this.aabb != null) {
                serverLevel.getEntities(this.type, this.aabb.move(vec3), predicate, list, i);
            } else {
                serverLevel.getEntities(this.type, predicate, list, i);
            }

        }
    }

    private int getResultLimit() {
        return this.order == ORDER_ARBITRARY ? this.maxResults : Integer.MAX_VALUE;
    }

    public ServerPlayer findSinglePlayer(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
        this.checkPermissions(commandSourceStack);
        List<ServerPlayer> list = this.findPlayers(commandSourceStack);
        if (list.size() != 1) {
            throw EntityArgument.NO_PLAYERS_FOUND.create();
        } else {
            return (ServerPlayer)list.get(0);
        }
    }

    public List<ServerPlayer> findPlayers(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
        this.checkPermissions(commandSourceStack);
        ServerPlayer serverPlayer2;
        if (this.playerName != null) {
            serverPlayer2 = commandSourceStack.getServer().getPlayerList().getPlayerByName(this.playerName);
            return (List)(serverPlayer2 == null ? Collections.emptyList() : Lists.newArrayList((Object[])(serverPlayer2)));
        } else if (this.entityUUID != null) {
            serverPlayer2 = commandSourceStack.getServer().getPlayerList().getPlayer(this.entityUUID);
            return (List)(serverPlayer2 == null ? Collections.emptyList() : Lists.newArrayList((Object[])(serverPlayer2)));
        } else {
            Vec3 vec3 = (Vec3)this.position.apply(commandSourceStack.getPosition());
            Predicate<Entity> predicate = this.getPredicate(vec3);
            if (this.currentEntity) {
                Entity var10 = commandSourceStack.getEntity();
                if (var10 instanceof ServerPlayer) {
                    ServerPlayer serverPlayer3 = (ServerPlayer)var10;
                    if (predicate.test(serverPlayer3)) {
                        return Lists.newArrayList((Object[])(serverPlayer3));
                    }
                }

                return Collections.emptyList();
            } else {
                int i = this.getResultLimit();
                Object list2;
                if (this.isWorldLimited()) {
                    list2 = commandSourceStack.getLevel().getPlayers(predicate, i);
                } else {
                    list2 = Lists.newArrayList();
                    Iterator var6 = commandSourceStack.getServer().getPlayerList().getPlayers().iterator();

                    while(var6.hasNext()) {
                        ServerPlayer serverPlayer4 = (ServerPlayer)var6.next();
                        if (predicate.test(serverPlayer4)) {
                            ((List)list2).add(serverPlayer4);
                            if (((List)list2).size() >= i) {
                                return (List)list2;
                            }
                        }
                    }
                }

                return this.sortAndLimit(vec3, (List)list2);
            }
        }
    }

    private Predicate<Entity> getPredicate(Vec3 vec3) {
        Predicate<Entity> predicate = this.predicate;
        if (this.aabb != null) {
            AABB aABB = this.aabb.move(vec3);
            predicate = predicate.and((entity) -> {
                return aABB.intersects(entity.getBoundingBox());
            });
        }

        if (!this.range.isAny()) {
            predicate = predicate.and((entity) -> {
                return this.range.matchesSqr(entity.distanceToSqr(vec3));
            });
        }

        return predicate;
    }

    private <T extends Entity> List<T> sortAndLimit(Vec3 vec3, List<T> list) {
        if (list.size() > 1) {
            this.order.accept(vec3, list);
        }

        return list.subList(0, Math.min(this.maxResults, list.size()));
    }

    public static Component joinNames(List<? extends Entity> list) {
        return ComponentUtils.formatList(list, (Function)(Entity::getDisplayName));
    }
}

