package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import java.util.Collection;
import net.minecraft.class_3915;
import net.minecraft.class_4062;
import net.minecraft.entity.Entity;
import net.minecraft.text.TranslatableText;

public class KillCommand {
    public static void method_20838(CommandDispatcher<class_3915> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.method_17529("kill")
                .requires(lvt0 -> lvt0.method_17575(2))
                .then(
                    CommandManager.method_17530("targets", class_4062.method_17899())
                        .executes(commandContext -> method_20837(commandContext.getSource(), class_4062.method_17901(commandContext, "targets")))
                )
        );
    }

    private static int method_20837(class_3915 lvt0, Collection<? extends Entity> collection) {
        for (Entity entity : collection) {
            entity.kill();
        }

        if (collection.size() == 1) {
            lvt0.method_17459(new TranslatableText("commands.kill.success.single", collection.iterator().next().getName()), true);
        } else {
            lvt0.method_17459(new TranslatableText("commands.kill.success.multiple", collection.size()), true);
        }

        return collection.size();
    }
}

