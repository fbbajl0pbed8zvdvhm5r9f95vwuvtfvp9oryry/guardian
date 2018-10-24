package net.minecraft.command.argument;

import com.google.common.primitives.Doubles;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import javax.annotation.Nullable;
import net.minecraft.advancement.criterion.NumberPredicate;
import net.minecraft.advancement.criterion.WrappedNumberPredicate;
import net.minecraft.entity.Entity;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class EntitySelectorParser {
    public static final SimpleCommandExceptionType INVALID_EXCEPTION = new SimpleCommandExceptionType(new TranslatableText("argument.entity.invalid"));
    public static final DynamicCommandExceptionType UNKNOWN_SELECTOR_EXCEPTION = new DynamicCommandExceptionType(
        object -> new TranslatableText("argument.entity.selector.unknown", object)
    );
    public static final SimpleCommandExceptionType SELECTOR_NOT_ALLOWED_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("argument.entity.selector.not_allowed")
    );
    public static final SimpleCommandExceptionType SELECTOR_MISSING_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("argument.entity.selector.missing")
    );
    public static final SimpleCommandExceptionType UNTERMINATED_OPTIONS_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("argument.entity.options.unterminated")
    );
    public static final DynamicCommandExceptionType OPTION_WITHOUT_VALUE_EXCEPTION = new DynamicCommandExceptionType(
        object -> new TranslatableText("argument.entity.options.valueless", object)
    );
    public static final BiConsumer<Vec3d, List<? extends Entity>> ORDER_ARBITRARY = (vec3d, list) -> {};
    public static final BiConsumer<Vec3d, List<? extends Entity>> ORDER_NEAREST = (vec3d, list) -> list.sort(
        (entity, entity2) -> Doubles.compare(entity.squaredDistanceTo(vec3d), entity2.squaredDistanceTo(vec3d))
    );
    public static final BiConsumer<Vec3d, List<? extends Entity>> ORDER_FURTHEST = (vec3d, list) -> list.sort(
        (entity, entity2) -> Doubles.compare(entity2.squaredDistanceTo(vec3d), entity.squaredDistanceTo(vec3d))
    );
    public static final BiConsumer<Vec3d, List<? extends Entity>> ORDER_RANDOM = (vec3d, list) -> Collections.shuffle(list);
    public static final BiFunction<SuggestionsBuilder, Consumer<SuggestionsBuilder>, CompletableFuture<Suggestions>> NO_SUGGESTIONS = (suggestionsBuilder, consumer) -> suggestionsBuilder.buildFuture();
    private final StringReader reader;
    private final boolean allowSelectors;
    private int max;
    private boolean allowNonPlayers;
    private boolean restrictOtherWorlds;
    private NumberPredicate.Floats distance = NumberPredicate.Floats.ANY;
    private NumberPredicate.Ints xp = NumberPredicate.Ints.ANY;
    @Nullable
    private Double x;
    @Nullable
    private Double y;
    @Nullable
    private Double z;
    @Nullable
    private Double dx;
    @Nullable
    private Double dy;
    @Nullable
    private Double dz;
    private WrappedNumberPredicate pitch = WrappedNumberPredicate.ANY;
    private WrappedNumberPredicate yaw = WrappedNumberPredicate.ANY;
    private Predicate<Entity> predicate = entity -> true;
    private BiConsumer<Vec3d, List<? extends Entity>> order = ORDER_ARBITRARY;
    private boolean allowSelf;
    @Nullable
    private String name;
    private int cursorStart;
    @Nullable
    private UUID uuid;
    private BiFunction<SuggestionsBuilder, Consumer<SuggestionsBuilder>, CompletableFuture<Suggestions>> suggestions = NO_SUGGESTIONS;
    private boolean hasName;
    private boolean hasNotName;
    private boolean hasLimit;
    private boolean hasOrder;
    private boolean hasGameMode;
    private boolean hasNotGameMode;
    private boolean hasTeam;
    private boolean hasNotTeam;
    private Class<? extends Entity> type;
    private boolean hasNotType;
    private boolean hasScores;
    private boolean hasAdvancements;
    private boolean selector;

    public EntitySelectorParser(StringReader stringReader) {
        this(stringReader, true);
    }

    public EntitySelectorParser(StringReader stringReader, boolean bl) {
        this.reader = stringReader;
        this.allowSelectors = bl;
    }

    public EntitySelector getSelector() {
        Box box2;
        if (this.dx == null && this.dy == null && this.dz == null) {
            if (this.distance.getMax() != null) {
                float f = (Float)this.distance.getMax();
                box2 = new Box(-f, -f, -f, f + 1.0F, f + 1.0F, f + 1.0F);
            } else {
                box2 = null;
            }
        } else {
            box2 = this.getBounds(this.dx == null ? 0.0 : this.dx, this.dy == null ? 0.0 : this.dy, this.dz == null ? 0.0 : this.dz);
        }

        Function<Vec3d, Vec3d> function;
        if (this.x == null && this.y == null && this.z == null) {
            function = vec3d -> vec3d;
        } else {
            function = vec3d -> new Vec3d(this.x == null ? vec3d.x : this.x, this.y == null ? vec3d.y : this.y, this.z == null ? vec3d.z : this.z);
        }

        return new EntitySelector(
            this.max,
            this.allowNonPlayers,
            this.restrictOtherWorlds,
            this.predicate,
            this.distance,
            function,
            box2,
            this.order,
            this.allowSelf,
            this.name,
            this.uuid,
            this.type == null ? Entity.class : this.type,
            this.selector
        );
    }

    private Box getBounds(double d, double e, double f) {
        boolean bl = d < 0.0;
        boolean bl2 = e < 0.0;
        boolean bl3 = f < 0.0;
        double g = bl ? d : 0.0;
        double h = bl2 ? e : 0.0;
        double i = bl3 ? f : 0.0;
        double j = (bl ? 0.0 : d) + 1.0;
        double k = (bl2 ? 0.0 : e) + 1.0;
        double l = (bl3 ? 0.0 : f) + 1.0;
        return new Box(g, h, i, j, k, l);
    }

    private void buildPredicate() {
        if (this.pitch != WrappedNumberPredicate.ANY) {
            this.predicate = this.predicate.and(this.buildRotationPredicate(this.pitch, entity -> entity.pitch));
        }

        if (this.yaw != WrappedNumberPredicate.ANY) {
            this.predicate = this.predicate.and(this.buildRotationPredicate(this.yaw, entity -> entity.yaw));
        }

        if (!this.xp.isAny()) {
            this.predicate = this.predicate.and(entity -> !(entity instanceof ServerPlayerEntity) ? false : this.xp.test(((ServerPlayerEntity)entity).xpLevel));
        }
    }

    private Predicate<Entity> buildRotationPredicate(WrappedNumberPredicate wrappedNumberPredicate, ToDoubleFunction<Entity> toDoubleFunction) {
        double d = MathHelper.wrapDegrees(wrappedNumberPredicate.getMin() == null ? 0.0F : wrappedNumberPredicate.getMin());
        double e = MathHelper.wrapDegrees(wrappedNumberPredicate.getMax() == null ? 359.0F : wrappedNumberPredicate.getMax());
        return entity -> {
            double f = MathHelper.wrapDegrees(toDoubleFunction.applyAsDouble(entity));
            return d > e ? f >= d || f <= e : f >= d && f <= e;
        };
    }

    protected void parseSelector() throws CommandSyntaxException {
        this.selector = true;
        this.suggestions = this::suggestSelector;
        if (!this.reader.canRead()) {
            throw SELECTOR_MISSING_EXCEPTION.createWithContext(this.reader);
        }

        int i = this.reader.getCursor();
        char c = this.reader.read();
        if (c == 'p') {
            this.max = 1;
            this.allowNonPlayers = false;
            this.order = ORDER_NEAREST;
            this.setType(ServerPlayerEntity.class);
        } else if (c == 'a') {
            this.max = Integer.MAX_VALUE;
            this.allowNonPlayers = false;
            this.order = ORDER_ARBITRARY;
            this.setType(ServerPlayerEntity.class);
        } else if (c == 'r') {
            this.max = 1;
            this.allowNonPlayers = false;
            this.order = ORDER_RANDOM;
            this.setType(ServerPlayerEntity.class);
        } else if (c == 's') {
            this.max = 1;
            this.allowNonPlayers = true;
            this.allowSelf = true;
        } else {
            if (c != 'e') {
                this.reader.setCursor(i);
                throw UNKNOWN_SELECTOR_EXCEPTION.createWithContext(this.reader, '@' + String.valueOf(c));
            }

            this.max = Integer.MAX_VALUE;
            this.allowNonPlayers = true;
            this.order = ORDER_ARBITRARY;
            this.predicate = Entity::isAlive;
        }

        this.suggestions = this::suggestOptionsStart;
        if (this.reader.canRead() && this.reader.peek() == '[') {
            this.reader.skip();
            this.suggestions = this::suggestOptionsOrEnd;
            this.parseOptions();
        }
    }

    protected void parseNameOrUuid() throws CommandSyntaxException {
        if (this.reader.canRead()) {
            this.suggestions = this::suggestName;
        }

        int i = this.reader.getCursor();
        String string = this.reader.readString();

        try {
            this.uuid = UUID.fromString(string);
            this.allowNonPlayers = true;
        } catch (IllegalArgumentException illegalArgumentException) {
            if (string.isEmpty() || string.length() > 16) {
                this.reader.setCursor(i);
                throw INVALID_EXCEPTION.createWithContext(this.reader);
            }

            this.allowNonPlayers = false;
            this.name = string;
        }

        this.max = 1;
    }

    protected void parseOptions() throws CommandSyntaxException {
        this.suggestions = this::suggestOptions;
        this.reader.skipWhitespace();

        while (this.reader.canRead() && this.reader.peek() != ']') {
            this.reader.skipWhitespace();
            int i = this.reader.getCursor();
            String string = this.reader.readString();
            EntitySelectorOptions.Modifier modifier = EntitySelectorOptions.get(this, string, i);
            this.reader.skipWhitespace();
            if (!this.reader.canRead() || this.reader.peek() != '=') {
                this.reader.setCursor(i);
                throw OPTION_WITHOUT_VALUE_EXCEPTION.createWithContext(this.reader, string);
            }

            this.reader.skip();
            this.reader.skipWhitespace();
            this.suggestions = NO_SUGGESTIONS;
            modifier.handle(this);
            this.reader.skipWhitespace();
            this.suggestions = this::suggestNextOptionOrEnd;
            if (this.reader.canRead()) {
                if (this.reader.peek() != ',') {
                    if (this.reader.peek() != ']') {
                        throw UNTERMINATED_OPTIONS_EXCEPTION.createWithContext(this.reader);
                    }
                    break;
                }

                this.reader.skip();
                this.suggestions = this::suggestOptions;
            }
        }

        if (this.reader.canRead()) {
            this.reader.skip();
            this.suggestions = NO_SUGGESTIONS;
        } else {
            throw UNTERMINATED_OPTIONS_EXCEPTION.createWithContext(this.reader);
        }
    }

    public boolean shouldInvertValue() {
        this.reader.skipWhitespace();
        if (this.reader.canRead() && this.reader.peek() == '!') {
            this.reader.skip();
            this.reader.skipWhitespace();
            return true;
        } else {
            return false;
        }
    }

    public boolean m_7873134() {
        this.reader.skipWhitespace();
        if (this.reader.canRead() && this.reader.peek() == '#') {
            this.reader.skip();
            this.reader.skipWhitespace();
            return true;
        } else {
            return false;
        }
    }

    public StringReader getReader() {
        return this.reader;
    }

    public void addPredicate(Predicate<Entity> predicate) {
        this.predicate = this.predicate.and(predicate);
    }

    public void setRestrictOtherWorlds() {
        this.restrictOtherWorlds = true;
    }

    public NumberPredicate.Floats getDistance() {
        return this.distance;
    }

    public void setDistance(NumberPredicate.Floats floats) {
        this.distance = floats;
    }

    public NumberPredicate.Ints getXp() {
        return this.xp;
    }

    public void setXp(NumberPredicate.Ints ints) {
        this.xp = ints;
    }

    public WrappedNumberPredicate getPitch() {
        return this.pitch;
    }

    public void setPitch(WrappedNumberPredicate wrappedNumberPredicate) {
        this.pitch = wrappedNumberPredicate;
    }

    public WrappedNumberPredicate getYaw() {
        return this.yaw;
    }

    public void setYaw(WrappedNumberPredicate wrappedNumberPredicate) {
        this.yaw = wrappedNumberPredicate;
    }

    @Nullable
    public Double getX() {
        return this.x;
    }

    @Nullable
    public Double getY() {
        return this.y;
    }

    @Nullable
    public Double getZ() {
        return this.z;
    }

    public void setX(double d) {
        this.x = d;
    }

    public void setY(double d) {
        this.y = d;
    }

    public void setZ(double d) {
        this.z = d;
    }

    public void setDx(double d) {
        this.dx = d;
    }

    public void setDy(double d) {
        this.dy = d;
    }

    public void setDz(double d) {
        this.dz = d;
    }

    @Nullable
    public Double getDx() {
        return this.dx;
    }

    @Nullable
    public Double getDy() {
        return this.dy;
    }

    @Nullable
    public Double getDz() {
        return this.dz;
    }

    public void setMax(int i) {
        this.max = i;
    }

    public void setAllowNonPlayers(boolean bl) {
        this.allowNonPlayers = bl;
    }

    public void setOrder(BiConsumer<Vec3d, List<? extends Entity>> biConsumer) {
        this.order = biConsumer;
    }

    public EntitySelector parse() throws CommandSyntaxException {
        this.cursorStart = this.reader.getCursor();
        this.suggestions = this::suggestSelectorOrName;
        if (this.reader.canRead() && this.reader.peek() == '@') {
            if (!this.allowSelectors) {
                throw SELECTOR_NOT_ALLOWED_EXCEPTION.createWithContext(this.reader);
            }

            this.reader.skip();
            this.parseSelector();
        } else {
            this.parseNameOrUuid();
        }

        this.buildPredicate();
        return this.getSelector();
    }

    private static void suggestSelectors(SuggestionsBuilder suggestionsBuilder) {
        suggestionsBuilder.suggest("@p", new TranslatableText("argument.entity.selector.nearestPlayer"));
        suggestionsBuilder.suggest("@a", new TranslatableText("argument.entity.selector.allPlayers"));
        suggestionsBuilder.suggest("@r", new TranslatableText("argument.entity.selector.randomPlayer"));
        suggestionsBuilder.suggest("@s", new TranslatableText("argument.entity.selector.self"));
        suggestionsBuilder.suggest("@e", new TranslatableText("argument.entity.selector.allEntities"));
    }

    private CompletableFuture<Suggestions> suggestSelectorOrName(SuggestionsBuilder suggestionsBuilder, Consumer<SuggestionsBuilder> consumer) {
        consumer.accept(suggestionsBuilder);
        if (this.allowSelectors) {
            suggestSelectors(suggestionsBuilder);
        }

        return suggestionsBuilder.buildFuture();
    }

    private CompletableFuture<Suggestions> suggestName(SuggestionsBuilder suggestionsBuilder, Consumer<SuggestionsBuilder> consumer) {
        SuggestionsBuilder suggestionsBuilder2 = suggestionsBuilder.createOffset(this.cursorStart);
        consumer.accept(suggestionsBuilder2);
        return suggestionsBuilder.add(suggestionsBuilder2).buildFuture();
    }

    private CompletableFuture<Suggestions> suggestSelector(SuggestionsBuilder suggestionsBuilder, Consumer<SuggestionsBuilder> consumer) {
        SuggestionsBuilder suggestionsBuilder2 = suggestionsBuilder.createOffset(suggestionsBuilder.getStart() - 1);
        suggestSelectors(suggestionsBuilder2);
        suggestionsBuilder.add(suggestionsBuilder2);
        return suggestionsBuilder.buildFuture();
    }

    private CompletableFuture<Suggestions> suggestOptionsStart(SuggestionsBuilder suggestionsBuilder, Consumer<SuggestionsBuilder> consumer) {
        suggestionsBuilder.suggest(String.valueOf('['));
        return suggestionsBuilder.buildFuture();
    }

    private CompletableFuture<Suggestions> suggestOptionsOrEnd(SuggestionsBuilder suggestionsBuilder, Consumer<SuggestionsBuilder> consumer) {
        suggestionsBuilder.suggest(String.valueOf(']'));
        EntitySelectorOptions.suggest(this, suggestionsBuilder);
        return suggestionsBuilder.buildFuture();
    }

    private CompletableFuture<Suggestions> suggestOptions(SuggestionsBuilder suggestionsBuilder, Consumer<SuggestionsBuilder> consumer) {
        EntitySelectorOptions.suggest(this, suggestionsBuilder);
        return suggestionsBuilder.buildFuture();
    }

    private CompletableFuture<Suggestions> suggestNextOptionOrEnd(SuggestionsBuilder suggestionsBuilder, Consumer<SuggestionsBuilder> consumer) {
        suggestionsBuilder.suggest(String.valueOf(','));
        suggestionsBuilder.suggest(String.valueOf(']'));
        return suggestionsBuilder.buildFuture();
    }

    public boolean hasSelf() {
        return this.allowSelf;
    }

    public void setSuggestions(BiFunction<SuggestionsBuilder, Consumer<SuggestionsBuilder>, CompletableFuture<Suggestions>> biFunction) {
        this.suggestions = biFunction;
    }

    public CompletableFuture<Suggestions> addSuggestions(SuggestionsBuilder suggestionsBuilder, Consumer<SuggestionsBuilder> consumer) {
        return this.suggestions.apply(suggestionsBuilder.createOffset(this.reader.getCursor()), consumer);
    }

    public boolean hasName() {
        return this.hasName;
    }

    public void setHasName(boolean bl) {
        this.hasName = bl;
    }

    public boolean hasNotName() {
        return this.hasNotName;
    }

    public void setHasNotName(boolean bl) {
        this.hasNotName = bl;
    }

    public boolean hasLimit() {
        return this.hasLimit;
    }

    public void setHasLimit(boolean bl) {
        this.hasLimit = bl;
    }

    public boolean hasOrder() {
        return this.hasOrder;
    }

    public void setHasOrder(boolean bl) {
        this.hasOrder = bl;
    }

    public boolean hasGameMode() {
        return this.hasGameMode;
    }

    public void setHasGameMode(boolean bl) {
        this.hasGameMode = bl;
    }

    public boolean hasNotGameMode() {
        return this.hasNotGameMode;
    }

    public void setHasNotGameMode(boolean bl) {
        this.hasNotGameMode = bl;
    }

    public boolean hasTeam() {
        return this.hasTeam;
    }

    public void setHasTeam(boolean bl) {
        this.hasTeam = bl;
    }

    public void setHasNotTeam(boolean bl) {
        this.hasNotTeam = bl;
    }

    public void setType(Class<? extends Entity> class_) {
        this.type = class_;
    }

    public void setHasNotType() {
        this.hasNotType = true;
    }

    public boolean hasType() {
        return this.type != null;
    }

    public boolean hasNotType() {
        return this.hasNotType;
    }

    public boolean hasScores() {
        return this.hasScores;
    }

    public void setHasScores(boolean bl) {
        this.hasScores = bl;
    }

    public boolean hasAdvancements() {
        return this.hasAdvancements;
    }

    public void setHasAdvancements(boolean bl) {
        this.hasAdvancements = bl;
    }
}

