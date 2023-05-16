package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import java.util.Iterator;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class GiveCommand {
    public static final int MAX_ALLOWED_ITEMSTACKS = 100;

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher, CommandBuildContext commandBuildContext) {
        commandDispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("give").requires((commandSourceStack) -> {
            return commandSourceStack.hasPermission(2);
        })).then(Commands.argument("targets", EntityArgument.players()).then(((RequiredArgumentBuilder)Commands.argument("item", ItemArgument.item(commandBuildContext)).executes((commandContext) -> {
            return giveItem((CommandSourceStack)commandContext.getSource(), ItemArgument.getItem(commandContext, "item"), EntityArgument.getPlayers(commandContext, "targets"), 1);
        })).then(Commands.argument("count", IntegerArgumentType.integer(1)).executes((commandContext) -> {
            return giveItem((CommandSourceStack)commandContext.getSource(), ItemArgument.getItem(commandContext, "item"), EntityArgument.getPlayers(commandContext, "targets"), IntegerArgumentType.getInteger(commandContext, "count"));
        })))));
    }

    private static int giveItem(CommandSourceStack commandSourceStack, ItemInput itemInput, Collection<ServerPlayer> collection, int i) throws CommandSyntaxException {
        int j = itemInput.getItem().getMaxStackSize();
        int k = j * 100;
        ItemStack itemStack = itemInput.createItemStack(i, false);
        if (i > k) {
            commandSourceStack.sendFailure(Component.translatable("commands.give.failed.toomanyitems", k, itemStack.getDisplayName()));
            return 0;
        } else {
            Iterator var7 = collection.iterator();

            label44:
            while(var7.hasNext()) {
                ServerPlayer serverPlayer = (ServerPlayer)var7.next();
                int l = i;

                while(true) {
                    while(true) {
                        if (l <= 0) {
                            continue label44;
                        }

                        int m = Math.min(j, l);
                        l -= m;
                        ItemStack itemStack2 = itemInput.createItemStack(m, false);
                        boolean bl = serverPlayer.getInventory().add(itemStack2);
                        ItemEntity itemEntity;
                        if (bl && itemStack2.isEmpty()) {
                            itemStack2.setCount(1);
                            itemEntity = serverPlayer.drop(itemStack2, false);
                            if (itemEntity != null) {
                                itemEntity.makeFakeItem();
                            }

                            serverPlayer.level().playSound((Player)null, serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F, ((serverPlayer.getRandom().nextFloat() - serverPlayer.getRandom().nextFloat()) * 0.7F + 1.0F) * 2.0F);
                            serverPlayer.containerMenu.broadcastChanges();
                        } else {
                            itemEntity = serverPlayer.drop(itemStack2, false);
                            if (itemEntity != null) {
                                itemEntity.setNoPickUpDelay();
                                itemEntity.setTarget(serverPlayer.getUUID());
                            }
                        }
                    }
                }
            }

            if (collection.size() == 1) {
                commandSourceStack.sendSuccess(() -> {
                    return Component.translatable("commands.give.success.single", i, itemStack.getDisplayName(), ((ServerPlayer)collection.iterator().next()).getDisplayName());
                }, true);
            } else {
                commandSourceStack.sendSuccess(() -> {
                    return Component.translatable("commands.give.success.single", i, itemStack.getDisplayName(), collection.size());
                }, true);
            }

            return collection.size();
        }
    }
}

