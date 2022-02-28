package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.datafixers.util.Pair;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceOrTagLocationArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.feature.ConfiguredStructureFeature;

public class LocateCommand {
    private static final DynamicCommandExceptionType ERROR_FAILED = new DynamicCommandExceptionType(
        object -> new TranslatableComponent("commands.locate.failed", object)
    );
    private static final DynamicCommandExceptionType ERROR_INVALID = new DynamicCommandExceptionType(
        object -> new TranslatableComponent("commands.locate.invalid", object)
    );

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("locate")
                .requires(commandSourceStack -> commandSourceStack.hasPermission(2))
                .then(
                    Commands.argument("structure", ResourceOrTagLocationArgument.resourceOrTag(Registry.CONFIGURED_STRUCTURE_FEATURE_REGISTRY))
                        .executes(context -> locate(context.getSource(), ResourceOrTagLocationArgument.getStructureFeature(context, "structure")))
                )
        );
    }

    private static int locate(CommandSourceStack source, ResourceOrTagLocationArgument.Result<ConfiguredStructureFeature<?, ?>> structure) throws CommandSyntaxException {
        Registry<ConfiguredStructureFeature<?, ?>> registry = source.getLevel()
            .registryAccess()
            .registryOrThrow(Registry.CONFIGURED_STRUCTURE_FEATURE_REGISTRY);
        HolderSet<ConfiguredStructureFeature<?, ?>> holderSet = structure.unwrap()
            .map(
                resourceKey -> registry.getHolder((ResourceKey<ConfiguredStructureFeature<?, ?>>)resourceKey).map(holder -> HolderSet.direct(holder)),
                registry::getTag
            )
            .orElseThrow(() -> ERROR_INVALID.create(structure.asPrintable()));
        BlockPos blockPos = new BlockPos(source.getPosition());
        ServerLevel serverLevel = source.getLevel();
        Pair<BlockPos, Holder<ConfiguredStructureFeature<?, ?>>> pair = serverLevel.getChunkSource()
            .getGenerator()
            .findNearestMapFeature(serverLevel, holderSet, blockPos, 100, false);
        if (pair == null) {
            throw ERROR_FAILED.create(structure.asPrintable());
        } else {
            return showLocateResult(source, structure, blockPos, pair, "commands.locate.success");
        }
    }

    public static int showLocateResult(
        CommandSourceStack source, ResourceOrTagLocationArgument.Result<?> structure, BlockPos pos, Pair<BlockPos, ? extends Holder<?>> pair, String string
    ) {
        BlockPos blockPos = pair.getFirst();
        String string2 = structure.unwrap()
            .map(
                resourceKey -> resourceKey.location().toString(),
                tagKey -> "#"
                    + tagKey.location()
                    + " ("
                    + pair.getSecond().unwrapKey().map(resourceKey -> resourceKey.location().toString()).orElse("[unregistered]")
                    + ")"
            );
        int i = Mth.floor(dist(pos.getX(), pos.getZ(), blockPos.getX(), blockPos.getZ()));
        Component component = ComponentUtils.wrapInSquareBrackets(new TranslatableComponent("chat.coordinates", blockPos.getX(), "~", blockPos.getZ()))
            .withStyle(
                style -> style.withColor(ChatFormatting.GREEN)
                    .withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/tp @s " + blockPos.getX() + " ~ " + blockPos.getZ()))
                    .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new TranslatableComponent("chat.coordinates.tooltip")))
            );
        source.sendSuccess(new TranslatableComponent(string, string2, component, i), false);
        return i;
    }

    private static float dist(int x1, int z1, int x2, int z2) {
        int i = x2 - x1;
        int j = z2 - z1;
        return Mth.sqrt(i * i + j * j);
    }
}

