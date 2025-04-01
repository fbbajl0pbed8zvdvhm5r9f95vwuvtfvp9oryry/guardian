package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.commands.arguments.coordinates.LocalCoordinates;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.RoomerinoComponentino;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StructureBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.state.properties.StructureMode;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public class RoomCommand {
    public static final LocalCoordinates LAZY_DEV_TARGET = new LocalCoordinates(0.0, 0.0, 6.0);
    private static final SuggestionProvider<CommandSourceStack> SUGGEST_PACK_TEMPLATES = sluggestion(StructureTemplateManager.SourceType.PACK);
    private static final SuggestionProvider<CommandSourceStack> SUGGEST_WORLD_TEMPLATES = sluggestion(StructureTemplateManager.SourceType.WORLD);

    private static SuggestionProvider<CommandSourceStack> sluggestion(StructureTemplateManager.SourceType sourceType) {
        return (commandContext, suggestionsBuilder) -> {
            StructureTemplateManager structureTemplateManager = commandContext.getSource().getLevel().getStructureManager();
            return SharedSuggestionProvider.suggestResource(
                structureTemplateManager.listTemplates(sourceType)
                    .filter(resourceLocation -> resourceLocation.getPath().startsWith("hub/room/"))
                    .map(RoomerinoComponentino::structureToId),
                suggestionsBuilder
            );
        };
    }

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            Commands.literal("room")
                .then(
                    Commands.literal("start")
                        .then(
                            Commands.argument("structure", ResourceLocationArgument.id())
                                .then(
                                    Commands.argument("xSize", IntegerArgumentType.integer(1))
                                        .then(
                                            Commands.argument("zSize", IntegerArgumentType.integer(1))
                                                .then(
                                                    Commands.argument("ySize", IntegerArgumentType.integer(1))
                                                        .executes(
                                                            commandContext -> createTemplate(
                                                                commandContext.getSource(),
                                                                ResourceLocationArgument.getId(commandContext, "structure"),
                                                                IntegerArgumentType.getInteger(commandContext, "xSize"),
                                                                IntegerArgumentType.getInteger(commandContext, "zSize"),
                                                                IntegerArgumentType.getInteger(commandContext, "ySize")
                                                            )
                                                        )
                                                )
                                        )
                                )
                        )
                )
                .then(
                    Commands.literal("save")
                        .then(
                            Commands.argument("structure", ResourceLocationArgument.id())
                                .suggests(SUGGEST_WORLD_TEMPLATES)
                                .executes(commandContext -> save(commandContext.getSource(), ResourceLocationArgument.getId(commandContext, "structure")))
                        )
                )
                .then(
                    Commands.literal("key")
                        .then(
                            Commands.argument("structure", ResourceLocationArgument.id())
                                .suggests(SUGGEST_PACK_TEMPLATES)
                                .executes(commandContext -> giveKey(commandContext.getSource(), ResourceLocationArgument.getId(commandContext, "structure")))
                        )
                )
        );
    }

    private static int createTemplate(CommandSourceStack commandSourceStack, ResourceLocation resourceLocation, int i, int j, int k) {
        BlockPos blockPos = LAZY_DEV_TARGET.getBlockPos(commandSourceStack);
        ServerLevel serverLevel = commandSourceStack.getLevel();

        for (int l = 0; l < i; l++) {
            for (int m = 0; m < k; m++) {
                for (int n = 0; n < j; n++) {
                    if (l == 0 || l == i - 1 || n == 0 || n == j - 1 || m == 0) {
                        serverLevel.setBlock(blockPos.offset(l, m, n), Blocks.BEDROCK.defaultBlockState(), 3);
                    }
                }
            }
        }

        BlockPos blockPos2 = blockPos.below();
        serverLevel.setBlock(blockPos2, Blocks.STRUCTURE_BLOCK.defaultBlockState().setValue(StructureBlock.MODE, StructureMode.SAVE), 3);
        Optional<StructureBlockEntity> optional = serverLevel.getBlockEntity(blockPos2, BlockEntityType.STRUCTURE_BLOCK);
        optional.ifPresent(structureBlockEntity -> {
            structureBlockEntity.setStructureName(RoomerinoComponentino.idToStructure(resourceLocation));
            structureBlockEntity.setIgnoreEntities(false);
            structureBlockEntity.setStructureSize(new Vec3i(i, k, j));
        });
        String string = "/room save " + resourceLocation;
        commandSourceStack.sendSuccess(
            () -> Component.literal("When done, save structure in structure block below and type ")
                .append(Component.literal(string).withStyle(ChatFormatting.GRAY))
                .append(" or click ")
                .append(
                    Component.literal("here")
                        .withStyle(style -> style.withColor(ChatFormatting.GRAY).withUnderlined(true).withClickEvent(new ClickEvent.SuggestCommand(string)))
                ),
            true
        );
        return i * k * j;
    }

    private static int save(CommandSourceStack commandSourceStack, ResourceLocation resourceLocation) {
        ResourceLocation resourceLocation2 = RoomerinoComponentino.idToStructure(resourceLocation);
        commandSourceStack.getLevel().theGame().getStructureManager().copyToFinal(commandSourceStack, resourceLocation2);
        giveKey(commandSourceStack, resourceLocation);
        return 1;
    }

    private static int giveKey(CommandSourceStack commandSourceStack, ResourceLocation resourceLocation) {
        ServerPlayer serverPlayer = commandSourceStack.getPlayer();
        if (serverPlayer != null) {
            ItemStack itemStack = new ItemStack(Items.SHIMMERING_KEY);
            itemStack.set(DataComponents.ROOM, new RoomerinoComponentino(resourceLocation));
            serverPlayer.getInventory().add(itemStack);
        }

        commandSourceStack.sendSuccess(() -> Component.literal("\ud83d\udd11 ").append(Component.translatable(resourceLocation.toLanguageKey("room"))), false);
        return 1;
    }
}

