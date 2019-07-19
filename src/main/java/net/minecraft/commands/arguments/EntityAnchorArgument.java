package net.minecraft.commands.arguments;

import com.google.common.collect.Maps;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiFunction;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class EntityAnchorArgument implements ArgumentType<Anchor> {
    private static final Collection<String> EXAMPLES = Arrays.asList("eyes", "feet");
    private static final DynamicCommandExceptionType ERROR_INVALID = new DynamicCommandExceptionType((object) -> {
        return new TranslatableComponent("argument.anchor.invalid", new Object[]{object});
    });

    public static Anchor getAnchor(CommandContext<CommandSourceStack> commandContext, String string) {
        return (Anchor)commandContext.getArgument(string, Anchor.class);
    }

    public static EntityAnchorArgument anchor() {
        return new EntityAnchorArgument();
    }

    public Anchor parse(StringReader stringReader) throws CommandSyntaxException {
        int i = stringReader.getCursor();
        String string = stringReader.readUnquotedString();
        Anchor anchor = EntityAnchorArgument.Anchor.getByName(string);
        if (anchor == null) {
            stringReader.setCursor(i);
            throw ERROR_INVALID.createWithContext(stringReader, string);
        } else {
            return anchor;
        }
    }

    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
        return SharedSuggestionProvider.suggest((Iterable)EntityAnchorArgument.Anchor.BY_NAME.keySet(), suggestionsBuilder);
    }

    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    public static enum Anchor {
        FEET("feet", (vec3, entity) -> {
            return vec3;
        }),
        EYES("eyes", (vec3, entity) -> {
            return new Vec3(vec3.x, vec3.y + (double)entity.getEyeHeight(), vec3.z);
        });

        private static final Map<String, Anchor> BY_NAME = (Map)Util.make(Maps.newHashMap(), (hashMap) -> {
            Anchor[] var1 = values();
            int var2 = var1.length;

            for(int var3 = 0; var3 < var2; ++var3) {
                Anchor anchor = var1[var3];
                hashMap.put(anchor.name, anchor);
            }

        });
        private final String name;
        private final BiFunction<Vec3, Entity, Vec3> transform;

        private Anchor(String string, BiFunction biFunction) {
            this.name = string;
            this.transform = biFunction;
        }

        @Nullable
        public static Anchor getByName(String string) {
            return (Anchor)BY_NAME.get(string);
        }

        public Vec3 apply(Entity entity) {
            return (Vec3)this.transform.apply(new Vec3(entity.x, entity.y, entity.z), entity);
        }

        public Vec3 apply(CommandSourceStack commandSourceStack) {
            Entity entity = commandSourceStack.getEntity();
            return entity == null ? commandSourceStack.getPosition() : (Vec3)this.transform.apply(commandSourceStack.getPosition(), entity);
        }
    }
}

