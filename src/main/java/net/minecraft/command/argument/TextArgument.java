package net.minecraft.command.argument;

import com.google.gson.JsonParseException;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.ParameterizedCommandExceptionType;
import java.util.Arrays;
import java.util.Collection;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.Text;

public class TextArgument implements ArgumentType<Text> {
    private static final Collection<String> EXAMPLES = Arrays.asList("\"hello world\"", "\"\"", "\"{\"text\":\"hello world\"}", "[\"\"]");
    public static final ParameterizedCommandExceptionType INVALID_TEXT_EXCEPTION = new ParameterizedCommandExceptionType(
        "argument.component.invalid", "Invalid chat component: ${message}", "message"
    );

    private TextArgument() {
    }

    public static Text getText(CommandContext<CommandSourceStack> commandContext, String string) {
        return commandContext.getArgument(string, Text.class);
    }

    public static TextArgument text() {
        return new TextArgument();
    }

    public <S> Text parse(StringReader stringReader) throws CommandSyntaxException {
        try {
            Text text = Text.Serializer.fromJson(stringReader);
            if (text == null) {
                throw INVALID_TEXT_EXCEPTION.createWithContext(stringReader, "empty");
            } else {
                return text;
            }
        } catch (JsonParseException jsonParseException) {
            String string = jsonParseException.getCause() != null ? jsonParseException.getCause().getMessage() : jsonParseException.getMessage();
            throw INVALID_TEXT_EXCEPTION.createWithContext(stringReader, string);
        }
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}

