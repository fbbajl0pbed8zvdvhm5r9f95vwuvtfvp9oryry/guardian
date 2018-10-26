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

public class C_95746321 {
    public static final SuggestionProvider<CommandSourceStack> f_98496691 = (commandContext, suggestionsBuilder) -> {
        LootTables lootTables = commandContext.getSource().getServer().getLootTables();
        return net.minecraft.command.SuggestionProvider.suggestResource(lootTables.m_96091622(), suggestionsBuilder);
    };
    private static final DynamicCommandExceptionType f_39765378 = new DynamicCommandExceptionType(
        object -> new TranslatableText("commands.drop.no_held_items", object)
    );
    private static final DynamicCommandExceptionType f_81229016 = new DynamicCommandExceptionType(
        object -> new TranslatableText("commands.drop.no_loot_table", object)
    );

    public static void m_00629845(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            m_40272326(
                CommandManager.literal("drop").requires(commandSourceStack -> commandSourceStack.hasPermissions(2)),
                (argumentBuilder, c_88495456) -> argumentBuilder.then(
                        CommandManager.literal("award")
                            .then(
                                CommandManager.argument("loot_table", IdentifierArgument.identifier())
                                    .suggests(f_98496691)
                                    .executes(commandContext -> m_84255760(commandContext, IdentifierArgument.getId(commandContext, "loot_table"), c_88495456))
                            )
                    )
                    .then(
                        CommandManager.literal("fish")
                            .then(
                                CommandManager.argument("loot_table", IdentifierArgument.identifier())
                                    .suggests(f_98496691)
                                    .then(
                                        CommandManager.argument("pos", BlockPosArgument.blockPos())
                                            .executes(
                                                commandContext -> m_81386021(
                                                    commandContext,
                                                    IdentifierArgument.getId(commandContext, "loot_table"),
                                                    BlockPosArgument.getLoadedBlockPos(commandContext, "pos"),
                                                    ItemStack.EMPTY,
                                                    c_88495456
                                                )
                                            )
                                            .then(
                                                CommandManager.argument("tool", ItemArgument.item())
                                                    .executes(
                                                        commandContext -> m_81386021(
                                                            commandContext,
                                                            IdentifierArgument.getId(commandContext, "loot_table"),
                                                            BlockPosArgument.getLoadedBlockPos(commandContext, "pos"),
                                                            ItemArgument.getItem(commandContext, "tool").createItem(1, false),
                                                            c_88495456
                                                        )
                                                    )
                                            )
                                            .then(
                                                CommandManager.literal("mainhand")
                                                    .executes(
                                                        commandContext -> m_81386021(
                                                            commandContext,
                                                            IdentifierArgument.getId(commandContext, "loot_table"),
                                                            BlockPosArgument.getLoadedBlockPos(commandContext, "pos"),
                                                            m_62456587(commandContext.getSource(), EquipmentSlot.MAIN_HAND),
                                                            c_88495456
                                                        )
                                                    )
                                            )
                                            .then(
                                                CommandManager.literal("offhand")
                                                    .executes(
                                                        commandContext -> m_81386021(
                                                            commandContext,
                                                            IdentifierArgument.getId(commandContext, "loot_table"),
                                                            BlockPosArgument.getLoadedBlockPos(commandContext, "pos"),
                                                            m_62456587(commandContext.getSource(), EquipmentSlot.OFF_HAND),
                                                            c_88495456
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
                                    .suggests(f_98496691)
                                    .executes(commandContext -> m_24509220(commandContext, IdentifierArgument.getId(commandContext, "loot_table"), c_88495456))
                            )
                    )
                    .then(
                        CommandManager.literal("kill")
                            .then(
                                CommandManager.argument("target", EntityArgument.entity())
                                    .executes(commandContext -> m_36810567(commandContext, EntityArgument.getEntity(commandContext, "target"), c_88495456))
                            )
                    )
                    .then(
                        CommandManager.literal("mine")
                            .then(
                                CommandManager.argument("pos", BlockPosArgument.blockPos())
                                    .executes(
                                        commandContext -> m_39652169(
                                            commandContext, BlockPosArgument.getLoadedBlockPos(commandContext, "pos"), ItemStack.EMPTY, c_88495456
                                        )
                                    )
                                    .then(
                                        CommandManager.argument("tool", ItemArgument.item())
                                            .executes(
                                                commandContext -> m_39652169(
                                                    commandContext,
                                                    BlockPosArgument.getLoadedBlockPos(commandContext, "pos"),
                                                    ItemArgument.getItem(commandContext, "tool").createItem(1, false),
                                                    c_88495456
                                                )
                                            )
                                    )
                                    .then(
                                        CommandManager.literal("mainhand")
                                            .executes(
                                                commandContext -> m_39652169(
                                                    commandContext,
                                                    BlockPosArgument.getLoadedBlockPos(commandContext, "pos"),
                                                    m_62456587(commandContext.getSource(), EquipmentSlot.MAIN_HAND),
                                                    c_88495456
                                                )
                                            )
                                    )
                                    .then(
                                        CommandManager.literal("offhand")
                                            .executes(
                                                commandContext -> m_39652169(
                                                    commandContext,
                                                    BlockPosArgument.getLoadedBlockPos(commandContext, "pos"),
                                                    m_62456587(commandContext.getSource(), EquipmentSlot.OFF_HAND),
                                                    c_88495456
                                                )
                                            )
                                    )
                            )
                    )
            )
        );
    }

    private static <T extends ArgumentBuilder<CommandSourceStack, T>> T m_40272326(T argumentBuilder, C_95746321.C_14948919 c_14948919) {
        return argumentBuilder.then(
                CommandManager.literal("player")
                    .then(
                        c_14948919.m_70857479(
                            CommandManager.argument("players", EntityArgument.players()),
                            (commandContext, list, c_91626683) -> m_06182004(EntityArgument.getPlayers(commandContext, "players"), list, c_91626683)
                        )
                    )
            )
            .then(
                CommandManager.literal("entity")
                    .then(
                        CommandManager.argument("entities", EntityArgument.entities())
                            .then(
                                c_14948919.m_70857479(
                                        CommandManager.argument("slot", SlotArgument.slot()),
                                        (commandContext, list, c_91626683) -> m_65000172(
                                            EntityArgument.getEntities(commandContext, "entities"),
                                            SlotArgument.getSlot(commandContext, "slot"),
                                            -1,
                                            list,
                                            c_91626683
                                        )
                                    )
                                    .then(
                                        c_14948919.m_70857479(
                                            CommandManager.argument("count", IntegerArgumentType.integer(0)),
                                            (commandContext, list, c_91626683) -> m_65000172(
                                                EntityArgument.getEntities(commandContext, "entities"),
                                                SlotArgument.getSlot(commandContext, "slot"),
                                                IntegerArgumentType.getInteger(commandContext, "count"),
                                                list,
                                                c_91626683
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
                                c_14948919.m_70857479(
                                    CommandManager.literal("distribute"),
                                    (commandContext, list, c_91626683) -> m_03279326(
                                        (CommandSourceStack)commandContext.getSource(),
                                        BlockPosArgument.getLoadedBlockPos(commandContext, "targetPos"),
                                        list,
                                        c_91626683
                                    )
                                )
                            )
                            .then(
                                CommandManager.literal("insert")
                                    .then(
                                        c_14948919.m_70857479(
                                                CommandManager.argument("slot", SlotArgument.slot()),
                                                (commandContext, list, c_91626683) -> m_90697824(
                                                    (CommandSourceStack)commandContext.getSource(),
                                                    BlockPosArgument.getLoadedBlockPos(commandContext, "targetPos"),
                                                    SlotArgument.getSlot(commandContext, "slot"),
                                                    -1,
                                                    false,
                                                    list,
                                                    c_91626683
                                                )
                                            )
                                            .then(
                                                c_14948919.m_70857479(
                                                    CommandManager.literal("replace"),
                                                    (commandContext, list, c_91626683) -> m_90697824(
                                                        (CommandSourceStack)commandContext.getSource(),
                                                        BlockPosArgument.getLoadedBlockPos(commandContext, "targetPos"),
                                                        IntegerArgumentType.getInteger(commandContext, "slot"),
                                                        -1,
                                                        true,
                                                        list,
                                                        c_91626683
                                                    )
                                                )
                                            )
                                            .then(
                                                c_14948919.m_70857479(
                                                        CommandManager.argument("count", IntegerArgumentType.integer(0)),
                                                        (commandContext, list, c_91626683) -> m_90697824(
                                                            (CommandSourceStack)commandContext.getSource(),
                                                            BlockPosArgument.getLoadedBlockPos(commandContext, "targetPos"),
                                                            IntegerArgumentType.getInteger(commandContext, "slot"),
                                                            IntegerArgumentType.getInteger(commandContext, "count"),
                                                            false,
                                                            list,
                                                            c_91626683
                                                        )
                                                    )
                                                    .then(
                                                        c_14948919.m_70857479(
                                                            CommandManager.literal("replace"),
                                                            (commandContext, list, c_91626683) -> m_90697824(
                                                                (CommandSourceStack)commandContext.getSource(),
                                                                BlockPosArgument.getLoadedBlockPos(commandContext, "targetPos"),
                                                                IntegerArgumentType.getInteger(commandContext, "slot"),
                                                                IntegerArgumentType.getInteger(commandContext, "count"),
                                                                true,
                                                                list,
                                                                c_91626683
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
                        c_14948919.m_70857479(
                            CommandManager.argument("targetPos", Vec3dArgument.vec3d()),
                            (commandContext, list, c_91626683) -> m_59864698(
                                (CommandSourceStack)commandContext.getSource(), Vec3dArgument.getVec3d(commandContext, "targetPos"), list, c_91626683
                            )
                        )
                    )
            );
    }

    private static Inventory m_19544239(CommandSourceStack commandSourceStack, BlockPos blockPos) throws CommandSyntaxException {
        BlockEntity blockEntity = commandSourceStack.getWorld().getBlockEntity(blockPos);
        if (!(blockEntity instanceof Inventory)) {
            throw ReplaceItemCommand.BLOCK_IS_NOT_INVENTORY_EXCEPTION.create();
        } else {
            return (Inventory)blockEntity;
        }
    }

    private static int m_03279326(CommandSourceStack commandSourceStack, BlockPos blockPos, List<ItemStack> list, C_95746321.C_91626683 c_91626683) throws CommandSyntaxException {
        Inventory inventory = m_19544239(commandSourceStack, blockPos);
        int i = 0;

        for (ItemStack itemStack : list) {
            if (m_90113946(inventory, itemStack.copy())) {
                inventory.markDirty();
                i++;
            }
        }

        c_91626683.m_68944285(i);
        return i;
    }

    private static boolean m_90113946(Inventory inventory, ItemStack itemStack) {
        boolean bl = false;

        for (int i = 0; i < inventory.getSize() && !itemStack.isEmpty(); i++) {
            ItemStack itemStack2 = inventory.getItem(i);
            if (inventory.isItemAllowed(i, itemStack)) {
                if (itemStack2.isEmpty()) {
                    inventory.setItem(i, itemStack);
                    bl = true;
                    break;
                }

                if (m_00223927(itemStack2, itemStack)) {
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

    private static int m_90697824(
        CommandSourceStack commandSourceStack, BlockPos blockPos, int i, int j, boolean bl, List<ItemStack> list, C_95746321.C_91626683 c_91626683
    ) throws CommandSyntaxException {
        int k = 0;
        Inventory inventory = m_19544239(commandSourceStack, blockPos);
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
                    } else if (m_00223927(itemStack2, itemStack)) {
                        int o = itemStack2.getMaxSize() - itemStack2.getSize();
                        int p = Math.min(itemStack.getSize(), o);
                        itemStack2.increase(p);
                        k++;
                    }
                }
            }

            c_91626683.m_68944285(k);
            return k;
        } else {
            throw ReplaceItemCommand.SLOT_IS_NOT_APPLICABLE_EXCEPTION.create(i);
        }
    }

    private static boolean m_00223927(ItemStack itemStack, ItemStack itemStack2) {
        return itemStack.getItem() == itemStack2.getItem()
            && itemStack.getDamage() == itemStack2.getDamage()
            && itemStack.getSize() <= itemStack.getMaxSize()
            && Objects.equals(itemStack.getNbt(), itemStack2.getNbt());
    }

    private static int m_06182004(Collection<ServerPlayerEntity> collection, List<ItemStack> list, C_95746321.C_91626683 c_91626683) throws CommandSyntaxException {
        int i = 0;

        for (ItemStack itemStack : list) {
            for (ServerPlayerEntity serverPlayerEntity : collection) {
                if (serverPlayerEntity.inventory.addItem(itemStack.copy())) {
                    i++;
                }
            }
        }

        c_91626683.m_68944285(i);
        return i;
    }

    private static int m_65000172(Collection<? extends Entity> collection, int i, int j, List<ItemStack> list, C_95746321.C_91626683 c_91626683) throws CommandSyntaxException {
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

        c_91626683.m_68944285(k);
        return k;
    }

    private static int m_59864698(CommandSourceStack commandSourceStack, Vec3d vec3d, List<ItemStack> list, C_95746321.C_91626683 c_91626683) throws CommandSyntaxException {
        ServerWorld serverWorld = commandSourceStack.getWorld();
        list.forEach(itemStack -> {
            ItemEntity itemEntity = new ItemEntity(serverWorld, vec3d.x, vec3d.y, vec3d.z, itemStack.copy());
            itemEntity.setDefaultPickUpDelay();
            serverWorld.addEntity(itemEntity);
        });
        int i = list.size();
        c_91626683.m_68944285(i);
        return i;
    }

    private static void m_50660497(CommandSourceStack commandSourceStack, List<ItemStack> list, int i) {
        if (i == 1) {
            ItemStack itemStack = list.get(0);
            commandSourceStack.sendSuccess(new TranslatableText("commands.drop.success.single", itemStack.getSize(), itemStack.getDisplayName()), false);
        } else {
            commandSourceStack.sendSuccess(new TranslatableText("commands.drop.success.multiple", i), false);
        }
    }

    private static void m_73295430(CommandSourceStack commandSourceStack, List<ItemStack> list, int i, Identifier identifier) {
        if (i == 1) {
            ItemStack itemStack = list.isEmpty() ? ItemStack.EMPTY : list.get(0);
            commandSourceStack.sendSuccess(
                new TranslatableText("commands.drop.success.single_with_table", itemStack.getSize(), itemStack.getDisplayName(), identifier), false
            );
        } else {
            commandSourceStack.sendSuccess(new TranslatableText("commands.drop.success.multiple_with_table", i, identifier), false);
        }
    }

    private static ItemStack m_62456587(CommandSourceStack commandSourceStack, EquipmentSlot equipmentSlot) throws CommandSyntaxException {
        Entity entity = commandSourceStack.getEntityOrThrow();
        if (entity instanceof LivingEntity) {
            return ((LivingEntity)entity).getEquipment(equipmentSlot);
        } else {
            throw f_39765378.create(entity.getDisplayName());
        }
    }

    private static int m_39652169(CommandContext<CommandSourceStack> commandContext, BlockPos blockPos, ItemStack itemStack, C_95746321.C_88495456 c_88495456) throws CommandSyntaxException {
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
        return c_88495456.m_66782540(commandContext, list, i -> m_73295430(commandSourceStack, list, i, blockState.getBlock().getLootTable()));
    }

    private static int m_36810567(CommandContext<CommandSourceStack> commandContext, Entity entity, C_95746321.C_88495456 c_88495456) throws CommandSyntaxException {
        if (!(entity instanceof MobEntity)) {
            throw f_81229016.create(entity.getDisplayName());
        }

        Identifier identifier = ((MobEntity)entity).m_74652536();
        if (identifier == null) {
            throw f_81229016.create(entity.getDisplayName());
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
        List<ItemStack> list = lootTable.m_91464349(builder.build(C_70034155.f_42410675));
        return c_88495456.m_66782540(commandContext, list, i -> m_73295430(commandSourceStack, list, i, identifier));
    }

    private static int m_84255760(CommandContext<CommandSourceStack> commandContext, Identifier identifier, C_95746321.C_88495456 c_88495456) throws CommandSyntaxException {
        CommandSourceStack commandSourceStack = commandContext.getSource();
        LootContext.Builder builder = new LootContext.Builder(commandSourceStack.getWorld());
        Entity entity = commandSourceStack.getEntityOrThrow();
        builder.setParameter(LootContextParameters.THIS_ENTITY, entity);
        builder.setParameter(LootContextParameters.POSITION, new BlockPos(commandSourceStack.getPos()));
        return m_29068391(commandContext, identifier, builder.build(C_70034155.f_14411575), c_88495456);
    }

    private static int m_24509220(CommandContext<CommandSourceStack> commandContext, Identifier identifier, C_95746321.C_88495456 c_88495456) throws CommandSyntaxException {
        CommandSourceStack commandSourceStack = commandContext.getSource();
        LootContext.Builder builder = new LootContext.Builder(commandSourceStack.getWorld());
        builder.setParameter(LootContextParameters.POSITION, new BlockPos(commandSourceStack.getPos()));
        return m_29068391(commandContext, identifier, builder.build(C_70034155.f_44304498), c_88495456);
    }

    private static int m_81386021(
        CommandContext<CommandSourceStack> commandContext, Identifier identifier, BlockPos blockPos, ItemStack itemStack, C_95746321.C_88495456 c_88495456
    ) throws CommandSyntaxException {
        CommandSourceStack commandSourceStack = commandContext.getSource();
        LootContext lootContext = new LootContext.Builder(commandSourceStack.getWorld())
            .setParameter(LootContextParameters.POSITION, blockPos)
            .setParameter(LootContextParameters.TOOL, itemStack)
            .build(C_70034155.f_13568358);
        return m_29068391(commandContext, identifier, lootContext, c_88495456);
    }

    private static int m_29068391(
        CommandContext<CommandSourceStack> commandContext, Identifier identifier, LootContext lootContext, C_95746321.C_88495456 c_88495456
    ) throws CommandSyntaxException {
        CommandSourceStack commandSourceStack = commandContext.getSource();
        LootTable lootTable = commandSourceStack.getServer().getLootTables().get(identifier);
        List<ItemStack> list = lootTable.m_91464349(lootContext);
        return c_88495456.m_66782540(commandContext, list, i -> m_50660497(commandSourceStack, list, i));
    }

    @FunctionalInterface
    interface C_14948919 {
        ArgumentBuilder<CommandSourceStack, ?> m_70857479(ArgumentBuilder<CommandSourceStack, ?> argumentBuilder, C_95746321.C_88495456 c_88495456);
    }

    @FunctionalInterface
    interface C_88495456 {
        int m_66782540(CommandContext<CommandSourceStack> commandContext, List<ItemStack> list, C_95746321.C_91626683 c_91626683) throws CommandSyntaxException;
    }

    @FunctionalInterface
    interface C_91626683 {
        void m_68944285(int i) throws CommandSyntaxException;
    }
}

