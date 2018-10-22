package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Collection;
import net.minecraft.class_3915;
import net.minecraft.class_3965;
import net.minecraft.class_4308;
import net.minecraft.server.function.Function;
import net.minecraft.server.function.FunctionTickable;
import net.minecraft.text.TranslatableText;

public class FunctionCommand {
    public static final SuggestionProvider<class_3915> field_21758 = (commandContext, suggestionsBuilder) -> {
        FunctionTickable functionTickable = commandContext.getSource().method_17473().method_14911();
        class_3965.method_17560(functionTickable.method_20463().method_21483(), suggestionsBuilder, "#");
        return class_3965.method_17559(functionTickable.getFunctions().keySet(), suggestionsBuilder);
    };

    public static void method_20809(CommandDispatcher<class_3915> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.method_17529("function")
                .requires(lvt0 -> lvt0.method_17575(2))
                .then(
                    CommandManager.method_17530("name", class_4308.method_19691())
                        .suggests(field_21758)
                        .executes(commandContext -> method_20808(commandContext.getSource(), class_4308.method_19693(commandContext, "name")))
                )
        );
    }

    private static int method_20808(class_3915 lvt0, Collection<Function> collection) {
        int i = 0;

        for (Function function : collection) {
            i += lvt0.method_17473().method_14911().method_14944(function, lvt0.method_17448().method_17462(2));
        }

        if (collection.size() == 1) {
            lvt0.method_17459(new TranslatableText("commands.function.success.single", i, collection.iterator().next().method_17355()), true);
        } else {
            lvt0.method_17459(new TranslatableText("commands.function.success.multiple", i, collection.size()), true);
        }

        return i;
    }
}

