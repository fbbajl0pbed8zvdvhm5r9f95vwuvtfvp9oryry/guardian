package net.minecraft.command.argument;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.serialization.JavaOps;
import java.util.Collection;
import java.util.List;
import net.minecraft.class_10846;
import net.minecraft.class_10850;
import net.minecraft.class_10900;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Style;
import net.minecraft.text.Text;

public class StyleArgumentType extends class_10850<Style> {
    private static final Collection<String> EXAMPLES = List.of("{bold: true}", "{color: 'red'}", "{}");
    public static final DynamicCommandExceptionType INVALID_STYLE_EXCEPTION = new DynamicCommandExceptionType(
        style -> Text.stringifiedTranslatable("argument.style.invalid", style)
    );
    private static final class_10846<Object> field_57922 = class_10900.method_68618(JavaOps.INSTANCE);

    private StyleArgumentType(RegistryWrapper.WrapperLookup registries) {
        super(field_57922.method_68239(registries.getOps(JavaOps.INSTANCE), field_57922, Style.Codecs.CODEC, INVALID_STYLE_EXCEPTION));
    }

    public static Style getStyle(CommandContext<ServerCommandSource> context, String style) {
        return context.getArgument(style, Style.class);
    }

    public static StyleArgumentType style(CommandRegistryAccess registryAccess) {
        return new StyleArgumentType(registryAccess);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}

