package net.minecraft.command.argument.packrat;

import com.mojang.brigadier.ImmutableStringReader;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import javax.annotation.Nullable;
import net.minecraft.class_10837;
import net.minecraft.class_10842;
import net.minecraft.util.Identifier;

public abstract class IdentifiableParsingRule<C, V> implements ParsingRule<StringReader, V>, IdentifierSuggestable {
    private final class_10842<StringReader, Identifier> symbol;
    protected final C callbacks;
    private final class_10837<CommandSyntaxException> field_57550;

    protected IdentifiableParsingRule(class_10842<StringReader, Identifier> lvt1, C callbacks) {
        this.symbol = lvt1;
        this.callbacks = callbacks;
        this.field_57550 = class_10837.method_68203(Identifier.COMMAND_EXCEPTION);
    }

    @Nullable
    @Override
    public V parse(ParsingState<StringReader> state) {
        state.getReader().skipWhitespace();
        int i = state.getCursor();
        Identifier identifier = state.method_68188(this.symbol);
        if (identifier != null) {
            try {
                return this.parse(state.getReader(), identifier);
            } catch (Exception exception) {
                state.getErrors().add(i, this, exception);
                return null;
            }
        } else {
            state.getErrors().add(i, this, this.field_57550);
            return null;
        }
    }

    protected abstract V parse(ImmutableStringReader reader, Identifier id) throws Exception;
}

