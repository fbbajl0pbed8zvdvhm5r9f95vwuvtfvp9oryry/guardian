package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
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
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.feature.ConfiguredStructureFeature;

public class LocateCommand {
    private static final DynamicCommandExceptionType ERROR_FAILED = new DynamicCommandExceptionType((object) -> {
        return new TranslatableComponent("commands.locate.failed", new Object[]{object});
    });
    private static final DynamicCommandExceptionType ERROR_INVALID = new DynamicCommandExceptionType((object) -> {
        return new TranslatableComponent("commands.locate.invalid", new Object[]{object});
    });

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("locate").requires((commandSourceStack) -> {
            return commandSourceStack.hasPermission(2);
        })).then(Commands.argument("structure", ResourceOrTagLocationArgument.resourceOrTag(Registry.CONFIGURED_STRUCTURE_FEATURE_REGISTRY)).executes((commandContext) -> {
            return locate((CommandSourceStack)commandContext.getSource(), ResourceOrTagLocationArgument.getStructureFeature(commandContext, "structure"));
        })));
    }

    private static int locate(CommandSourceStack commandSourceStack, ResourceOrTagLocationArgument.Result<ConfiguredStructureFeature<?, ?>> result) throws CommandSyntaxException {
        Registry<ConfiguredStructureFeature<?, ?>> registry = commandSourceStack.getLevel().registryAccess().registryOrThrow(Registry.CONFIGURED_STRUCTURE_FEATURE_REGISTRY);
        Either var10000 = result.unwrap();
        Function var10001 = (resourceKey) -> {
            return registry.getHolder(resourceKey).map((holder) -> {
                return HolderSet.direct(holder);
            });
        };
        Objects.requireNonNull(registry);
        HolderSet<ConfiguredStructureFeature<?, ?>> holderSet = (HolderSet)((Optional)var10000.map(var10001, registry::getTag)).orElseThrow(() -> {
            return ERROR_INVALID.create(result.asPrintable());
        });
        BlockPos blockPos = new BlockPos(commandSourceStack.getPosition());
        ServerLevel serverLevel = commandSourceStack.getLevel();
        Pair<BlockPos, Holder<ConfiguredStructureFeature<?, ?>>> pair = serverLevel.getChunkSource().getGenerator().findNearestMapFeature(serverLevel, holderSet, blockPos, 100, false);
        if (pair == null) {
            throw ERROR_FAILED.create(result.asPrintable());
        } else {
            return showLocateResult(commandSourceStack, result, blockPos, pair, "commands.locate.success");
        }
    }

    public static int showLocateResult(CommandSourceStack commandSourceStack, ResourceOrTagLocationArgument.Result<?> result, BlockPos blockPos, Pair<BlockPos, ? extends Holder<?>> pair, String string) {
        BlockPos blockPos2 = (BlockPos)pair.getFirst();
        String string2 = (String)result.unwrap().map((resourceKey) -> {
            return resourceKey.location().toString();
        }, (tagKey) -> {
            ResourceLocation var10000 = tagKey.location();
            return "#" + var10000 + " (" + (String)((Holder)pair.getSecond()).unwrapKey().map((resourceKey) -> {
                return resourceKey.location().toString();
            }).orElse("[unregistered]") + ")";
        });
        int i = Mth.floor(dist(blockPos.getX(), blockPos.getZ(), blockPos2.getX(), blockPos2.getZ()));
        Component component = ComponentUtils.wrapInSquareBrackets(new TranslatableComponent("chat.coordinates", new Object[]{blockPos2.getX(), "~", blockPos2.getZ()})).withStyle((style) -> {
            Style var10000 = style.withColor(ChatFormatting.GREEN);
            ClickEvent.Action var10003 = ClickEvent.Action.SUGGEST_COMMAND;
            int var10004 = blockPos2.getX();
            return var10000.withClickEvent(new ClickEvent(var10003, "/tp @s " + var10004 + " ~ " + blockPos2.getZ())).withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new TranslatableComponent("chat.coordinates.tooltip")));
        });
        commandSourceStack.sendSuccess(new TranslatableComponent(string, new Object[]{string2, component, i}), false);
        return i;
    }

    private static float dist(int i, int j, int k, int l) {
        int m = k - i;
        int n = l - j;
        return Mth.sqrt((float)(m * m + n * n));
    }
}

