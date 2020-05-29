package net.minecraft.server.commands;

import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.UnopenedPack;

public class DataPackCommand {
    private static final DynamicCommandExceptionType ERROR_UNKNOWN_PACK = new DynamicCommandExceptionType((object) -> {
        return new TranslatableComponent("commands.datapack.unknown", new Object[]{object});
    });
    private static final DynamicCommandExceptionType ERROR_PACK_ALREADY_ENABLED = new DynamicCommandExceptionType((object) -> {
        return new TranslatableComponent("commands.datapack.enable.failed", new Object[]{object});
    });
    private static final DynamicCommandExceptionType ERROR_PACK_ALREADY_DISABLED = new DynamicCommandExceptionType((object) -> {
        return new TranslatableComponent("commands.datapack.disable.failed", new Object[]{object});
    });
    private static final SuggestionProvider<CommandSourceStack> SELECTED_PACKS = (commandContext, suggestionsBuilder) -> {
        return SharedSuggestionProvider.suggest(((CommandSourceStack)commandContext.getSource()).getServer().getPackRepository().getSelectedIds().stream().map(StringArgumentType::escapeIfRequired), suggestionsBuilder);
    };
    private static final SuggestionProvider<CommandSourceStack> AVAILABLE_PACKS = (commandContext, suggestionsBuilder) -> {
        return SharedSuggestionProvider.suggest(((CommandSourceStack)commandContext.getSource()).getServer().getPackRepository().getAvailableIds().stream().map(StringArgumentType::escapeIfRequired), suggestionsBuilder);
    };

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("datapack").requires((commandSourceStack) -> {
            return commandSourceStack.hasPermission(2);
        })).then(Commands.literal("enable").then(((RequiredArgumentBuilder)((RequiredArgumentBuilder)((RequiredArgumentBuilder)((RequiredArgumentBuilder)Commands.argument("name", StringArgumentType.string()).suggests(AVAILABLE_PACKS).executes((commandContext) -> {
            return enablePack((CommandSourceStack)commandContext.getSource(), getPack(commandContext, "name", true), (list, unopenedPack) -> {
                unopenedPack.getDefaultPosition().insert(list, unopenedPack, (unopenedPackx) -> {
                    return unopenedPackx;
                }, false);
            });
        })).then(Commands.literal("after").then(Commands.argument("existing", StringArgumentType.string()).suggests(SELECTED_PACKS).executes((commandContext) -> {
            return enablePack((CommandSourceStack)commandContext.getSource(), getPack(commandContext, "name", true), (list, unopenedPack) -> {
                list.add(list.indexOf(getPack(commandContext, "existing", false)) + 1, unopenedPack);
            });
        })))).then(Commands.literal("before").then(Commands.argument("existing", StringArgumentType.string()).suggests(SELECTED_PACKS).executes((commandContext) -> {
            return enablePack((CommandSourceStack)commandContext.getSource(), getPack(commandContext, "name", true), (list, unopenedPack) -> {
                list.add(list.indexOf(getPack(commandContext, "existing", false)), unopenedPack);
            });
        })))).then(Commands.literal("last").executes((commandContext) -> {
            return enablePack((CommandSourceStack)commandContext.getSource(), getPack(commandContext, "name", true), List::add);
        }))).then(Commands.literal("first").executes((commandContext) -> {
            return enablePack((CommandSourceStack)commandContext.getSource(), getPack(commandContext, "name", true), (list, unopenedPack) -> {
                list.add(0, unopenedPack);
            });
        }))))).then(Commands.literal("disable").then(Commands.argument("name", StringArgumentType.string()).suggests(SELECTED_PACKS).executes((commandContext) -> {
            return disablePack((CommandSourceStack)commandContext.getSource(), getPack(commandContext, "name", false));
        })))).then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("list").executes((commandContext) -> {
            return listPacks((CommandSourceStack)commandContext.getSource());
        })).then(Commands.literal("available").executes((commandContext) -> {
            return listAvailablePacks((CommandSourceStack)commandContext.getSource());
        }))).then(Commands.literal("enabled").executes((commandContext) -> {
            return listEnabledPacks((CommandSourceStack)commandContext.getSource());
        }))));
    }

    private static int enablePack(CommandSourceStack commandSourceStack, UnopenedPack unopenedPack, Inserter inserter) throws CommandSyntaxException {
        PackRepository<?> packRepository = commandSourceStack.getServer().getPackRepository();
        List<UnopenedPack> list = Lists.newArrayList((Iterable)packRepository.getSelectedPacks());
        inserter.apply(list, unopenedPack);
        commandSourceStack.sendSuccess(new TranslatableComponent("commands.datapack.enable.success", new Object[]{unopenedPack.getChatLink(true)}), true);
        ReloadCommand.reloadPacks((Collection)list.stream().map(UnopenedPack::getId).collect(Collectors.toList()), commandSourceStack);
        return list.size();
    }

    private static int disablePack(CommandSourceStack commandSourceStack, UnopenedPack unopenedPack) {
        PackRepository<?> packRepository = commandSourceStack.getServer().getPackRepository();
        List<UnopenedPack> list = Lists.newArrayList((Iterable)packRepository.getSelectedPacks());
        list.remove(unopenedPack);
        ReloadCommand.reloadPacks((Collection)list.stream().map(UnopenedPack::getId).collect(Collectors.toList()), commandSourceStack);
        commandSourceStack.sendSuccess(new TranslatableComponent("commands.datapack.disable.success", new Object[]{unopenedPack.getChatLink(true)}), true);
        return list.size();
    }

    private static int listPacks(CommandSourceStack commandSourceStack) {
        return listEnabledPacks(commandSourceStack) + listAvailablePacks(commandSourceStack);
    }

    private static int listAvailablePacks(CommandSourceStack commandSourceStack) {
        PackRepository<?> packRepository = commandSourceStack.getServer().getPackRepository();
        packRepository.reload();
        Collection<? extends UnopenedPack> collection = packRepository.getSelectedPacks();
        Collection<? extends UnopenedPack> collection2 = packRepository.getAvailablePacks();
        List<UnopenedPack> list = (List)collection2.stream().filter((unopenedPack) -> {
            return !collection.contains(unopenedPack);
        }).collect(Collectors.toList());
        if (list.isEmpty()) {
            commandSourceStack.sendSuccess(new TranslatableComponent("commands.datapack.list.available.none"), false);
        } else {
            commandSourceStack.sendSuccess(new TranslatableComponent("commands.datapack.list.available.success", new Object[]{list.size(), ComponentUtils.formatList(list, (unopenedPack) -> {
                return unopenedPack.getChatLink(false);
            })}), false);
        }

        return list.size();
    }

    private static int listEnabledPacks(CommandSourceStack commandSourceStack) {
        PackRepository<?> packRepository = commandSourceStack.getServer().getPackRepository();
        packRepository.reload();
        Collection<? extends UnopenedPack> collection = packRepository.getSelectedPacks();
        if (collection.isEmpty()) {
            commandSourceStack.sendSuccess(new TranslatableComponent("commands.datapack.list.enabled.none"), false);
        } else {
            commandSourceStack.sendSuccess(new TranslatableComponent("commands.datapack.list.enabled.success", new Object[]{collection.size(), ComponentUtils.formatList(collection, (unopenedPack) -> {
                return unopenedPack.getChatLink(true);
            })}), false);
        }

        return collection.size();
    }

    private static UnopenedPack getPack(CommandContext<CommandSourceStack> commandContext, String string, boolean bl) throws CommandSyntaxException {
        String string2 = StringArgumentType.getString(commandContext, string);
        PackRepository<?> packRepository = ((CommandSourceStack)commandContext.getSource()).getServer().getPackRepository();
        UnopenedPack unopenedPack = packRepository.getPack(string2);
        if (unopenedPack == null) {
            throw ERROR_UNKNOWN_PACK.create(string2);
        } else {
            boolean bl2 = packRepository.getSelectedPacks().contains(unopenedPack);
            if (bl && bl2) {
                throw ERROR_PACK_ALREADY_ENABLED.create(string2);
            } else if (!bl && !bl2) {
                throw ERROR_PACK_ALREADY_DISABLED.create(string2);
            } else {
                return unopenedPack;
            }
        }
    }

    interface Inserter {
        void apply(List<UnopenedPack> var1, UnopenedPack var2) throws CommandSyntaxException;
    }
}

