package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Formatting;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.Text;
import net.minecraft.text.TextUtils;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

public class LocateCommand {
    private static final SimpleCommandExceptionType UNABLE_TO_LOCATE_EXCEPTION = new SimpleCommandExceptionType(
        "commands.locate.failed", "Could not find that structure nearby"
    );

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("locate")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(CommandManager.literal("Village").executes(commandContext -> locate(commandContext.getSource(), "Village")))
                .then(CommandManager.literal("Mineshaft").executes(commandContext -> locate(commandContext.getSource(), "Mineshaft")))
                .then(CommandManager.literal("Mansion").executes(commandContext -> locate(commandContext.getSource(), "Mansion")))
                .then(CommandManager.literal("Igloo").executes(commandContext -> locate(commandContext.getSource(), "Igloo")))
                .then(CommandManager.literal("Desert_Pyramid").executes(commandContext -> locate(commandContext.getSource(), "Desert_Pyramid")))
                .then(CommandManager.literal("Jungle_Pyramid").executes(commandContext -> locate(commandContext.getSource(), "Jungle_Pyramid")))
                .then(CommandManager.literal("Swamp_Hut").executes(commandContext -> locate(commandContext.getSource(), "Swamp_Hut")))
                .then(CommandManager.literal("Stronghold").executes(commandContext -> locate(commandContext.getSource(), "Stronghold")))
                .then(CommandManager.literal("Monument").executes(commandContext -> locate(commandContext.getSource(), "Monument")))
                .then(CommandManager.literal("Fortress").executes(commandContext -> locate(commandContext.getSource(), "Fortress")))
                .then(CommandManager.literal("EndCity").executes(commandContext -> locate(commandContext.getSource(), "EndCity")))
                .then(CommandManager.literal("Ocean_Ruin").executes(commandContext -> locate(commandContext.getSource(), "Ocean_Ruin")))
                .then(CommandManager.literal("Buried_Treasure").executes(commandContext -> locate(commandContext.getSource(), "Buried_Treasure")))
                .then(CommandManager.literal("Shipwreck").executes(commandContext -> locate(commandContext.getSource(), "Shipwreck")))
        );
    }

    private static int locate(CommandSourceStack commandSourceStack, String string) throws CommandSyntaxException {
        BlockPos blockPos = commandSourceStack.getWorld().findNearestStructure(string, new BlockPos(commandSourceStack.getPos()), false, 100);
        if (blockPos == null) {
            throw UNABLE_TO_LOCATE_EXCEPTION.create();
        }

        int i = MathHelper.floor(blockPos.distanceTo(new BlockPos(commandSourceStack.getPos())));
        Text text = TextUtils.wrapInSquareBrackets(new TranslatableText("chat.coordinates", blockPos.getX(), "~", blockPos.getZ()));
        text.getStyle().setClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/tp @s " + blockPos.getX() + " ~ " + blockPos.getZ()));
        text.getStyle().setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new TranslatableText("chat.coordinates.tooltip")));
        text.getStyle().setColor(Formatting.GREEN);
        commandSourceStack.sendSuccess(new TranslatableText("commands.locate.success", string, text, i), false);
        return i;
    }
}

