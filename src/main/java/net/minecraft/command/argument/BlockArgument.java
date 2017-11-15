package net.minecraft.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.server.command.source.CommandSourceStack;

public class BlockArgument implements ArgumentType<BlockInput> {
    public static BlockArgument block() {
        return new BlockArgument();
    }

    public <S> BlockInput parse(StringReader stringReader, CommandContextBuilder<S> commandContextBuilder) throws CommandSyntaxException {
        BlockStateParser blockStateParser = BlockStateParser.m_05295371(stringReader);
        return new BlockInput(blockStateParser.getState(), blockStateParser.getProperties().keySet(), blockStateParser.getNbt());
    }

    public static BlockInput getBlock(CommandContext<CommandSourceStack> commandContext, String string) {
        return commandContext.getArgument(string, BlockInput.class);
    }
}

