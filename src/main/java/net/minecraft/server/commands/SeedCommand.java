package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;

public class SeedCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher, boolean bl) {
        commandDispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("seed").requires((commandSourceStack) -> {
            return !bl || commandSourceStack.hasPermission(2);
        })).executes((commandContext) -> {
            long l = ((CommandSourceStack)commandContext.getSource()).getLevel().getSeed();
            Component component = ComponentUtils.copyOnClickText(String.valueOf(l));
            ((CommandSourceStack)commandContext.getSource()).sendSuccess(() -> {
                return Component.translatable("commands.seed.success", component);
            }, false);
            return (int)l;
        }));
    }
}

