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
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.UnopenedPack;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.LevelData;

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
        return SharedSuggestionProvider.suggest(((CommandSourceStack)commandContext.getSource()).getServer().getPackRepository().getSelected().stream().map(UnopenedPack::getId).map(StringArgumentType::escapeIfRequired), suggestionsBuilder);
    };
    private static final SuggestionProvider<CommandSourceStack> AVAILABLE_PACKS = (commandContext, suggestionsBuilder) -> {
        return SharedSuggestionProvider.suggest(((CommandSourceStack)commandContext.getSource()).getServer().getPackRepository().getUnselected().stream().map(UnopenedPack::getId).map(StringArgumentType::escapeIfRequired), suggestionsBuilder);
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
        PackRepository<UnopenedPack> packRepository = commandSourceStack.getServer().getPackRepository();
        List<UnopenedPack> list = Lists.newArrayList((Iterable)packRepository.getSelected());
        inserter.apply(list, unopenedPack);
        packRepository.setSelected(list);
        LevelData levelData = commandSourceStack.getServer().getLevel(DimensionType.OVERWORLD).getLevelData();
        levelData.getEnabledDataPacks().clear();
        packRepository.getSelected().forEach((unopenedPackx) -> {
            levelData.getEnabledDataPacks().add(unopenedPackx.getId());
        });
        levelData.getDisabledDataPacks().remove(unopenedPack.getId());
        commandSourceStack.sendSuccess(new TranslatableComponent("commands.datapack.enable.success", new Object[]{unopenedPack.getChatLink(true)}), true);
        commandSourceStack.getServer().reloadResources();
        return packRepository.getSelected().size();
    }

    private static int disablePack(CommandSourceStack commandSourceStack, UnopenedPack unopenedPack) {
        PackRepository<UnopenedPack> packRepository = commandSourceStack.getServer().getPackRepository();
        List<UnopenedPack> list = Lists.newArrayList((Iterable)packRepository.getSelected());
        list.remove(unopenedPack);
        packRepository.setSelected(list);
        LevelData levelData = commandSourceStack.getServer().getLevel(DimensionType.OVERWORLD).getLevelData();
        levelData.getEnabledDataPacks().clear();
        packRepository.getSelected().forEach((unopenedPackx) -> {
            levelData.getEnabledDataPacks().add(unopenedPackx.getId());
        });
        levelData.getDisabledDataPacks().add(unopenedPack.getId());
        commandSourceStack.sendSuccess(new TranslatableComponent("commands.datapack.disable.success", new Object[]{unopenedPack.getChatLink(true)}), true);
        commandSourceStack.getServer().reloadResources();
        return packRepository.getSelected().size();
    }

    private static int listPacks(CommandSourceStack commandSourceStack) {
        return listEnabledPacks(commandSourceStack) + listAvailablePacks(commandSourceStack);
    }

    private static int listAvailablePacks(CommandSourceStack commandSourceStack) {
        PackRepository<UnopenedPack> packRepository = commandSourceStack.getServer().getPackRepository();
        if (packRepository.getUnselected().isEmpty()) {
            commandSourceStack.sendSuccess(new TranslatableComponent("commands.datapack.list.available.none", new Object[0]), false);
        } else {
            commandSourceStack.sendSuccess(new TranslatableComponent("commands.datapack.list.available.success", new Object[]{packRepository.getUnselected().size(), ComponentUtils.formatList(packRepository.getUnselected(), (unopenedPack) -> {
                return unopenedPack.getChatLink(false);
            })}), false);
        }

        return packRepository.getUnselected().size();
    }

    private static int listEnabledPacks(CommandSourceStack commandSourceStack) {
        PackRepository<UnopenedPack> packRepository = commandSourceStack.getServer().getPackRepository();
        if (packRepository.getSelected().isEmpty()) {
            commandSourceStack.sendSuccess(new TranslatableComponent("commands.datapack.list.enabled.none", new Object[0]), false);
        } else {
            commandSourceStack.sendSuccess(new TranslatableComponent("commands.datapack.list.enabled.success", new Object[]{packRepository.getSelected().size(), ComponentUtils.formatList(packRepository.getSelected(), (unopenedPack) -> {
                return unopenedPack.getChatLink(true);
            })}), false);
        }

        return packRepository.getSelected().size();
    }

    private static UnopenedPack getPack(CommandContext<CommandSourceStack> commandContext, String string, boolean bl) throws CommandSyntaxException {
        String string2 = StringArgumentType.getString(commandContext, string);
        PackRepository<UnopenedPack> packRepository = ((CommandSourceStack)commandContext.getSource()).getServer().getPackRepository();
        UnopenedPack unopenedPack = packRepository.getPack(string2);
        if (unopenedPack == null) {
            throw ERROR_UNKNOWN_PACK.create(string2);
        } else {
            boolean bl2 = packRepository.getSelected().contains(unopenedPack);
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

