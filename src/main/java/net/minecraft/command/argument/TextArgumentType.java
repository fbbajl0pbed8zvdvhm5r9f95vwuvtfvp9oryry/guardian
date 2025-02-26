package net.minecraft.command.argument;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.serialization.JavaOps;
import java.util.Arrays;
import java.util.Collection;
import javax.annotation.Nullable;
import net.minecraft.class_10846;
import net.minecraft.class_10850;
import net.minecraft.class_10900;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.entity.Entity;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.text.TextCodecs;
import net.minecraft.text.Texts;

public class TextArgumentType extends class_10850<Text> {
    private static final Collection<String> EXAMPLES = Arrays.asList("\"hello world\"", "'hello world'", "\"\"", "{text:\"hello world\"}", "[\"\"]");
    public static final DynamicCommandExceptionType INVALID_COMPONENT_EXCEPTION = new DynamicCommandExceptionType(
        text -> Text.stringifiedTranslatable("argument.component.invalid", text)
    );
    private static final class_10846<Object> field_57829 = class_10900.method_68618(JavaOps.INSTANCE);

    private TextArgumentType(RegistryWrapper.WrapperLookup registries) {
        super(field_57829.method_68239(registries.getOps(JavaOps.INSTANCE), field_57829, TextCodecs.CODEC, INVALID_COMPONENT_EXCEPTION));
    }

    public static Text getTextArgument(CommandContext<ServerCommandSource> context, String name) {
        return context.getArgument(name, Text.class);
    }

    public static Text parseTextArgument(CommandContext<ServerCommandSource> context, String name, @Nullable Entity sender) throws CommandSyntaxException {
        return Texts.parse(context.getSource(), getTextArgument(context, name), sender, 0);
    }

    public static Text parseTextArgument(CommandContext<ServerCommandSource> context, String name) throws CommandSyntaxException {
        return parseTextArgument(context, name, context.getSource().getEntity());
    }

    public static TextArgumentType text(CommandRegistryAccess registryAccess) {
        return new TextArgumentType(registryAccess);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}

