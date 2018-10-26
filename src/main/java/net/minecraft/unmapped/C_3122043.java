package net.minecraft.unmapped;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.command.argument.BlockPosArgument;
import net.minecraft.command.argument.EntityArgument;
import net.minecraft.command.argument.IdentifierArgument;
import net.minecraft.command.argument.ItemArgument;
import net.minecraft.command.argument.SlotArgument;
import net.minecraft.command.argument.Vec3dArgument;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.server.command.ReplaceItemCommand;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameters;
import net.minecraft.world.gen.loot.LootTable;
import net.minecraft.world.gen.loot.LootTables;

public class C_3122043 {
    public static final SuggestionProvider<CommandSourceStack> f_0666347 = (commandContext, suggestionsBuilder) -> {
        LootTables lootTables = commandContext.getSource().getServer().getLootTables();
        return net.minecraft.command.SuggestionProvider.suggestResource(lootTables.m_2674658(), suggestionsBuilder);
    };
    private static final DynamicCommandExceptionType f_3076989 = new DynamicCommandExceptionType(
        object -> new TranslatableText("commands.drop.no_held_items", object)
    );
    private static final DynamicCommandExceptionType f_3308508 = new DynamicCommandExceptionType(
        object -> new TranslatableText("commands.drop.no_loot_table", object)
    );

    public static void m_6160411(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            m_1669960(
                CommandManager.literal("drop").requires(commandSourceStack -> commandSourceStack.hasPermissions(2)),
                (argumentBuilder, c_8109109) -> argumentBuilder.then(
                        CommandManager.literal("award")
                            .then(
                                CommandManager.argument("loot_table", IdentifierArgument.identifier())
                                    .suggests(f_0666347)
                                    .executes(commandContext -> m_7542017(commandContext, IdentifierArgument.getId(commandContext, "loot_table"), c_8109109))
                            )
                    )
                    .then(
                        CommandManager.literal("fish")
                            .then(
                                CommandManager.argument("loot_table", IdentifierArgument.identifier())
                                    .suggests(f_0666347)
                                    .then(
                                        CommandManager.argument("pos", BlockPosArgument.blockPos())
                                            .executes(
                                                commandContext -> m_6513185(
                                                    commandContext,
                                                    IdentifierArgument.getId(commandContext, "loot_table"),
                                                    BlockPosArgument.getLoadedBlockPos(commandContext, "pos"),
                                                    ItemStack.EMPTY,
                                                    c_8109109
                                                )
                                            )
                                            .then(
                                                CommandManager.argument("tool", ItemArgument.item())
                                                    .executes(
                                                        commandContext -> m_6513185(
                                                            commandContext,
                                                            IdentifierArgument.getId(commandContext, "loot_table"),
                                                            BlockPosArgument.getLoadedBlockPos(commandContext, "pos"),
                                                            ItemArgument.getItem(commandContext, "tool").createItem(1, false),
                                                            c_8109109
                                                        )
                                                    )
                                            )
                                            .then(
                                                CommandManager.literal("mainhand")
                                                    .executes(
                                                        commandContext -> m_6513185(
                                                            commandContext,
                                                            IdentifierArgument.getId(commandContext, "loot_table"),
                                                            BlockPosArgument.getLoadedBlockPos(commandContext, "pos"),
                                                            m_0676043(commandContext.getSource(), EquipmentSlot.MAIN_HAND),
                                                            c_8109109
                                                        )
                                                    )
                                            )
                                            .then(
                                                CommandManager.literal("offhand")
                                                    .executes(
                                                        commandContext -> m_6513185(
                                                            commandContext,
                                                            IdentifierArgument.getId(commandContext, "loot_table"),
                                                            BlockPosArgument.getLoadedBlockPos(commandContext, "pos"),
                                                            m_0676043(commandContext.getSource(), EquipmentSlot.OFF_HAND),
                                                            c_8109109
                                                        )
                                                    )
                                            )
                                    )
                            )
                    )
                    .then(
                        CommandManager.literal("loot")
                            .then(
                                CommandManager.argument("loot_table", IdentifierArgument.identifier())
                                    .suggests(f_0666347)
                                    .executes(commandContext -> m_8285460(commandContext, IdentifierArgument.getId(commandContext, "loot_table"), c_8109109))
                            )
                    )
                    .then(
                        CommandManager.literal("kill")
                            .then(
                                CommandManager.argument("target", EntityArgument.entity())
                                    .executes(commandContext -> m_6243740(commandContext, EntityArgument.getEntity(commandContext, "target"), c_8109109))
                            )
                    )
                    .then(
                        CommandManager.literal("mine")
                            .then(
                                CommandManager.argument("pos", BlockPosArgument.blockPos())
                                    .executes(
                                        commandContext -> m_7071537(
                                            commandContext, BlockPosArgument.getLoadedBlockPos(commandContext, "pos"), ItemStack.EMPTY, c_8109109
                                        )
                                    )
                                    .then(
                                        CommandManager.argument("tool", ItemArgument.item())
                                            .executes(
                                                commandContext -> m_7071537(
                                                    commandContext,
                                                    BlockPosArgument.getLoadedBlockPos(commandContext, "pos"),
                                                    ItemArgument.getItem(commandContext, "tool").createItem(1, false),
                                                    c_8109109
                                                )
                                            )
                                    )
                                    .then(
                                        CommandManager.literal("mainhand")
                                            .executes(
                                                commandContext -> m_7071537(
                                                    commandContext,
                                                    BlockPosArgument.getLoadedBlockPos(commandContext, "pos"),
                                                    m_0676043(commandContext.getSource(), EquipmentSlot.MAIN_HAND),
                                                    c_8109109
                                                )
                                            )
                                    )
                                    .then(
                                        CommandManager.literal("offhand")
                                            .executes(
                                                commandContext -> m_7071537(
                                                    commandContext,
                                                    BlockPosArgument.getLoadedBlockPos(commandContext, "pos"),
                                                    m_0676043(commandContext.getSource(), EquipmentSlot.OFF_HAND),
                                                    c_8109109
                                                )
                                            )
                                    )
                            )
                    )
            )
        );
    }

    private static <T extends ArgumentBuilder<CommandSourceStack, T>> T m_1669960(T argumentBuilder, C_3122043.C_6073811 c_6073811) {
        return argumentBuilder.then(
                CommandManager.literal("player")
                    .then(
                        c_6073811.construct(
                            CommandManager.argument("players", EntityArgument.players()),
                            (commandContext, list, c_5830651) -> m_6810833(EntityArgument.getPlayers(commandContext, "players"), list, c_5830651)
                        )
                    )
            )
            .then(
                CommandManager.literal("entity")
                    .then(
                        CommandManager.argument("entities", EntityArgument.entities())
                            .then(
                                c_6073811.construct(
                                        CommandManager.argument("slot", SlotArgument.slot()),
                                        (commandContext, list, c_5830651) -> m_1244903(
                                            EntityArgument.getEntities(commandContext, "entities"),
                                            SlotArgument.getSlot(commandContext, "slot"),
                                            -1,
                                            list,
                                            c_5830651
                                        )
                                    )
                                    .then(
                                        c_6073811.construct(
                                            CommandManager.argument("count", IntegerArgumentType.integer(0)),
                                            (commandContext, list, c_5830651) -> m_1244903(
                                                EntityArgument.getEntities(commandContext, "entities"),
                                                SlotArgument.getSlot(commandContext, "slot"),
                                                IntegerArgumentType.getInteger(commandContext, "count"),
                                                list,
                                                c_5830651
                                            )
                                        )
                                    )
                            )
                    )
            )
            .then(
                CommandManager.literal("block")
                    .then(
                        CommandManager.argument("targetPos", BlockPosArgument.blockPos())
                            .then(
                                c_6073811.construct(
                                    CommandManager.literal("distribute"),
                                    (commandContext, list, c_5830651) -> m_1547437(
                                        commandContext.getSource(), BlockPosArgument.getLoadedBlockPos(commandContext, "targetPos"), list, c_5830651
                                    )
                                )
                            )
                            .then(
                                CommandManager.literal("insert")
                                    .then(
                                        c_6073811.construct(
                                                CommandManager.argument("slot", SlotArgument.slot()),
                                                (commandContext, list, c_5830651) -> m_1487971(
                                                    commandContext.getSource(),
                                                    BlockPosArgument.getLoadedBlockPos(commandContext, "targetPos"),
                                                    SlotArgument.getSlot(commandContext, "slot"),
                                                    -1,
                                                    false,
                                                    list,
                                                    c_5830651
                                                )
                                            )
                                            .then(
                                                c_6073811.construct(
                                                    CommandManager.literal("replace"),
                                                    (commandContext, list, c_5830651) -> m_1487971(
                                                        commandContext.getSource(),
                                                        BlockPosArgument.getLoadedBlockPos(commandContext, "targetPos"),
                                                        IntegerArgumentType.getInteger(commandContext, "slot"),
                                                        -1,
                                                        true,
                                                        list,
                                                        c_5830651
                                                    )
                                                )
                                            )
                                            .then(
                                                c_6073811.construct(
                                                        CommandManager.argument("count", IntegerArgumentType.integer(0)),
                                                        (commandContext, list, c_5830651) -> m_1487971(
                                                            commandContext.getSource(),
                                                            BlockPosArgument.getLoadedBlockPos(commandContext, "targetPos"),
                                                            IntegerArgumentType.getInteger(commandContext, "slot"),
                                                            IntegerArgumentType.getInteger(commandContext, "count"),
                                                            false,
                                                            list,
                                                            c_5830651
                                                        )
                                                    )
                                                    .then(
                                                        c_6073811.construct(
                                                            CommandManager.literal("replace"),
                                                            (commandContext, list, c_5830651) -> m_1487971(
                                                                commandContext.getSource(),
                                                                BlockPosArgument.getLoadedBlockPos(commandContext, "targetPos"),
                                                                IntegerArgumentType.getInteger(commandContext, "slot"),
                                                                IntegerArgumentType.getInteger(commandContext, "count"),
                                                                true,
                                                                list,
                                                                c_5830651
                                                            )
                                                        )
                                                    )
                                            )
                                    )
                            )
                    )
            )
            .then(
                CommandManager.literal("world")
                    .then(
                        c_6073811.construct(
                            CommandManager.argument("targetPos", Vec3dArgument.vec3d()),
                            (commandContext, list, c_5830651) -> m_0544334(
                                commandContext.getSource(), Vec3dArgument.getVec3d(commandContext, "targetPos"), list, c_5830651
                            )
                        )
                    )
            );
    }

    private static Inventory m_2446584(CommandSourceStack commandSourceStack, BlockPos blockPos) throws CommandSyntaxException {
        BlockEntity blockEntity = commandSourceStack.getWorld().getBlockEntity(blockPos);
        if (!(blockEntity instanceof Inventory)) {
            throw ReplaceItemCommand.BLOCK_IS_NOT_INVENTORY_EXCEPTION.create();
        } else {
            return (Inventory)blockEntity;
        }
    }

    private static int m_1547437(CommandSourceStack commandSourceStack, BlockPos blockPos, List<ItemStack> list, C_3122043.C_5830651 c_5830651) throws CommandSyntaxException {
        Inventory inventory = m_2446584(commandSourceStack, blockPos);
        int i = 0;

        for (ItemStack itemStack : list) {
            if (m_6450434(inventory, itemStack.copy())) {
                inventory.markDirty();
                i++;
            }
        }

        c_5830651.accept(i);
        return i;
    }

    private static boolean m_6450434(Inventory inventory, ItemStack itemStack) {
        boolean bl = false;

        for (int i = 0; i < inventory.getSize() && !itemStack.isEmpty(); i++) {
            ItemStack itemStack2 = inventory.getItem(i);
            if (inventory.isItemAllowed(i, itemStack)) {
                if (itemStack2.isEmpty()) {
                    inventory.setItem(i, itemStack);
                    bl = true;
                    break;
                }

                if (m_7679053(itemStack2, itemStack)) {
                    int j = itemStack.getMaxSize() - itemStack2.getSize();
                    int k = Math.min(itemStack.getSize(), j);
                    itemStack.decrease(k);
                    itemStack2.increase(k);
                    bl = true;
                }
            }
        }

        return bl;
    }

    private static int m_1487971(
        CommandSourceStack commandSourceStack, BlockPos blockPos, int i, int j, boolean bl, List<ItemStack> list, C_3122043.C_5830651 c_5830651
    ) throws CommandSyntaxException {
        int k = 0;
        Inventory inventory = m_2446584(commandSourceStack, blockPos);
        int l = inventory.getSize();
        if (i >= 0 && i < l) {
            if (j == -1) {
                j = inventory.getSize() - i;
            }

            if (!bl) {
                j = Math.min(list.size(), j);
            }

            for (int m = 0; m < j; m++) {
                int n = i + m;
                ItemStack itemStack = m < list.size() ? list.get(m) : ItemStack.EMPTY;
                if (inventory.isItemAllowed(n, itemStack)) {
                    ItemStack itemStack2 = inventory.getItem(n);
                    if (bl || itemStack2.isEmpty()) {
                        inventory.setItem(n, itemStack);
                        k++;
                    } else if (m_7679053(itemStack2, itemStack)) {
                        int o = itemStack2.getMaxSize() - itemStack2.getSize();
                        int p = Math.min(itemStack.getSize(), o);
                        itemStack2.increase(p);
                        k++;
                    }
                }
            }

            c_5830651.accept(k);
            return k;
        } else {
            throw ReplaceItemCommand.SLOT_IS_NOT_APPLICABLE_EXCEPTION.create(i);
        }
    }

    private static boolean m_7679053(ItemStack itemStack, ItemStack itemStack2) {
        return itemStack.getItem() == itemStack2.getItem()
            && itemStack.getDamage() == itemStack2.getDamage()
            && itemStack.getSize() <= itemStack.getMaxSize()
            && Objects.equals(itemStack.getNbt(), itemStack2.getNbt());
    }

    private static int m_6810833(Collection<ServerPlayerEntity> collection, List<ItemStack> list, C_3122043.C_5830651 c_5830651) throws CommandSyntaxException {
        int i = 0;

        for (ItemStack itemStack : list) {
            for (ServerPlayerEntity serverPlayerEntity : collection) {
                if (serverPlayerEntity.inventory.addItem(itemStack.copy())) {
                    i++;
                }
            }
        }

        c_5830651.accept(i);
        return i;
    }

    private static int m_1244903(Collection<? extends Entity> collection, int i, int j, List<ItemStack> list, C_3122043.C_5830651 c_5830651) throws CommandSyntaxException {
        int k = 0;
        if (j == -1) {
            j = list.size();
        }

        for (Entity entity : collection) {
            if (entity instanceof ServerPlayerEntity) {
                ServerPlayerEntity serverPlayerEntity = (ServerPlayerEntity)entity;
                serverPlayerEntity.playerMenu.updateListeners();

                for (int l = 0; l < j; l++) {
                    ItemStack itemStack = l < list.size() ? list.get(l).copy() : ItemStack.EMPTY;
                    if (entity.replaceItem(i + l, itemStack)) {
                        k++;
                    }
                }

                serverPlayerEntity.playerMenu.updateListeners();
            } else {
                for (int m = 0; m < j; m++) {
                    ItemStack itemStack2 = m < list.size() ? list.get(m).copy() : ItemStack.EMPTY;
                    if (entity.replaceItem(i + m, itemStack2)) {
                        k++;
                    }
                }
            }
        }

        c_5830651.accept(k);
        return k;
    }

    private static int m_0544334(CommandSourceStack commandSourceStack, Vec3d vec3d, List<ItemStack> list, C_3122043.C_5830651 c_5830651) throws CommandSyntaxException {
        ServerWorld serverWorld = commandSourceStack.getWorld();
        list.forEach(itemStack -> {
            ItemEntity itemEntity = new ItemEntity(serverWorld, vec3d.x, vec3d.y, vec3d.z, itemStack.copy());
            itemEntity.setDefaultPickUpDelay();
            serverWorld.addEntity(itemEntity);
        });
        int i = list.size();
        c_5830651.accept(i);
        return i;
    }

    private static void m_6178821(CommandSourceStack commandSourceStack, List<ItemStack> list, int i) {
        if (i == 1) {
            ItemStack itemStack = list.get(0);
            commandSourceStack.sendSuccess(new TranslatableText("commands.drop.success.single", itemStack.getSize(), itemStack.getDisplayName()), false);
        } else {
            commandSourceStack.sendSuccess(new TranslatableText("commands.drop.success.multiple", i), false);
        }
    }

    private static void m_3681945(CommandSourceStack commandSourceStack, List<ItemStack> list, int i, Identifier identifier) {
        if (i == 1) {
            ItemStack itemStack = list.isEmpty() ? ItemStack.EMPTY : list.get(0);
            commandSourceStack.sendSuccess(
                new TranslatableText("commands.drop.success.single_with_table", itemStack.getSize(), itemStack.getDisplayName(), identifier), false
            );
        } else {
            commandSourceStack.sendSuccess(new TranslatableText("commands.drop.success.multiple_with_table", i, identifier), false);
        }
    }

    private static ItemStack m_0676043(CommandSourceStack commandSourceStack, EquipmentSlot equipmentSlot) throws CommandSyntaxException {
        Entity entity = commandSourceStack.getEntityOrThrow();
        if (entity instanceof LivingEntity) {
            return ((LivingEntity)entity).getEquipment(equipmentSlot);
        } else {
            throw f_3076989.create(entity.getDisplayName());
        }
    }

    private static int m_7071537(CommandContext<CommandSourceStack> commandContext, BlockPos blockPos, ItemStack itemStack, C_3122043.C_8109109 c_8109109) throws CommandSyntaxException {
        CommandSourceStack commandSourceStack = commandContext.getSource();
        ServerWorld serverWorld = commandSourceStack.getWorld();
        BlockState blockState = serverWorld.getBlockState(blockPos);
        BlockEntity blockEntity = serverWorld.getBlockEntity(blockPos);
        LootContext.Builder builder = new LootContext.Builder(serverWorld)
            .setParameter(LootContextParameters.POSITION, blockPos)
            .setParameter(LootContextParameters.BLOCK_STATE, blockState)
            .setOptionalParameter(LootContextParameters.BLOCK_ENTITY, blockEntity)
            .setOptionalParameter(LootContextParameters.THIS_ENTITY, commandSourceStack.getEntity())
            .setParameter(LootContextParameters.TOOL, itemStack);
        List<ItemStack> list = blockState.getDropItems(builder);
        return c_8109109.accept(commandContext, list, i -> m_3681945(commandSourceStack, list, i, blockState.getBlock().getLootTable()));
    }

    private static int m_6243740(CommandContext<CommandSourceStack> commandContext, Entity entity, C_3122043.C_8109109 c_8109109) throws CommandSyntaxException {
        if (!(entity instanceof MobEntity)) {
            throw f_3308508.create(entity.getDisplayName());
        }

        Identifier identifier = ((MobEntity)entity).m_9102635();
        if (identifier == null) {
            throw f_3308508.create(entity.getDisplayName());
        }

        CommandSourceStack commandSourceStack = commandContext.getSource();
        LootContext.Builder builder = new LootContext.Builder(commandSourceStack.getWorld());
        Entity entity2 = commandSourceStack.getEntity();
        if (entity2 instanceof PlayerEntity) {
            builder.setParameter(LootContextParameters.LAST_DAMAGE_PLAYER, (PlayerEntity)entity2);
        }

        builder.setParameter(LootContextParameters.DAMAGE_SOURCE, DamageSource.MAGIC);
        builder.setOptionalParameter(LootContextParameters.DIRECT_KILLER_ENTITY, entity2);
        builder.setOptionalParameter(LootContextParameters.KILLER_ENTITY, entity2);
        builder.setParameter(LootContextParameters.THIS_ENTITY, entity);
        builder.setParameter(LootContextParameters.POSITION, new BlockPos(commandSourceStack.getPos()));
        LootTable lootTable = commandSourceStack.getServer().getLootTables().get(identifier);
        List<ItemStack> list = lootTable.m_1949459(builder.build(C_8477337.f_0647671));
        return c_8109109.accept(commandContext, list, i -> m_3681945(commandSourceStack, list, i, identifier));
    }

    private static int m_7542017(CommandContext<CommandSourceStack> commandContext, Identifier identifier, C_3122043.C_8109109 c_8109109) throws CommandSyntaxException {
        CommandSourceStack commandSourceStack = commandContext.getSource();
        LootContext.Builder builder = new LootContext.Builder(commandSourceStack.getWorld());
        Entity entity = commandSourceStack.getEntityOrThrow();
        builder.setParameter(LootContextParameters.THIS_ENTITY, entity);
        builder.setParameter(LootContextParameters.POSITION, new BlockPos(commandSourceStack.getPos()));
        return m_5874140(commandContext, identifier, builder.build(C_8477337.f_0810601), c_8109109);
    }

    private static int m_8285460(CommandContext<CommandSourceStack> commandContext, Identifier identifier, C_3122043.C_8109109 c_8109109) throws CommandSyntaxException {
        CommandSourceStack commandSourceStack = commandContext.getSource();
        LootContext.Builder builder = new LootContext.Builder(commandSourceStack.getWorld());
        builder.setParameter(LootContextParameters.POSITION, new BlockPos(commandSourceStack.getPos()));
        return m_5874140(commandContext, identifier, builder.build(C_8477337.f_7167505), c_8109109);
    }

    private static int m_6513185(
        CommandContext<CommandSourceStack> commandContext, Identifier identifier, BlockPos blockPos, ItemStack itemStack, C_3122043.C_8109109 c_8109109
    ) throws CommandSyntaxException {
        CommandSourceStack commandSourceStack = commandContext.getSource();
        LootContext lootContext = new LootContext.Builder(commandSourceStack.getWorld())
            .setParameter(LootContextParameters.POSITION, blockPos)
            .setParameter(LootContextParameters.TOOL, itemStack)
            .build(C_8477337.f_7143492);
        return m_5874140(commandContext, identifier, lootContext, c_8109109);
    }

    private static int m_5874140(
        CommandContext<CommandSourceStack> commandContext, Identifier identifier, LootContext lootContext, C_3122043.C_8109109 c_8109109
    ) throws CommandSyntaxException {
        CommandSourceStack commandSourceStack = commandContext.getSource();
        LootTable lootTable = commandSourceStack.getServer().getLootTables().get(identifier);
        List<ItemStack> list = lootTable.m_1949459(lootContext);
        return c_8109109.accept(commandContext, list, i -> m_6178821(commandSourceStack, list, i));
    }

    @FunctionalInterface
    interface C_5830651 {
        void accept(int i) throws CommandSyntaxException;
    }

    @FunctionalInterface
    interface C_6073811 {
        ArgumentBuilder<CommandSourceStack, ?> construct(ArgumentBuilder<CommandSourceStack, ?> argumentBuilder, C_3122043.C_8109109 c_8109109);
    }

    @FunctionalInterface
    interface C_8109109 {
        int accept(CommandContext<CommandSourceStack> commandContext, List<ItemStack> list, C_3122043.C_5830651 c_5830651) throws CommandSyntaxException;
    }
}

