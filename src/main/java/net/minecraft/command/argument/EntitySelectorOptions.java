package net.minecraft.command.argument;

import com.google.common.collect.Maps;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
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
import net.minecraft.advancement.criterion.WrappedNumberPredicate;
import net.minecraft.command.SuggestionProvider;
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
import net.minecraft.tag.Tag;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_41742216;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.GameMode;

public class EntitySelectorOptions {
    private static final Map<String, EntitySelectorOptions.Option> OPTIONS = Maps.newHashMap();
    public static final DynamicCommandExceptionType UNKNOWN_EXCEPTION = new DynamicCommandExceptionType(
        object -> new TranslatableText("argument.entity.options.unknown", object)
    );
    public static final DynamicCommandExceptionType NOT_APPLICABLE_EXCEPTION = new DynamicCommandExceptionType(
        object -> new TranslatableText("argument.entity.options.inapplicable", object)
    );
    public static final SimpleCommandExceptionType NEGATIVE_DISTANCE_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("argument.entity.options.distance.negative")
    );
    public static final SimpleCommandExceptionType NEGATIVE_XP_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("argument.entity.options.level.negative")
    );
    public static final SimpleCommandExceptionType LIMIT_TOO_SMALL_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("argument.entity.options.limit.toosmall")
    );
    public static final DynamicCommandExceptionType UNKNOWN_ORDER_EXCEPTION = new DynamicCommandExceptionType(
        object -> new TranslatableText("argument.entity.options.sort.irreversible", object)
    );
    public static final DynamicCommandExceptionType INVALID_GAME_MODE_EXCEPTION = new DynamicCommandExceptionType(
        object -> new TranslatableText("argument.entity.options.mode.invalid", object)
    );
    public static final DynamicCommandExceptionType INVALID_ENTITY_TYPE_EXCEPTION = new DynamicCommandExceptionType(
        object -> new TranslatableText("argument.entity.options.type.invalid", object)
    );

    private static void register(String string, EntitySelectorOptions.Modifier modifier, Predicate<EntitySelectorParser> predicate, Text text) {
        OPTIONS.put(string, new EntitySelectorOptions.Option(modifier, predicate, text));
    }

    public static void init() {
        if (OPTIONS.isEmpty()) {
            register("name", entitySelectorParser -> {
                int i = entitySelectorParser.getReader().getCursor();
                boolean bl = entitySelectorParser.shouldInvertValue();
                String string = entitySelectorParser.getReader().readString();
                if (entitySelectorParser.hasNotName() && !bl) {
                    entitySelectorParser.getReader().setCursor(i);
                    throw NOT_APPLICABLE_EXCEPTION.createWithContext(entitySelectorParser.getReader(), "name");
                }

                if (bl) {
                    entitySelectorParser.setHasNotName(true);
                } else {
                    entitySelectorParser.setHasName(true);
                }

                entitySelectorParser.addPredicate(entity -> entity.getName().getContent().equals(string) != bl);
            }, entitySelectorParser -> !entitySelectorParser.hasName(), new TranslatableText("argument.entity.options.name.description"));
            register("distance", entitySelectorParser -> {
                int i = entitySelectorParser.getReader().getCursor();
                NumberPredicate.Floats floats = NumberPredicate.Floats.fromString(entitySelectorParser.getReader());
                if ((floats.getMin() == null || !((Float)floats.getMin() < 0.0F)) && (floats.getMax() == null || !((Float)floats.getMax() < 0.0F))) {
                    entitySelectorParser.setDistance(floats);
                    entitySelectorParser.setRestrictOtherWorlds();
                } else {
                    entitySelectorParser.getReader().setCursor(i);
                    throw NEGATIVE_DISTANCE_EXCEPTION.createWithContext(entitySelectorParser.getReader());
                }
            }, entitySelectorParser -> entitySelectorParser.getDistance().isAny(), new TranslatableText("argument.entity.options.distance.description"));
            register("level", entitySelectorParser -> {
                int i = entitySelectorParser.getReader().getCursor();
                NumberPredicate.Ints ints = NumberPredicate.Ints.fromString(entitySelectorParser.getReader());
                if ((ints.getMin() == null || (Integer)ints.getMin() >= 0) && (ints.getMax() == null || (Integer)ints.getMax() >= 0)) {
                    entitySelectorParser.setXp(ints);
                    entitySelectorParser.setAllowNonPlayers(false);
                } else {
                    entitySelectorParser.getReader().setCursor(i);
                    throw NEGATIVE_XP_EXCEPTION.createWithContext(entitySelectorParser.getReader());
                }
            }, entitySelectorParser -> entitySelectorParser.getXp().isAny(), new TranslatableText("argument.entity.options.level.description"));
            register("x", entitySelectorParser -> {
                entitySelectorParser.setRestrictOtherWorlds();
                entitySelectorParser.setX(entitySelectorParser.getReader().readDouble());
            }, entitySelectorParser -> entitySelectorParser.getX() == null, new TranslatableText("argument.entity.options.x.description"));
            register("y", entitySelectorParser -> {
                entitySelectorParser.setRestrictOtherWorlds();
                entitySelectorParser.setY(entitySelectorParser.getReader().readDouble());
            }, entitySelectorParser -> entitySelectorParser.getY() == null, new TranslatableText("argument.entity.options.y.description"));
            register("z", entitySelectorParser -> {
                entitySelectorParser.setRestrictOtherWorlds();
                entitySelectorParser.setZ(entitySelectorParser.getReader().readDouble());
            }, entitySelectorParser -> entitySelectorParser.getZ() == null, new TranslatableText("argument.entity.options.z.description"));
            register("dx", entitySelectorParser -> {
                entitySelectorParser.setRestrictOtherWorlds();
                entitySelectorParser.setDx(entitySelectorParser.getReader().readDouble());
            }, entitySelectorParser -> entitySelectorParser.getDx() == null, new TranslatableText("argument.entity.options.dx.description"));
            register("dy", entitySelectorParser -> {
                entitySelectorParser.setRestrictOtherWorlds();
                entitySelectorParser.setDy(entitySelectorParser.getReader().readDouble());
            }, entitySelectorParser -> entitySelectorParser.getDy() == null, new TranslatableText("argument.entity.options.dy.description"));
            register("dz", entitySelectorParser -> {
                entitySelectorParser.setRestrictOtherWorlds();
                entitySelectorParser.setDz(entitySelectorParser.getReader().readDouble());
            }, entitySelectorParser -> entitySelectorParser.getDz() == null, new TranslatableText("argument.entity.options.dz.description"));
            register(
                "x_rotation",
                entitySelectorParser -> entitySelectorParser.setPitch(
                    WrappedNumberPredicate.fromString(entitySelectorParser.getReader(), true, MathHelper::wrapDegrees)
                ),
                entitySelectorParser -> entitySelectorParser.getPitch() == WrappedNumberPredicate.ANY,
                new TranslatableText("argument.entity.options.x_rotation.description")
            );
            register(
                "y_rotation",
                entitySelectorParser -> entitySelectorParser.setYaw(
                    WrappedNumberPredicate.fromString(entitySelectorParser.getReader(), true, MathHelper::wrapDegrees)
                ),
                entitySelectorParser -> entitySelectorParser.getYaw() == WrappedNumberPredicate.ANY,
                new TranslatableText("argument.entity.options.y_rotation.description")
            );
            register(
                "limit",
                entitySelectorParser -> {
                    int i = entitySelectorParser.getReader().getCursor();
                    int j = entitySelectorParser.getReader().readInt();
                    if (j < 1) {
                        entitySelectorParser.getReader().setCursor(i);
                        throw LIMIT_TOO_SMALL_EXCEPTION.createWithContext(entitySelectorParser.getReader());
                    }

                    entitySelectorParser.setMax(j);
                    entitySelectorParser.setHasLimit(true);
                },
                entitySelectorParser -> !entitySelectorParser.hasSelf() && !entitySelectorParser.hasLimit(),
                new TranslatableText("argument.entity.options.limit.description")
            );
            register(
                "sort",
                entitySelectorParser -> {
                    int i = entitySelectorParser.getReader().getCursor();
                    String string = entitySelectorParser.getReader().readUnquotedString();
                    entitySelectorParser.setSuggestions(
                        (suggestionsBuilder, consumer) -> SuggestionProvider.suggestMatching(
                            Arrays.asList("nearest", "furthest", "random", "arbitrary"), suggestionsBuilder
                        )
                    );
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
                    entitySelectorParser.setHasOrder(true);
                },
                entitySelectorParser -> !entitySelectorParser.hasSelf() && !entitySelectorParser.hasOrder(),
                new TranslatableText("argument.entity.options.sort.description")
            );
            register("gamemode", entitySelectorParser -> {
                entitySelectorParser.setSuggestions((suggestionsBuilder, consumer) -> {
                    String stringx = suggestionsBuilder.getRemaining().toLowerCase(Locale.ROOT);
                    boolean blx = !entitySelectorParser.hasNotGameMode();
                    boolean bl2 = true;
                    if (!stringx.isEmpty()) {
                        if (stringx.charAt(0) == '!') {
                            blx = false;
                            stringx = stringx.substring(1);
                        } else {
                            bl2 = false;
                        }
                    }

                    for (GameMode gameModex : GameMode.values()) {
                        if (gameModex != GameMode.NOT_SET && gameModex.getKey().toLowerCase(Locale.ROOT).startsWith(stringx)) {
                            if (bl2) {
                                suggestionsBuilder.suggest('!' + gameModex.getKey());
                            }

                            if (blx) {
                                suggestionsBuilder.suggest(gameModex.getKey());
                            }
                        }
                    }

                    return suggestionsBuilder.buildFuture();
                });
                int i = entitySelectorParser.getReader().getCursor();
                boolean bl = entitySelectorParser.shouldInvertValue();
                if (entitySelectorParser.hasNotGameMode() && !bl) {
                    entitySelectorParser.getReader().setCursor(i);
                    throw NOT_APPLICABLE_EXCEPTION.createWithContext(entitySelectorParser.getReader(), "gamemode");
                }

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
                if (bl) {
                    entitySelectorParser.setHasNotGameMode(true);
                } else {
                    entitySelectorParser.setHasGameMode(true);
                }
            }, entitySelectorParser -> !entitySelectorParser.hasGameMode(), new TranslatableText("argument.entity.options.gamemode.description"));
            register("team", entitySelectorParser -> {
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
                if (bl) {
                    entitySelectorParser.setHasNotTeam(true);
                } else {
                    entitySelectorParser.setHasTeam(true);
                }
            }, entitySelectorParser -> !entitySelectorParser.hasTeam(), new TranslatableText("argument.entity.options.team.description"));
            register("type", entitySelectorParser -> {
                entitySelectorParser.setSuggestions((suggestionsBuilder, consumer) -> {
                    SuggestionProvider.suggestResource(Registry.ENTITY_TYPE.keySet(), suggestionsBuilder, String.valueOf('!'));
                    SuggestionProvider.suggestResource(C_41742216.m_19386046().getKeys(), suggestionsBuilder, "!#");
                    if (!entitySelectorParser.hasNotType()) {
                        SuggestionProvider.suggestResource(Registry.ENTITY_TYPE.keySet(), suggestionsBuilder);
                        SuggestionProvider.suggestResource(C_41742216.m_19386046().getKeys(), suggestionsBuilder, String.valueOf('#'));
                    }

                    return suggestionsBuilder.buildFuture();
                });
                int i = entitySelectorParser.getReader().getCursor();
                boolean bl = entitySelectorParser.shouldInvertValue();
                if (entitySelectorParser.hasNotType() && !bl) {
                    entitySelectorParser.getReader().setCursor(i);
                    throw NOT_APPLICABLE_EXCEPTION.createWithContext(entitySelectorParser.getReader(), "type");
                }

                if (bl) {
                    entitySelectorParser.setHasNotType();
                }

                if (entitySelectorParser.m_52705830()) {
                    Identifier identifier = Identifier.parse(entitySelectorParser.getReader());
                    Tag<EntityType<?>> tag = C_41742216.m_19386046().get(identifier);
                    if (tag == null) {
                        entitySelectorParser.getReader().setCursor(i);
                        throw INVALID_ENTITY_TYPE_EXCEPTION.createWithContext(entitySelectorParser.getReader(), identifier.toString());
                    }

                    entitySelectorParser.addPredicate(entity -> tag.contains(entity.getType()) != bl);
                } else {
                    Identifier identifier2 = Identifier.parse(entitySelectorParser.getReader());
                    EntityType<? extends Entity> entityType = (EntityType<? extends Entity>)Registry.ENTITY_TYPE.getOrDefault(identifier2);
                    if (entityType == null) {
                        entitySelectorParser.getReader().setCursor(i);
                        throw INVALID_ENTITY_TYPE_EXCEPTION.createWithContext(entitySelectorParser.getReader(), identifier2.toString());
                    }

                    if (Objects.equals(EntityType.PLAYER, entityType) && !bl) {
                        entitySelectorParser.setAllowNonPlayers(false);
                    }

                    entitySelectorParser.addPredicate(entity -> Objects.equals(entityType, entity.getType()) != bl);
                    if (!bl) {
                        entitySelectorParser.setType(entityType.getType());
                    }
                }
            }, entitySelectorParser -> !entitySelectorParser.hasType(), new TranslatableText("argument.entity.options.type.description"));
            register(
                "tag",
                entitySelectorParser -> {
                    boolean bl = entitySelectorParser.shouldInvertValue();
                    String string = entitySelectorParser.getReader().readUnquotedString();
                    entitySelectorParser.addPredicate(
                        entity -> "".equals(string) ? entity.getCommandTags().isEmpty() != bl : entity.getCommandTags().contains(string) != bl
                    );
                },
                entitySelectorParser -> true,
                new TranslatableText("argument.entity.options.tag.description")
            );
            register("nbt", entitySelectorParser -> {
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
            }, entitySelectorParser -> true, new TranslatableText("argument.entity.options.nbt.description"));
            register("scores", entitySelectorParser -> {
                StringReader stringReader = entitySelectorParser.getReader();
                Map<String, NumberPredicate.Ints> map = Maps.newHashMap();
                stringReader.expect('{');
                stringReader.skipWhitespace();

                while (stringReader.canRead() && stringReader.peek() != '}') {
                    stringReader.skipWhitespace();
                    String string = stringReader.readUnquotedString();
                    stringReader.skipWhitespace();
                    stringReader.expect('=');
                    stringReader.skipWhitespace();
                    NumberPredicate.Ints ints = NumberPredicate.Ints.fromString(stringReader);
                    map.put(string, ints);
                    stringReader.skipWhitespace();
                    if (stringReader.canRead() && stringReader.peek() == ',') {
                        stringReader.skip();
                    }
                }

                stringReader.expect('}');
                if (!map.isEmpty()) {
                    entitySelectorParser.addPredicate(entity -> {
                        Scoreboard scoreboard = entity.getServer().getScoreboard();
                        String stringx = entity.getScoreboardName();

                        for (Entry<String, NumberPredicate.Ints> entry : map.entrySet()) {
                            ScoreboardObjective scoreboardObjective = scoreboard.getObjective(entry.getKey());
                            if (scoreboardObjective == null) {
                                return false;
                            }

                            if (!scoreboard.hasScore(stringx, scoreboardObjective)) {
                                return false;
                            }

                            ScoreboardScore scoreboardScore = scoreboard.getScore(stringx, scoreboardObjective);
                            int i = scoreboardScore.get();
                            if (!entry.getValue().test(i)) {
                                return false;
                            }
                        }

                        return true;
                    });
                }

                entitySelectorParser.setHasScores(true);
            }, entitySelectorParser -> !entitySelectorParser.hasScores(), new TranslatableText("argument.entity.options.scores.description"));
            register("advancements", entitySelectorParser -> {
                StringReader stringReader = entitySelectorParser.getReader();
                Map<Identifier, Predicate<AdvancementProgress>> map = Maps.newHashMap();
                stringReader.expect('{');
                stringReader.skipWhitespace();

                while (stringReader.canRead() && stringReader.peek() != '}') {
                    stringReader.skipWhitespace();
                    Identifier identifier = Identifier.parse(stringReader);
                    stringReader.skipWhitespace();
                    stringReader.expect('=');
                    stringReader.skipWhitespace();
                    if (stringReader.canRead() && stringReader.peek() == '{') {
                        Map<String, Predicate<CriterionProgress>> map2 = Maps.newHashMap();
                        stringReader.skipWhitespace();
                        stringReader.expect('{');
                        stringReader.skipWhitespace();

                        while (stringReader.canRead() && stringReader.peek() != '}') {
                            stringReader.skipWhitespace();
                            String string = stringReader.readUnquotedString();
                            stringReader.skipWhitespace();
                            stringReader.expect('=');
                            stringReader.skipWhitespace();
                            boolean bl = stringReader.readBoolean();
                            map2.put(string, criterionProgress -> criterionProgress.isComplete() == bl);
                            stringReader.skipWhitespace();
                            if (stringReader.canRead() && stringReader.peek() == ',') {
                                stringReader.skip();
                            }
                        }

                        stringReader.skipWhitespace();
                        stringReader.expect('}');
                        stringReader.skipWhitespace();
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

                    stringReader.skipWhitespace();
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

                entitySelectorParser.setHasAdvancements(true);
            }, entitySelectorParser -> !entitySelectorParser.hasAdvancements(), new TranslatableText("argument.entity.options.advancements.description"));
        }
    }

    public static EntitySelectorOptions.Modifier get(EntitySelectorParser entitySelectorParser, String string, int i) throws CommandSyntaxException {
        EntitySelectorOptions.Option option = OPTIONS.get(string);
        if (option != null) {
            if (option.predicate.test(entitySelectorParser)) {
                return option.modifier;
            } else {
                throw NOT_APPLICABLE_EXCEPTION.createWithContext(entitySelectorParser.getReader(), string);
            }
        } else {
            entitySelectorParser.getReader().setCursor(i);
            throw UNKNOWN_EXCEPTION.createWithContext(entitySelectorParser.getReader(), string);
        }
    }

    public static void suggest(EntitySelectorParser entitySelectorParser, SuggestionsBuilder suggestionsBuilder) {
        String string = suggestionsBuilder.getRemaining().toLowerCase(Locale.ROOT);

        for (Entry<String, EntitySelectorOptions.Option> entry : OPTIONS.entrySet()) {
            if (entry.getValue().predicate.test(entitySelectorParser) && entry.getKey().toLowerCase(Locale.ROOT).startsWith(string)) {
                suggestionsBuilder.suggest(entry.getKey() + '=', entry.getValue().description);
            }
        }
    }

    public interface Modifier {
        void apply(EntitySelectorParser entitySelectorParser) throws CommandSyntaxException;
    }

    static class Option {
        public final EntitySelectorOptions.Modifier modifier;
        public final Predicate<EntitySelectorParser> predicate;
        public final Text description;

        private Option(EntitySelectorOptions.Modifier modifier, Predicate<EntitySelectorParser> predicate, Text text) {
            this.modifier = modifier;
            this.predicate = predicate;
            this.description = text;
        }
    }
}

