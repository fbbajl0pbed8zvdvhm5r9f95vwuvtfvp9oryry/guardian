package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Difficulty;

public class DifficultyCommand {
    private static final DynamicCommandExceptionType ERROR_ALREADY_DIFFICULT = new DynamicCommandExceptionType((object) -> {
        return Component.translatableEscape("commands.difficulty.failure", object);
    });

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> literalArgumentBuilder = Commands.literal("difficulty");
        Difficulty[] var2 = Difficulty.values();
        int var3 = var2.length;

        for(int var4 = 0; var4 < var3; ++var4) {
            Difficulty difficulty = var2[var4];
            literalArgumentBuilder.then(Commands.literal(difficulty.getKey()).executes((commandContext) -> {
                return setDifficulty((CommandSourceStack)commandContext.getSource(), difficulty);
            }));
        }

        commandDispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)literalArgumentBuilder.requires((commandSourceStack) -> {
            return commandSourceStack.hasPermission(2);
        })).executes((commandContext) -> {
            Difficulty difficulty = ((CommandSourceStack)commandContext.getSource()).getLevel().getDifficulty();
            ((CommandSourceStack)commandContext.getSource()).sendSuccess(() -> {
                return Component.translatable("commands.difficulty.query", difficulty.getDisplayName());
            }, false);
            return difficulty.getId();
        }));
    }

    public static int setDifficulty(CommandSourceStack commandSourceStack, Difficulty difficulty) throws CommandSyntaxException {
        MinecraftServer minecraftServer = commandSourceStack.getServer();
        if (minecraftServer.getWorldData().getDifficulty() == difficulty) {
            throw ERROR_ALREADY_DIFFICULT.create(difficulty.getKey());
        } else {
            minecraftServer.setDifficulty(difficulty, true);
            commandSourceStack.sendSuccess(() -> {
                return Component.translatable("commands.difficulty.success", difficulty.getDisplayName());
            }, true);
            return 0;
        }
    }
}

