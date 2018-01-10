package net.minecraft.command.argument;

import com.google.common.collect.Maps;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.ParameterizedCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementProgress;
import net.minecraft.advancement.PlayerAdvancements;
import net.minecraft.advancement.criterion.CriterionProgress;
import net.minecraft.advancement.criterion.NumberPredicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.resource.Identifier;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.scoreboard.team.AbstractTeam;
import net.minecraft.server.AdvancementManager;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

public class EntitySelectorOptions {
    private static final Map<String, EntitySelectorOption> OPTIONS = Maps.newHashMap();
    public static final ParameterizedCommandExceptionType UNKNOWN_EXCEPTION = new ParameterizedCommandExceptionType(
        "argument.entity.options.unknown", "Unknown option '${name}'", "name"
    );
    public static final SimpleCommandExceptionType NEGATIVE_DISTANCE_EXCEPTION = new SimpleCommandExceptionType(
        "argument.entity.options.distance.negative", "Distance cannot be negative"
    );
    public static final ParameterizedCommandExceptionType NOT_APPLICABLE_EXCEPTION = new ParameterizedCommandExceptionType(
        "argument.entity.options.duplicate", "Only one '${name}' allowed", "name"
    );
    public static final SimpleCommandExceptionType NEGATIVE_XP_EXCEPTION = new SimpleCommandExceptionType(
        "argument.entity.options.level.negative", "Level negative"
    );
    public static final SimpleCommandExceptionType LIMIT_TOO_SMALL_EXCEPTION = new SimpleCommandExceptionType(
        "argument.entity.options.limit.toosmall", "Limit must be at least 1"
    );
    public static final SimpleCommandExceptionType LIMIT_NOT_ALLOWED_EXCEPTION = new SimpleCommandExceptionType(
        "argument.entity.options.limit.inapplicable", "Limit is inapplicable for this selector type"
    );
    public static final SimpleCommandExceptionType SORT_NOT_ALLOWED_EXCEPTION = new SimpleCommandExceptionType(
        "argument.entity.options.sort.irreversible", "Sort is inapplicable for this selector type"
    );
    public static final ParameterizedCommandExceptionType UNKNOWN_ORDER_EXCEPTION = new ParameterizedCommandExceptionType(
        "argument.entity.options.sort.irreversible", "Invalid or unknown sort type '${name}'", "name"
    );
    public static final ParameterizedCommandExceptionType INVALID_GAME_MODE_EXCEPTION = new ParameterizedCommandExceptionType(
        "argument.entity.options.mode.invalid", "Invalid or unknown game mode '${name}'", "name"
    );
    public static final ParameterizedCommandExceptionType INVALID_ENTITY_TYPE_EXCEPTION = new ParameterizedCommandExceptionType(
        "argument.entity.options.type.invalid", "Invalid or unknown entity type '${type}'", "type"
    );

    public static void init() {
        if (OPTIONS.isEmpty()) {
            OPTIONS.put("name", entitySelectorParser -> {
                boolean bl = entitySelectorParser.shouldInvertValue();
                String string = entitySelectorParser.getReader().readString();
                entitySelectorParser.addPredicate(entity -> entity.getName().getContent().equals(string) != bl);
            });
            OPTIONS.put(
                "distance",
                entitySelectorParser -> {
                    if (entitySelectorParser.getDistance() != NumberPredicate.ANY) {
                        throw NOT_APPLICABLE_EXCEPTION.createWithContext(entitySelectorParser.getReader(), "distance");
                    }

                    int i = entitySelectorParser.getReader().getCursor();
                    NumberPredicate numberPredicate = NumberPredicate.fromString(entitySelectorParser.getReader(), true);
                    if ((numberPredicate.getMin() == null || !(numberPredicate.getMin() < 0.0F))
                        && (numberPredicate.getMax() == null || !(numberPredicate.getMax() < 0.0F))) {
                        entitySelectorParser.setDistance(numberPredicate);
                        entitySelectorParser.setRestrictOtherWorlds();
                    } else {
                        entitySelectorParser.getReader().setCursor(i);
                        throw NEGATIVE_DISTANCE_EXCEPTION.createWithContext(entitySelectorParser.getReader());
                    }
                }
            );
            OPTIONS.put(
                "level",
                entitySelectorParser -> {
                    if (entitySelectorParser.getXp() != NumberPredicate.ANY) {
                        throw NOT_APPLICABLE_EXCEPTION.createWithContext(entitySelectorParser.getReader(), "level");
                    }

                    int i = entitySelectorParser.getReader().getCursor();
                    NumberPredicate numberPredicate = NumberPredicate.fromString(entitySelectorParser.getReader(), true);
                    if ((numberPredicate.getMin() == null || !(numberPredicate.getMin() < 0.0F))
                        && (numberPredicate.getMax() == null || !(numberPredicate.getMax() < 0.0F))) {
                        entitySelectorParser.setXp(numberPredicate);
                        entitySelectorParser.setAllowNonPlayers(false);
                    } else {
                        entitySelectorParser.getReader().setCursor(i);
                        throw NEGATIVE_XP_EXCEPTION.createWithContext(entitySelectorParser.getReader());
                    }
                }
            );
            OPTIONS.put("x", entitySelectorParser -> {
                entitySelectorParser.setRestrictOtherWorlds();
                entitySelectorParser.setX(entitySelectorParser.getReader().readDouble());
            });
            OPTIONS.put("y", entitySelectorParser -> {
                entitySelectorParser.setRestrictOtherWorlds();
                entitySelectorParser.setY(entitySelectorParser.getReader().readDouble());
            });
            OPTIONS.put("z", entitySelectorParser -> {
                entitySelectorParser.setRestrictOtherWorlds();
                entitySelectorParser.setZ(entitySelectorParser.getReader().readDouble());
            });
            OPTIONS.put("dx", entitySelectorParser -> {
                entitySelectorParser.setRestrictOtherWorlds();
                entitySelectorParser.setDx(entitySelectorParser.getReader().readDouble());
            });
            OPTIONS.put("dy", entitySelectorParser -> {
                entitySelectorParser.setRestrictOtherWorlds();
                entitySelectorParser.setDy(entitySelectorParser.getReader().readDouble());
            });
            OPTIONS.put("dz", entitySelectorParser -> {
                entitySelectorParser.setRestrictOtherWorlds();
                entitySelectorParser.setDz(entitySelectorParser.getReader().readDouble());
            });
            OPTIONS.put("x_rotation", entitySelectorParser -> {
                if (entitySelectorParser.getXp() != NumberPredicate.ANY) {
                    throw NOT_APPLICABLE_EXCEPTION.createWithContext(entitySelectorParser.getReader(), "x_rotation");
                }

                entitySelectorParser.setPitch(NumberPredicate.fromString(entitySelectorParser.getReader(), true, MathHelper::wrapDegrees));
            });
            OPTIONS.put("y_rotation", entitySelectorParser -> {
                if (entitySelectorParser.getXp() != NumberPredicate.ANY) {
                    throw NOT_APPLICABLE_EXCEPTION.createWithContext(entitySelectorParser.getReader(), "y_rotation");
                }

                entitySelectorParser.setYaw(NumberPredicate.fromString(entitySelectorParser.getReader(), true, MathHelper::wrapDegrees));
            });
            OPTIONS.put("limit", entitySelectorParser -> {
                if (entitySelectorParser.hasSelf()) {
                    throw LIMIT_NOT_ALLOWED_EXCEPTION.createWithContext(entitySelectorParser.getReader());
                }

                int i = entitySelectorParser.getReader().getCursor();
                int j = entitySelectorParser.getReader().readInt();
                if (j < 1) {
                    entitySelectorParser.getReader().setCursor(i);
                    throw LIMIT_TOO_SMALL_EXCEPTION.createWithContext(entitySelectorParser.getReader());
                }

                entitySelectorParser.setMax(j);
            });
            OPTIONS.put("sort", entitySelectorParser -> {
                if (entitySelectorParser.hasSelf()) {
                    throw SORT_NOT_ALLOWED_EXCEPTION.createWithContext(entitySelectorParser.getReader());
                }

                int i = entitySelectorParser.getReader().getCursor();
                String string = entitySelectorParser.getReader().readUnquotedString();
                BiConsumer<Vec3d, List<? extends Entity>> biConsumer;
                switch (string) {
                    case "nearest":
                        biConsumer = EntitySelectorParser.ORDER_NEAREST;
                        break;
                    case "furthest":
                        biConsumer = EntitySelectorParser.ORDER_FURTHEST;
                        break;
                    case "random":
                        biConsumer = EntitySelectorParser.ORDER_RANDOM;
                        break;
                    case "arbitrary":
                        biConsumer = EntitySelectorParser.ORDER_ARBITRARY;
                        break;
                    default:
                        entitySelectorParser.getReader().setCursor(i);
                        throw UNKNOWN_ORDER_EXCEPTION.createWithContext(entitySelectorParser.getReader(), string);
                }

                entitySelectorParser.setOrder(biConsumer);
            });
            OPTIONS.put("gamemode", entitySelectorParser -> {
                int i = entitySelectorParser.getReader().getCursor();
                boolean bl = entitySelectorParser.shouldInvertValue();
                String string = entitySelectorParser.getReader().readUnquotedString();
                GameMode gameMode = GameMode.byKeyOrDefault(string, GameMode.NOT_SET);
                if (gameMode == GameMode.NOT_SET) {
                    entitySelectorParser.getReader().setCursor(i);
                    throw INVALID_GAME_MODE_EXCEPTION.createWithContext(entitySelectorParser.getReader(), string);
                }

                entitySelectorParser.setAllowNonPlayers(false);
                entitySelectorParser.addPredicate(entity -> {
                    if (!(entity instanceof ServerPlayerEntity)) {
                        return false;
                    }

                    GameMode gameMode2 = ((ServerPlayerEntity)entity).interactionManager.getGameMode();
                    return bl ? gameMode2 != gameMode : gameMode2 == gameMode;
                });
            });
            OPTIONS.put("team", entitySelectorParser -> {
                boolean bl = entitySelectorParser.shouldInvertValue();
                String string = entitySelectorParser.getReader().readUnquotedString();
                entitySelectorParser.addPredicate(entity -> {
                    if (!(entity instanceof LivingEntity)) {
                        return false;
                    }

                    AbstractTeam abstractTeam = entity.getTeam();
                    String string2 = abstractTeam == null ? "" : abstractTeam.getName();
                    return string2.equals(string) != bl;
                });
            });
            OPTIONS.put("type", entitySelectorParser -> {
                int i = entitySelectorParser.getReader().getCursor();
                boolean bl = entitySelectorParser.shouldInvertValue();
                Identifier identifier = Identifier.parse(entitySelectorParser.getReader());
                EntityType<?> entityType = EntityType.REGISTRY.get(identifier);
                if (entityType == null) {
                    entitySelectorParser.getReader().setCursor(i);
                    throw INVALID_ENTITY_TYPE_EXCEPTION.createWithContext(entitySelectorParser.getReader(), identifier.toString());
                }

                if (Objects.equals(EntityType.PLAYER, entityType) && !bl) {
                    entitySelectorParser.setAllowNonPlayers(false);
                }

                entitySelectorParser.addPredicate(entity -> Objects.equals(entityType, entity.getType()) != bl);
            });
            OPTIONS.put(
                "tag",
                entitySelectorParser -> {
                    boolean bl = entitySelectorParser.shouldInvertValue();
                    String string = entitySelectorParser.getReader().readUnquotedString();
                    entitySelectorParser.addPredicate(
                        entity -> "".equals(string) ? entity.getCommandTags().isEmpty() != bl : entity.getCommandTags().contains(string) != bl
                    );
                }
            );
            OPTIONS.put("nbt", entitySelectorParser -> {
                boolean bl = entitySelectorParser.shouldInvertValue();
                NbtCompound nbtCompound = new SnbtParser(entitySelectorParser.getReader()).readCompound();
                entitySelectorParser.addPredicate(entity -> {
                    NbtCompound nbtCompound2 = entity.writeNbtWithoutId(new NbtCompound());
                    if (entity instanceof ServerPlayerEntity) {
                        ItemStack itemStack = ((ServerPlayerEntity)entity).inventory.getSelectedItem();
                        if (!itemStack.isEmpty()) {
                            nbtCompound2.put("SelectedItem", itemStack.writeNbt(new NbtCompound()));
                        }
                    }

                    return NbtUtils.matches(nbtCompound, nbtCompound2, true) != bl;
                });
            });
            OPTIONS.put("scores", entitySelectorParser -> {
                StringReader stringReader = entitySelectorParser.getReader();
                Map<String, NumberPredicate> map = Maps.newHashMap();
                stringReader.expect('{');

                while (stringReader.canRead() && stringReader.peek() != '}') {
                    String string = stringReader.readUnquotedString();
                    stringReader.expect('=');
                    NumberPredicate numberPredicate = NumberPredicate.fromString(stringReader, false);
                    map.put(string, numberPredicate);
                    if (stringReader.canRead() && stringReader.peek() == ',') {
                        stringReader.skip();
                    }
                }

                stringReader.expect('}');
                if (!map.isEmpty()) {
                    entitySelectorParser.addPredicate(entity -> {
                        Scoreboard scoreboard = entity.getServer().getScoreboard();
                        String stringx = entity.getScoreboardName();

                        for (Entry<String, NumberPredicate> entry : map.entrySet()) {
                            ScoreboardObjective scoreboardObjective = scoreboard.getObjective(entry.getKey());
                            if (scoreboardObjective == null) {
                                return false;
                            }

                            if (!scoreboard.hasScore(stringx, scoreboardObjective)) {
                                return false;
                            }

                            ScoreboardScore scoreboardScore = scoreboard.getScore(stringx, scoreboardObjective);
                            int i = scoreboardScore.get();
                            if (!entry.getValue().matches(i)) {
                                return false;
                            }
                        }

                        return true;
                    });
                }
            });
            OPTIONS.put("advancements", entitySelectorParser -> {
                StringReader stringReader = entitySelectorParser.getReader();
                Map<Identifier, Predicate<AdvancementProgress>> map = Maps.newHashMap();
                stringReader.expect('{');

                while (stringReader.canRead() && stringReader.peek() != '}') {
                    Identifier identifier = Identifier.parse(stringReader);
                    stringReader.expect('=');
                    if (stringReader.canRead() && stringReader.peek() == '{') {
                        Map<String, Predicate<CriterionProgress>> map2 = Maps.newHashMap();
                        stringReader.expect('{');

                        while (stringReader.canRead() && stringReader.peek() != '}') {
                            String string = stringReader.readUnquotedString();
                            stringReader.expect('=');
                            boolean bl = stringReader.readBoolean();
                            map2.put(string, criterionProgress -> criterionProgress.isComplete() == bl);
                            if (stringReader.canRead() && stringReader.peek() == ',') {
                                stringReader.skip();
                            }
                        }

                        stringReader.expect('}');
                        map.put(identifier, advancementProgress -> {
                            for (Entry<String, Predicate<CriterionProgress>> entry : map2.entrySet()) {
                                CriterionProgress criterionProgress = advancementProgress.getCriterion(entry.getKey());
                                if (criterionProgress == null || !entry.getValue().test(criterionProgress)) {
                                    return false;
                                }
                            }

                            return true;
                        });
                    } else {
                        boolean bl2 = stringReader.readBoolean();
                        map.put(identifier, advancementProgress -> advancementProgress.isComplete() == bl2);
                    }

                    if (stringReader.canRead() && stringReader.peek() == ',') {
                        stringReader.skip();
                    }
                }

                stringReader.expect('}');
                if (!map.isEmpty()) {
                    entitySelectorParser.addPredicate(entity -> {
                        if (!(entity instanceof ServerPlayerEntity)) {
                            return false;
                        }

                        ServerPlayerEntity serverPlayerEntity = (ServerPlayerEntity)entity;
                        PlayerAdvancements playerAdvancements = serverPlayerEntity.getAdvancements();
                        AdvancementManager advancementManager = serverPlayerEntity.getServer().getAdvancements();

                        for (Entry<Identifier, Predicate<AdvancementProgress>> entry : map.entrySet()) {
                            Advancement advancement = advancementManager.get(entry.getKey());
                            if (advancement == null || !entry.getValue().test(playerAdvancements.getProgress(advancement))) {
                                return false;
                            }
                        }

                        return true;
                    });
                    entitySelectorParser.setAllowNonPlayers(false);
                }
            });
        }
    }

    public static void get(EntitySelectorParser entitySelectorParser, String string, int i) throws CommandSyntaxException {
        EntitySelectorOption entitySelectorOption = OPTIONS.get(string);
        if (entitySelectorOption != null) {
            entitySelectorOption.handle(entitySelectorParser);
        } else {
            entitySelectorParser.getReader().setCursor(i);
            throw UNKNOWN_EXCEPTION.createWithContext(entitySelectorParser.getReader(), string);
        }
    }
}

