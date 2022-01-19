package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.commands.synchronization.SuggestionProviders;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.feature.StructureFeature;

public class LocateCommand {
    private static final DynamicCommandExceptionType ERROR_FAILED = new DynamicCommandExceptionType((object) -> {
        return new TranslatableComponent("commands.locate.failed", new Object[]{object});
    });

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("locate").requires((commandSourceStack) -> {
            return commandSourceStack.hasPermission(2);
        })).then(Commands.argument("structure", ResourceLocationArgument.id()).suggests(SuggestionProviders.AVAILABLE_STRUCTURES).executes((commandContext) -> {
            return locate((CommandSourceStack)commandContext.getSource(), ResourceLocationArgument.getStructureFeature(commandContext, "structure"));
        })));
    }

    private static int locate(CommandSourceStack commandSourceStack, ResourceLocationArgument.LocatedResource<StructureFeature<?>> locatedResource) throws CommandSyntaxException {
        StructureFeature<?> structureFeature = (StructureFeature)locatedResource.resource();
        BlockPos blockPos = new BlockPos(commandSourceStack.getPosition());
        BlockPos blockPos2 = commandSourceStack.getLevel().findNearestMapFeature(structureFeature, blockPos, 100, false);
        ResourceLocation resourceLocation = locatedResource.id();
        if (blockPos2 == null) {
            throw ERROR_FAILED.create(resourceLocation);
        } else {
            return showLocateResult(commandSourceStack, resourceLocation.toString(), blockPos, blockPos2, "commands.locate.success");
        }
    }

    public static int showLocateResult(CommandSourceStack commandSourceStack, String string, BlockPos blockPos, BlockPos blockPos2, String string2) {
        int i = Mth.floor(dist(blockPos.getX(), blockPos.getZ(), blockPos2.getX(), blockPos2.getZ()));
        Component component = ComponentUtils.wrapInSquareBrackets(new TranslatableComponent("chat.coordinates", new Object[]{blockPos2.getX(), "~", blockPos2.getZ()})).withStyle((style) -> {
            Style var10000 = style.withColor(ChatFormatting.GREEN);
            ClickEvent.Action var10003 = ClickEvent.Action.SUGGEST_COMMAND;
            int var10004 = blockPos2.getX();
            return var10000.withClickEvent(new ClickEvent(var10003, "/tp @s " + var10004 + " ~ " + blockPos2.getZ())).withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new TranslatableComponent("chat.coordinates.tooltip")));
        });
        commandSourceStack.sendSuccess(new TranslatableComponent(string2, new Object[]{string, component, i}), false);
        return i;
    }

    private static float dist(int i, int j, int k, int l) {
        int m = k - i;
        int n = l - j;
        return Mth.sqrt((float)(m * m + n * n));
    }
}

