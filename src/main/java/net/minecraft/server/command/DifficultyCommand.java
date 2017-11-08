package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.ParameterizedCommandExceptionType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;
import net.minecraft.world.Difficulty;

public class DifficultyCommand {
    private static final ParameterizedCommandExceptionType NOTHING_HAPPENED_EXCEPTION = new ParameterizedCommandExceptionType(
        "commands.difficulty.failure", "The difficulty did not change, it is already set to ${difficulty}", "difficulty"
    );

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> literalArgumentBuilder = CommandManager.literal("difficulty");

        for (Difficulty difficulty : Difficulty.values()) {
            literalArgumentBuilder.then(CommandManager.literal(difficulty.getKey()).executes(commandContext -> set(commandContext.getSource(), difficulty)));
        }

        commandDispatcher.register(literalArgumentBuilder.requires(commandSourceStack -> commandSourceStack.hasPermissions(2)).executes(commandContext -> {
            Difficulty difficultyx = commandContext.getSource().getWorld().getDifficulty();
            commandContext.getSource().sendSuccess(new TranslatableText("commands.difficulty.query", difficultyx.getDisplayName()), false);
            return difficultyx.getId();
        }));
    }

    public static int set(CommandSourceStack commandSourceStack, Difficulty difficulty) throws CommandSyntaxException {
        MinecraftServer minecraftServer = commandSourceStack.getServer();
        if (minecraftServer.worlds[0].getDifficulty() == difficulty) {
            throw NOTHING_HAPPENED_EXCEPTION.create(difficulty.getKey());
        }

        minecraftServer.setDifficulty(difficulty);
        commandSourceStack.sendSuccess(new TranslatableText("commands.difficulty.success", difficulty.getDisplayName()), true);
        return 0;
    }
}

