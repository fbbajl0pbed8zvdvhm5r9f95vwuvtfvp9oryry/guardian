package net.minecraft.command.argument;

import com.google.common.primitives.Doubles;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.ParameterizedCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToDoubleFunction;
import javax.annotation.Nullable;
import net.minecraft.advancement.criterion.NumberPredicate;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.entity.Entity;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class EntitySelectorParser {
    public static final SimpleCommandExceptionType INVALID_EXCEPTION = new SimpleCommandExceptionType("argument.entity.invalid", "Invalid name or uuid");
    public static final ParameterizedCommandExceptionType UNKNOWN_SELECTOR_EXCEPTION = new ParameterizedCommandExceptionType(
        "argument.entity.selector.unknown", "Unknown selector type '${type}'", "type"
    );
    public static final SimpleCommandExceptionType SELECTOR_MISSING_EXCEPTION = new SimpleCommandExceptionType(
        "argument.entity.selector.missing", "Missing selector type"
    );
    public static final SimpleCommandExceptionType UNTERMINATED_OPTIONS_EXCEPTION = new SimpleCommandExceptionType(
        "argument.entity.options.unterminated", "Expected end of options"
    );
    public static final ParameterizedCommandExceptionType OPTION_WITHOUT_VALUE_EXCEPTION = new ParameterizedCommandExceptionType(
        "argument.entity.options.valueless", "Expected value for option '${name}'", "name"
    );
    public static final BiConsumer<Vec3d, List<? extends Entity>> ORDER_ARBITRARY = (vec3d, list) -> {};
    public static final BiConsumer<Vec3d, List<? extends Entity>> ORDER_NEAREST = (vec3d, list) -> list.sort(
        (entity, entity2) -> Doubles.compare(entity.squaredDistanceTo(vec3d), entity2.squaredDistanceTo(vec3d))
    );
    public static final BiConsumer<Vec3d, List<? extends Entity>> ORDER_FURTHEST = (vec3d, list) -> list.sort(
        (entity, entity2) -> Doubles.compare(entity2.squaredDistanceTo(vec3d), entity.squaredDistanceTo(vec3d))
    );
    public static final BiConsumer<Vec3d, List<? extends Entity>> ORDER_RANDOM = (vec3d, list) -> Collections.shuffle(list);
    private static final BiFunction<SuggestionsBuilder, Supplier<Collection<String>>, CompletableFuture<Suggestions>> NO_SUGGESTIONS = (suggestionsBuilder, supplier) -> suggestionsBuilder.buildFuture();
    private final StringReader reader;
    private int max;
    private boolean allowNonPlayers;
    private boolean restrictOtherWorlds;
    private NumberPredicate distance = NumberPredicate.ANY;
    private NumberPredicate xp = NumberPredicate.ANY;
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
    private NumberPredicate pitch = NumberPredicate.ANY;
    private NumberPredicate yaw = NumberPredicate.ANY;
    private Predicate<Entity> predicate = entity -> true;
    private BiConsumer<Vec3d, List<? extends Entity>> order = ORDER_ARBITRARY;
    private boolean allowSelf;
    @Nullable
    private String name;
    @Nullable
    private UUID uuid;
    private BiFunction<SuggestionsBuilder, Supplier<Collection<String>>, CompletableFuture<Suggestions>> suggestions = NO_SUGGESTIONS;

    public EntitySelectorParser(StringReader stringReader) {
        this.reader = stringReader;
    }

    public EntitySelector getSelector() {
        Box box2;
        if (this.dx == null && this.dy == null && this.dz == null) {
            if (this.distance.getMax() != null) {
                float f = this.distance.getMax();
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
            this.uuid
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
        if (this.pitch != NumberPredicate.ANY) {
            this.predicate = this.predicate.and(this.buildRotationPredicate(this.pitch, entity -> entity.pitch));
        }

        if (this.yaw != NumberPredicate.ANY) {
            this.predicate = this.predicate.and(this.buildRotationPredicate(this.yaw, entity -> entity.yaw));
        }

        if (this.xp != NumberPredicate.ANY) {
            this.predicate = this.predicate.and(entity -> {
                if (!(entity instanceof ServerPlayerEntity)) {
                    return false;
                }

                int i = ((ServerPlayerEntity)entity).xpLevel;
                return (this.xp.getMin() == null || i >= this.xp.getMin()) && (this.xp.getMax() == null || i <= this.xp.getMax());
            });
        }
    }

    private Predicate<Entity> buildRotationPredicate(NumberPredicate numberPredicate, ToDoubleFunction<Entity> toDoubleFunction) {
        double d = MathHelper.wrapDegrees(numberPredicate.getMin() == null ? 0.0F : numberPredicate.getMin());
        double e = MathHelper.wrapDegrees(numberPredicate.getMax() == null ? 359.0F : numberPredicate.getMax());
        return entity -> {
            double f = MathHelper.wrapDegrees(toDoubleFunction.applyAsDouble(entity));
            return d > e ? f >= d || f <= e : f >= d && f <= e;
        };
    }

    protected void parseSelector() throws CommandSyntaxException {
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
        } else if (c == 'a') {
            this.max = Integer.MAX_VALUE;
            this.allowNonPlayers = false;
            this.order = ORDER_ARBITRARY;
        } else if (c == 'r') {
            this.max = 1;
            this.allowNonPlayers = false;
            this.order = ORDER_RANDOM;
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
        while (this.reader.canRead() && this.reader.peek() != ']') {
            int i = this.reader.getCursor();
            String string = this.reader.readString();
            if (this.reader.canRead() && this.reader.peek() == '=') {
                this.reader.skip();
                EntitySelectorOptions.get(this, string, i);
                if (!this.reader.canRead()) {
                    continue;
                }

                if (this.reader.peek() == ',') {
                    this.reader.skip();
                    continue;
                }

                this.reader.expect(']');
                return;
            }

            throw OPTION_WITHOUT_VALUE_EXCEPTION.createWithContext(this.reader, string);
        }

        throw UNTERMINATED_OPTIONS_EXCEPTION.createWithContext(this.reader);
    }

    public boolean shouldInvertValue() {
        if (this.reader.canRead() && this.reader.peek() == '!') {
            this.reader.skip();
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

    public NumberPredicate getDistance() {
        return this.distance;
    }

    public void setDistance(NumberPredicate numberPredicate) {
        this.distance = numberPredicate;
    }

    public NumberPredicate getXp() {
        return this.xp;
    }

    public void setXp(NumberPredicate numberPredicate) {
        this.xp = numberPredicate;
    }

    public void setPitch(NumberPredicate numberPredicate) {
        this.pitch = numberPredicate;
    }

    public void setYaw(NumberPredicate numberPredicate) {
        this.yaw = numberPredicate;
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
        this.suggestions = this::suggestSelectorOrName;
        if (this.reader.canRead() && this.reader.peek() == '@') {
            this.reader.skip();
            this.parseSelector();
        } else {
            this.parseNameOrUuid();
        }

        this.buildPredicate();
        return this.getSelector();
    }

    private CompletableFuture<Suggestions> suggestSelectorOrName(SuggestionsBuilder suggestionsBuilder, Supplier<Collection<String>> supplier) {
        SuggestionProvider.suggestMatching(supplier.get(), suggestionsBuilder);
        suggestionsBuilder.suggest("@p");
        suggestionsBuilder.suggest("@a");
        suggestionsBuilder.suggest("@r");
        suggestionsBuilder.suggest("@s");
        suggestionsBuilder.suggest("@e");
        return suggestionsBuilder.buildFuture();
    }

    private CompletableFuture<Suggestions> suggestName(SuggestionsBuilder suggestionsBuilder, Supplier<Collection<String>> supplier) {
        String string = this.name == null ? suggestionsBuilder.getRemaining().toLowerCase() : this.name.toLowerCase();

        for (String string2 : supplier.get()) {
            if (string2.toLowerCase().startsWith(string)) {
                suggestionsBuilder.suggest(string2.substring(string.length()));
            }
        }

        suggestionsBuilder.buildFuture();
        return suggestionsBuilder.buildFuture();
    }

    private CompletableFuture<Suggestions> suggestSelector(SuggestionsBuilder suggestionsBuilder, Supplier<Collection<String>> supplier) {
        suggestionsBuilder.suggest("p");
        suggestionsBuilder.suggest("a");
        suggestionsBuilder.suggest("r");
        suggestionsBuilder.suggest("s");
        suggestionsBuilder.suggest("e");
        return suggestionsBuilder.buildFuture();
    }

    private CompletableFuture<Suggestions> suggestOptionsStart(SuggestionsBuilder suggestionsBuilder, Supplier<Collection<String>> supplier) {
        suggestionsBuilder.suggest(String.valueOf('['));
        return suggestionsBuilder.buildFuture();
    }

    private CompletableFuture<Suggestions> suggestOptionsOrEnd(SuggestionsBuilder suggestionsBuilder, Supplier<Collection<String>> supplier) {
        suggestionsBuilder.suggest(String.valueOf(']'));
        return suggestionsBuilder.buildFuture();
    }

    public boolean hasSelf() {
        return this.allowSelf;
    }

    public CompletableFuture<Suggestions> addSuggestions(SuggestionsBuilder suggestionsBuilder, Supplier<Collection<String>> supplier) {
        return this.suggestions.apply(new SuggestionsBuilder(suggestionsBuilder.getInput(), suggestionsBuilder.getStart() + this.reader.getCursor()), supplier);
    }
}

