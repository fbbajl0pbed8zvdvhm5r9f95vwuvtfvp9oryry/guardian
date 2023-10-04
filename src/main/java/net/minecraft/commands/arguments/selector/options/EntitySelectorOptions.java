package net.minecraft.commands.arguments.selector.options;

import com.google.common.collect.Maps;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.CriterionProgress;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.advancements.critereon.WrappedMinMaxBounds;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.commands.arguments.selector.EntitySelectorParser;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootDataType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Score;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.Team;

public class EntitySelectorOptions {
    private static final Map<String, Option> OPTIONS = Maps.newHashMap();
    public static final DynamicCommandExceptionType ERROR_UNKNOWN_OPTION = new DynamicCommandExceptionType((object) -> {
        return Component.translatableEscape("argument.entity.options.unknown", object);
    });
    public static final DynamicCommandExceptionType ERROR_INAPPLICABLE_OPTION = new DynamicCommandExceptionType((object) -> {
        return Component.translatableEscape("argument.entity.options.inapplicable", object);
    });
    public static final SimpleCommandExceptionType ERROR_RANGE_NEGATIVE = new SimpleCommandExceptionType(Component.translatable("argument.entity.options.distance.negative"));
    public static final SimpleCommandExceptionType ERROR_LEVEL_NEGATIVE = new SimpleCommandExceptionType(Component.translatable("argument.entity.options.level.negative"));
    public static final SimpleCommandExceptionType ERROR_LIMIT_TOO_SMALL = new SimpleCommandExceptionType(Component.translatable("argument.entity.options.limit.toosmall"));
    public static final DynamicCommandExceptionType ERROR_SORT_UNKNOWN = new DynamicCommandExceptionType((object) -> {
        return Component.translatableEscape("argument.entity.options.sort.irreversible", object);
    });
    public static final DynamicCommandExceptionType ERROR_GAME_MODE_INVALID = new DynamicCommandExceptionType((object) -> {
        return Component.translatableEscape("argument.entity.options.mode.invalid", object);
    });
    public static final DynamicCommandExceptionType ERROR_ENTITY_TYPE_INVALID = new DynamicCommandExceptionType((object) -> {
        return Component.translatableEscape("argument.entity.options.type.invalid", object);
    });

    private static void register(String string, Modifier modifier, Predicate<EntitySelectorParser> predicate, Component component) {
        OPTIONS.put(string, new Option(modifier, predicate, component));
    }

    public static void bootStrap() {
        if (OPTIONS.isEmpty()) {
            register("name", (entitySelectorParser) -> {
                int i = entitySelectorParser.getReader().getCursor();
                boolean bl = entitySelectorParser.shouldInvertValue();
                String string = entitySelectorParser.getReader().readString();
                if (entitySelectorParser.hasNameNotEquals() && !bl) {
                    entitySelectorParser.getReader().setCursor(i);
                    throw ERROR_INAPPLICABLE_OPTION.createWithContext(entitySelectorParser.getReader(), "name");
                } else {
                    if (bl) {
                        entitySelectorParser.setHasNameNotEquals(true);
                    } else {
                        entitySelectorParser.setHasNameEquals(true);
                    }

                    entitySelectorParser.addPredicate((entity) -> {
                        return entity.getName().getString().equals(string) != bl;
                    });
                }
            }, (entitySelectorParser) -> {
                return !entitySelectorParser.hasNameEquals();
            }, Component.translatable("argument.entity.options.name.description"));
            register("distance", (entitySelectorParser) -> {
                int i = entitySelectorParser.getReader().getCursor();
                MinMaxBounds.Doubles doubles = MinMaxBounds.Doubles.fromReader(entitySelectorParser.getReader());
                if ((!doubles.min().isPresent() || !((Double)doubles.min().get() < 0.0)) && (!doubles.max().isPresent() || !((Double)doubles.max().get() < 0.0))) {
                    entitySelectorParser.setDistance(doubles);
                    entitySelectorParser.setWorldLimited();
                } else {
                    entitySelectorParser.getReader().setCursor(i);
                    throw ERROR_RANGE_NEGATIVE.createWithContext(entitySelectorParser.getReader());
                }
            }, (entitySelectorParser) -> {
                return entitySelectorParser.getDistance().isAny();
            }, Component.translatable("argument.entity.options.distance.description"));
            register("level", (entitySelectorParser) -> {
                int i = entitySelectorParser.getReader().getCursor();
                MinMaxBounds.Ints ints = MinMaxBounds.Ints.fromReader(entitySelectorParser.getReader());
                if ((!ints.min().isPresent() || (Integer)ints.min().get() >= 0) && (!ints.max().isPresent() || (Integer)ints.max().get() >= 0)) {
                    entitySelectorParser.setLevel(ints);
                    entitySelectorParser.setIncludesEntities(false);
                } else {
                    entitySelectorParser.getReader().setCursor(i);
                    throw ERROR_LEVEL_NEGATIVE.createWithContext(entitySelectorParser.getReader());
                }
            }, (entitySelectorParser) -> {
                return entitySelectorParser.getLevel().isAny();
            }, Component.translatable("argument.entity.options.level.description"));
            register("x", (entitySelectorParser) -> {
                entitySelectorParser.setWorldLimited();
                entitySelectorParser.setX(entitySelectorParser.getReader().readDouble());
            }, (entitySelectorParser) -> {
                return entitySelectorParser.getX() == null;
            }, Component.translatable("argument.entity.options.x.description"));
            register("y", (entitySelectorParser) -> {
                entitySelectorParser.setWorldLimited();
                entitySelectorParser.setY(entitySelectorParser.getReader().readDouble());
            }, (entitySelectorParser) -> {
                return entitySelectorParser.getY() == null;
            }, Component.translatable("argument.entity.options.y.description"));
            register("z", (entitySelectorParser) -> {
                entitySelectorParser.setWorldLimited();
                entitySelectorParser.setZ(entitySelectorParser.getReader().readDouble());
            }, (entitySelectorParser) -> {
                return entitySelectorParser.getZ() == null;
            }, Component.translatable("argument.entity.options.z.description"));
            register("dx", (entitySelectorParser) -> {
                entitySelectorParser.setWorldLimited();
                entitySelectorParser.setDeltaX(entitySelectorParser.getReader().readDouble());
            }, (entitySelectorParser) -> {
                return entitySelectorParser.getDeltaX() == null;
            }, Component.translatable("argument.entity.options.dx.description"));
            register("dy", (entitySelectorParser) -> {
                entitySelectorParser.setWorldLimited();
                entitySelectorParser.setDeltaY(entitySelectorParser.getReader().readDouble());
            }, (entitySelectorParser) -> {
                return entitySelectorParser.getDeltaY() == null;
            }, Component.translatable("argument.entity.options.dy.description"));
            register("dz", (entitySelectorParser) -> {
                entitySelectorParser.setWorldLimited();
                entitySelectorParser.setDeltaZ(entitySelectorParser.getReader().readDouble());
            }, (entitySelectorParser) -> {
                return entitySelectorParser.getDeltaZ() == null;
            }, Component.translatable("argument.entity.options.dz.description"));
            register("x_rotation", (entitySelectorParser) -> {
                entitySelectorParser.setRotX(WrappedMinMaxBounds.fromReader(entitySelectorParser.getReader(), true, Mth::wrapDegrees));
            }, (entitySelectorParser) -> {
                return entitySelectorParser.getRotX() == WrappedMinMaxBounds.ANY;
            }, Component.translatable("argument.entity.options.x_rotation.description"));
            register("y_rotation", (entitySelectorParser) -> {
                entitySelectorParser.setRotY(WrappedMinMaxBounds.fromReader(entitySelectorParser.getReader(), true, Mth::wrapDegrees));
            }, (entitySelectorParser) -> {
                return entitySelectorParser.getRotY() == WrappedMinMaxBounds.ANY;
            }, Component.translatable("argument.entity.options.y_rotation.description"));
            register("limit", (entitySelectorParser) -> {
                int i = entitySelectorParser.getReader().getCursor();
                int j = entitySelectorParser.getReader().readInt();
                if (j < 1) {
                    entitySelectorParser.getReader().setCursor(i);
                    throw ERROR_LIMIT_TOO_SMALL.createWithContext(entitySelectorParser.getReader());
                } else {
                    entitySelectorParser.setMaxResults(j);
                    entitySelectorParser.setLimited(true);
                }
            }, (entitySelectorParser) -> {
                return !entitySelectorParser.isCurrentEntity() && !entitySelectorParser.isLimited();
            }, Component.translatable("argument.entity.options.limit.description"));
            register("sort", (entitySelectorParser) -> {
                int i = entitySelectorParser.getReader().getCursor();
                String string = entitySelectorParser.getReader().readUnquotedString();
                entitySelectorParser.setSuggestions((suggestionsBuilder, consumer) -> {
                    return SharedSuggestionProvider.suggest((Iterable)Arrays.asList("nearest", "furthest", "random", "arbitrary"), suggestionsBuilder);
                });
                BiConsumer var10001;
                switch (string) {
                    case "nearest":
                        var10001 = EntitySelectorParser.ORDER_NEAREST;
                        break;
                    case "furthest":
                        var10001 = EntitySelectorParser.ORDER_FURTHEST;
                        break;
                    case "random":
                        var10001 = EntitySelectorParser.ORDER_RANDOM;
                        break;
                    case "arbitrary":
                        var10001 = EntitySelector.ORDER_ARBITRARY;
                        break;
                    default:
                        entitySelectorParser.getReader().setCursor(i);
                        throw ERROR_SORT_UNKNOWN.createWithContext(entitySelectorParser.getReader(), string);
                }

                entitySelectorParser.setOrder(var10001);
                entitySelectorParser.setSorted(true);
            }, (entitySelectorParser) -> {
                return !entitySelectorParser.isCurrentEntity() && !entitySelectorParser.isSorted();
            }, Component.translatable("argument.entity.options.sort.description"));
            register("gamemode", (entitySelectorParser) -> {
                entitySelectorParser.setSuggestions((suggestionsBuilder, consumer) -> {
                    String string = suggestionsBuilder.getRemaining().toLowerCase(Locale.ROOT);
                    boolean bl = !entitySelectorParser.hasGamemodeNotEquals();
                    boolean bl2 = true;
                    if (!string.isEmpty()) {
                        if (string.charAt(0) == '!') {
                            bl = false;
                            string = string.substring(1);
                        } else {
                            bl2 = false;
                        }
                    }

                    GameType[] var6 = GameType.values();
                    int var7 = var6.length;

                    for(int var8 = 0; var8 < var7; ++var8) {
                        GameType gameType = var6[var8];
                        if (gameType.getName().toLowerCase(Locale.ROOT).startsWith(string)) {
                            if (bl2) {
                                suggestionsBuilder.suggest("!" + gameType.getName());
                            }

                            if (bl) {
                                suggestionsBuilder.suggest(gameType.getName());
                            }
                        }
                    }

                    return suggestionsBuilder.buildFuture();
                });
                int i = entitySelectorParser.getReader().getCursor();
                boolean bl = entitySelectorParser.shouldInvertValue();
                if (entitySelectorParser.hasGamemodeNotEquals() && !bl) {
                    entitySelectorParser.getReader().setCursor(i);
                    throw ERROR_INAPPLICABLE_OPTION.createWithContext(entitySelectorParser.getReader(), "gamemode");
                } else {
                    String string = entitySelectorParser.getReader().readUnquotedString();
                    GameType gameType = GameType.byName(string, (GameType)null);
                    if (gameType == null) {
                        entitySelectorParser.getReader().setCursor(i);
                        throw ERROR_GAME_MODE_INVALID.createWithContext(entitySelectorParser.getReader(), string);
                    } else {
                        entitySelectorParser.setIncludesEntities(false);
                        entitySelectorParser.addPredicate((entity) -> {
                            if (!(entity instanceof ServerPlayer)) {
                                return false;
                            } else {
                                GameType gameType2 = ((ServerPlayer)entity).gameMode.getGameModeForPlayer();
                                return bl ? gameType2 != gameType : gameType2 == gameType;
                            }
                        });
                        if (bl) {
                            entitySelectorParser.setHasGamemodeNotEquals(true);
                        } else {
                            entitySelectorParser.setHasGamemodeEquals(true);
                        }

                    }
                }
            }, (entitySelectorParser) -> {
                return !entitySelectorParser.hasGamemodeEquals();
            }, Component.translatable("argument.entity.options.gamemode.description"));
            register("team", (entitySelectorParser) -> {
                boolean bl = entitySelectorParser.shouldInvertValue();
                String string = entitySelectorParser.getReader().readUnquotedString();
                entitySelectorParser.addPredicate((entity) -> {
                    if (!(entity instanceof LivingEntity)) {
                        return false;
                    } else {
                        Team team = entity.getTeam();
                        String string2 = team == null ? "" : team.getName();
                        return string2.equals(string) != bl;
                    }
                });
                if (bl) {
                    entitySelectorParser.setHasTeamNotEquals(true);
                } else {
                    entitySelectorParser.setHasTeamEquals(true);
                }

            }, (entitySelectorParser) -> {
                return !entitySelectorParser.hasTeamEquals();
            }, Component.translatable("argument.entity.options.team.description"));
            register("type", (entitySelectorParser) -> {
                entitySelectorParser.setSuggestions((suggestionsBuilder, consumer) -> {
                    SharedSuggestionProvider.suggestResource((Iterable)BuiltInRegistries.ENTITY_TYPE.keySet(), suggestionsBuilder, String.valueOf('!'));
                    SharedSuggestionProvider.suggestResource(BuiltInRegistries.ENTITY_TYPE.getTagNames().map(TagKey::location), suggestionsBuilder, "!#");
                    if (!entitySelectorParser.isTypeLimitedInversely()) {
                        SharedSuggestionProvider.suggestResource((Iterable)BuiltInRegistries.ENTITY_TYPE.keySet(), suggestionsBuilder);
                        SharedSuggestionProvider.suggestResource(BuiltInRegistries.ENTITY_TYPE.getTagNames().map(TagKey::location), suggestionsBuilder, String.valueOf('#'));
                    }

                    return suggestionsBuilder.buildFuture();
                });
                int i = entitySelectorParser.getReader().getCursor();
                boolean bl = entitySelectorParser.shouldInvertValue();
                if (entitySelectorParser.isTypeLimitedInversely() && !bl) {
                    entitySelectorParser.getReader().setCursor(i);
                    throw ERROR_INAPPLICABLE_OPTION.createWithContext(entitySelectorParser.getReader(), "type");
                } else {
                    if (bl) {
                        entitySelectorParser.setTypeLimitedInversely();
                    }

                    if (entitySelectorParser.isTag()) {
                        TagKey<EntityType<?>> tagKey = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.read(entitySelectorParser.getReader()));
                        entitySelectorParser.addPredicate((entity) -> {
                            return entity.getType().is(tagKey) != bl;
                        });
                    } else {
                        ResourceLocation resourceLocation = ResourceLocation.read(entitySelectorParser.getReader());
                        EntityType<?> entityType = (EntityType)BuiltInRegistries.ENTITY_TYPE.getOptional(resourceLocation).orElseThrow(() -> {
                            entitySelectorParser.getReader().setCursor(i);
                            return ERROR_ENTITY_TYPE_INVALID.createWithContext(entitySelectorParser.getReader(), resourceLocation.toString());
                        });
                        if (Objects.equals(EntityType.PLAYER, entityType) && !bl) {
                            entitySelectorParser.setIncludesEntities(false);
                        }

                        entitySelectorParser.addPredicate((entity) -> {
                            return Objects.equals(entityType, entity.getType()) != bl;
                        });
                        if (!bl) {
                            entitySelectorParser.limitToType(entityType);
                        }
                    }

                }
            }, (entitySelectorParser) -> {
                return !entitySelectorParser.isTypeLimited();
            }, Component.translatable("argument.entity.options.type.description"));
            register("tag", (entitySelectorParser) -> {
                boolean bl = entitySelectorParser.shouldInvertValue();
                String string = entitySelectorParser.getReader().readUnquotedString();
                entitySelectorParser.addPredicate((entity) -> {
                    if ("".equals(string)) {
                        return entity.getTags().isEmpty() != bl;
                    } else {
                        return entity.getTags().contains(string) != bl;
                    }
                });
            }, (entitySelectorParser) -> {
                return true;
            }, Component.translatable("argument.entity.options.tag.description"));
            register("nbt", (entitySelectorParser) -> {
                boolean bl = entitySelectorParser.shouldInvertValue();
                CompoundTag compoundTag = (new TagParser(entitySelectorParser.getReader())).readStruct();
                entitySelectorParser.addPredicate((entity) -> {
                    CompoundTag compoundTag2 = entity.saveWithoutId(new CompoundTag());
                    if (entity instanceof ServerPlayer) {
                        ItemStack itemStack = ((ServerPlayer)entity).getInventory().getSelected();
                        if (!itemStack.isEmpty()) {
                            compoundTag2.put("SelectedItem", itemStack.save(new CompoundTag()));
                        }
                    }

                    return NbtUtils.compareNbt(compoundTag, compoundTag2, true) != bl;
                });
            }, (entitySelectorParser) -> {
                return true;
            }, Component.translatable("argument.entity.options.nbt.description"));
            register("scores", (entitySelectorParser) -> {
                StringReader stringReader = entitySelectorParser.getReader();
                Map<String, MinMaxBounds.Ints> map = Maps.newHashMap();
                stringReader.expect('{');
                stringReader.skipWhitespace();

                while(stringReader.canRead() && stringReader.peek() != '}') {
                    stringReader.skipWhitespace();
                    String string = stringReader.readUnquotedString();
                    stringReader.skipWhitespace();
                    stringReader.expect('=');
                    stringReader.skipWhitespace();
                    MinMaxBounds.Ints ints = MinMaxBounds.Ints.fromReader(stringReader);
                    map.put(string, ints);
                    stringReader.skipWhitespace();
                    if (stringReader.canRead() && stringReader.peek() == ',') {
                        stringReader.skip();
                    }
                }

                stringReader.expect('}');
                if (!map.isEmpty()) {
                    entitySelectorParser.addPredicate((entity) -> {
                        Scoreboard scoreboard = entity.getServer().getScoreboard();
                        String string = entity.getScoreboardName();
                        Iterator var4 = map.entrySet().iterator();

                        Map.Entry entry;
                        int i;
                        do {
                            if (!var4.hasNext()) {
                                return true;
                            }

                            entry = (Map.Entry)var4.next();
                            Objective objective = scoreboard.getObjective((String)entry.getKey());
                            if (objective == null) {
                                return false;
                            }

                            if (!scoreboard.hasPlayerScore(string, objective)) {
                                return false;
                            }

                            Score score = scoreboard.getOrCreatePlayerScore(string, objective);
                            i = score.getScore();
                        } while(((MinMaxBounds.Ints)entry.getValue()).matches(i));

                        return false;
                    });
                }

                entitySelectorParser.setHasScores(true);
            }, (entitySelectorParser) -> {
                return !entitySelectorParser.hasScores();
            }, Component.translatable("argument.entity.options.scores.description"));
            register("advancements", (entitySelectorParser) -> {
                StringReader stringReader = entitySelectorParser.getReader();
                Map<ResourceLocation, Predicate<AdvancementProgress>> map = Maps.newHashMap();
                stringReader.expect('{');
                stringReader.skipWhitespace();

                while(stringReader.canRead() && stringReader.peek() != '}') {
                    stringReader.skipWhitespace();
                    ResourceLocation resourceLocation = ResourceLocation.read(stringReader);
                    stringReader.skipWhitespace();
                    stringReader.expect('=');
                    stringReader.skipWhitespace();
                    if (stringReader.canRead() && stringReader.peek() == '{') {
                        Map<String, Predicate<CriterionProgress>> map2 = Maps.newHashMap();
                        stringReader.skipWhitespace();
                        stringReader.expect('{');
                        stringReader.skipWhitespace();

                        while(stringReader.canRead() && stringReader.peek() != '}') {
                            stringReader.skipWhitespace();
                            String string = stringReader.readUnquotedString();
                            stringReader.skipWhitespace();
                            stringReader.expect('=');
                            stringReader.skipWhitespace();
                            boolean bl = stringReader.readBoolean();
                            map2.put(string, (criterionProgress) -> {
                                return criterionProgress.isDone() == bl;
                            });
                            stringReader.skipWhitespace();
                            if (stringReader.canRead() && stringReader.peek() == ',') {
                                stringReader.skip();
                            }
                        }

                        stringReader.skipWhitespace();
                        stringReader.expect('}');
                        stringReader.skipWhitespace();
                        map.put(resourceLocation, (advancementProgress) -> {
                            Iterator var2 = map2.entrySet().iterator();

                            Map.Entry entry;
                            CriterionProgress criterionProgress;
                            do {
                                if (!var2.hasNext()) {
                                    return true;
                                }

                                entry = (Map.Entry)var2.next();
                                criterionProgress = advancementProgress.getCriterion((String)entry.getKey());
                            } while(criterionProgress != null && ((Predicate)entry.getValue()).test(criterionProgress));

                            return false;
                        });
                    } else {
                        boolean bl2 = stringReader.readBoolean();
                        map.put(resourceLocation, (advancementProgress) -> {
                            return advancementProgress.isDone() == bl2;
                        });
                    }

                    stringReader.skipWhitespace();
                    if (stringReader.canRead() && stringReader.peek() == ',') {
                        stringReader.skip();
                    }
                }

                stringReader.expect('}');
                if (!map.isEmpty()) {
                    entitySelectorParser.addPredicate((entity) -> {
                        if (!(entity instanceof ServerPlayer serverPlayer2)) {
                            return false;
                        } else {
                            PlayerAdvancements playerAdvancements = serverPlayer2.getAdvancements();
                            ServerAdvancementManager serverAdvancementManager = serverPlayer2.getServer().getAdvancements();
                            Iterator var5 = map.entrySet().iterator();

                            Map.Entry entry;
                            AdvancementHolder advancementHolder;
                            do {
                                if (!var5.hasNext()) {
                                    return true;
                                }

                                entry = (Map.Entry)var5.next();
                                advancementHolder = serverAdvancementManager.get((ResourceLocation)entry.getKey());
                            } while(advancementHolder != null && ((Predicate)entry.getValue()).test(playerAdvancements.getOrStartProgress(advancementHolder)));

                            return false;
                        }
                    });
                    entitySelectorParser.setIncludesEntities(false);
                }

                entitySelectorParser.setHasAdvancements(true);
            }, (entitySelectorParser) -> {
                return !entitySelectorParser.hasAdvancements();
            }, Component.translatable("argument.entity.options.advancements.description"));
            register("predicate", (entitySelectorParser) -> {
                boolean bl = entitySelectorParser.shouldInvertValue();
                ResourceLocation resourceLocation = ResourceLocation.read(entitySelectorParser.getReader());
                entitySelectorParser.addPredicate((entity) -> {
                    if (!(entity.level() instanceof ServerLevel)) {
                        return false;
                    } else {
                        ServerLevel serverLevel = (ServerLevel)entity.level();
                        LootItemCondition lootItemCondition = (LootItemCondition)serverLevel.getServer().getLootData().getElement(LootDataType.PREDICATE, resourceLocation);
                        if (lootItemCondition == null) {
                            return false;
                        } else {
                            LootParams lootParams = (new LootParams.Builder(serverLevel)).withParameter(LootContextParams.THIS_ENTITY, entity).withParameter(LootContextParams.ORIGIN, entity.position()).create(LootContextParamSets.SELECTOR);
                            LootContext lootContext = (new LootContext.Builder(lootParams)).create(Optional.empty());
                            lootContext.pushVisitedElement(LootContext.createVisitedEntry(lootItemCondition));
                            return bl ^ lootItemCondition.test(lootContext);
                        }
                    }
                });
            }, (entitySelectorParser) -> {
                return true;
            }, Component.translatable("argument.entity.options.predicate.description"));
        }
    }

    public static Modifier get(EntitySelectorParser entitySelectorParser, String string, int i) throws CommandSyntaxException {
        Option option = (Option)OPTIONS.get(string);
        if (option != null) {
            if (option.canUse.test(entitySelectorParser)) {
                return option.modifier;
            } else {
                throw ERROR_INAPPLICABLE_OPTION.createWithContext(entitySelectorParser.getReader(), string);
            }
        } else {
            entitySelectorParser.getReader().setCursor(i);
            throw ERROR_UNKNOWN_OPTION.createWithContext(entitySelectorParser.getReader(), string);
        }
    }

    public static void suggestNames(EntitySelectorParser entitySelectorParser, SuggestionsBuilder suggestionsBuilder) {
        String string = suggestionsBuilder.getRemaining().toLowerCase(Locale.ROOT);
        Iterator var3 = OPTIONS.entrySet().iterator();

        while(var3.hasNext()) {
            Map.Entry<String, Option> entry = (Map.Entry)var3.next();
            if (((Option)entry.getValue()).canUse.test(entitySelectorParser) && ((String)entry.getKey()).toLowerCase(Locale.ROOT).startsWith(string)) {
                suggestionsBuilder.suggest((String)entry.getKey() + "=", ((Option)entry.getValue()).description);
            }
        }

    }

    static record Option(Modifier modifier, Predicate<EntitySelectorParser> canUse, Component description) {
        Option(Modifier modifier, Predicate<EntitySelectorParser> predicate, Component component) {
            this.modifier = modifier;
            this.canUse = predicate;
            this.description = component;
        }

        public Modifier modifier() {
            return this.modifier;
        }

        public Predicate<EntitySelectorParser> canUse() {
            return this.canUse;
        }

        public Component description() {
            return this.description;
        }
    }

    public interface Modifier {
        void handle(EntitySelectorParser var1) throws CommandSyntaxException;
    }
}

