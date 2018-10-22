package net.minecraft.server.dedicated.command;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import net.minecraft.class_3915;
import net.minecraft.class_3965;
import net.minecraft.class_4073;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.command.CommandManager;
import net.minecraft.text.TranslatableText;

public class DeOpCommand {
    private static final SimpleCommandExceptionType field_21720 = new SimpleCommandExceptionType(new TranslatableText("commands.deop.failed"));

    public static void method_20641(CommandDispatcher<class_3915> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.method_17529("deop")
                .requires(lvt0 -> lvt0.method_17575(3))
                .then(
                    CommandManager.method_17530("targets", class_4073.method_17988())
                        .suggests(
                            (commandContext, suggestionsBuilder) -> class_3965.method_17570(
                                commandContext.getSource().method_17473().getPlayerManager().getOpNames(), suggestionsBuilder
                            )
                        )
                        .executes(commandContext -> method_20640(commandContext.getSource(), class_4073.method_17991(commandContext, "targets")))
                )
        );
    }

    private static int method_20640(class_3915 lvt0, Collection<GameProfile> collection) throws CommandSyntaxException {
        PlayerManager playerManager = lvt0.method_17473().getPlayerManager();
        int i = 0;

        for (GameProfile gameProfile : collection) {
            if (playerManager.isOperator(gameProfile)) {
                playerManager.deop(gameProfile);
                i++;
                lvt0.method_17459(new TranslatableText("commands.deop.success", collection.iterator().next().getName()), true);
            }
        }

        if (i == 0) {
            throw field_21720.create();
        }

        lvt0.method_17473().method_20313(lvt0);
        return i;
    }
}

