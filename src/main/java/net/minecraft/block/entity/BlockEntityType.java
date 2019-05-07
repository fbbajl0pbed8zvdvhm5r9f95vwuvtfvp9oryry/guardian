package net.minecraft.block.entity;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.types.Type;
import java.util.Set;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.datafixer.TypeReferences;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_79922544;
import net.minecraft.util.datafix.DataFixes;
import net.minecraft.util.registry.Registry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class BlockEntityType<T extends BlockEntity> {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final BlockEntityType<C_79922544> FURNACE = register("furnace", BlockEntityType.Builder.m_33563020(C_79922544::new, Blocks.FURNACE));
    public static final BlockEntityType<ChestBlockEntity> CHEST = register("chest", BlockEntityType.Builder.m_33563020(ChestBlockEntity::new, Blocks.CHEST));
    public static final BlockEntityType<TrappedChestBlockEntity> TRAPPED_CHEST = register(
        "trapped_chest", BlockEntityType.Builder.m_33563020(TrappedChestBlockEntity::new, Blocks.TRAPPED_CHEST)
    );
    public static final BlockEntityType<EnderChestBlockEntity> ENDER_CHEST = register(
        "ender_chest", BlockEntityType.Builder.m_33563020(EnderChestBlockEntity::new, Blocks.ENDER_CHEST)
    );
    public static final BlockEntityType<JukeboxBlockEntity> JUKEBOX = register(
        "jukebox", BlockEntityType.Builder.m_33563020(JukeboxBlockEntity::new, Blocks.JUKEBOX)
    );
    public static final BlockEntityType<DispenserBlockEntity> DISPENSER = register(
        "dispenser", BlockEntityType.Builder.m_33563020(DispenserBlockEntity::new, Blocks.DISPENSER)
    );
    public static final BlockEntityType<DropperBlockEntity> DROPPER = register(
        "dropper", BlockEntityType.Builder.m_33563020(DropperBlockEntity::new, Blocks.DROPPER)
    );
    public static final BlockEntityType<SignBlockEntity> SIGN = register(
        "sign",
        BlockEntityType.Builder.m_33563020(
            SignBlockEntity::new,
            Blocks.OAK_STANDING_SIGN,
            Blocks.SPRUCE_STANDING_SIGN,
            Blocks.BIRCH_STANDING_SIGN,
            Blocks.ACACIA_STANDING_SIGN,
            Blocks.JUNGLE_STANDING_SIGN,
            Blocks.DARK_OAK_STANDING_SIGN,
            Blocks.OAK_WALL_SIGN,
            Blocks.SPRUCE_WALL_SIGN,
            Blocks.BIRCH_WALL_SIGN,
            Blocks.ACACIA_WALL_SIGN,
            Blocks.JUNGLE_WALL_SIGN,
            Blocks.DARK_OAK_WALL_SIGN
        )
    );
    public static final BlockEntityType<MobSpawnerBlockEntity> MOB_SPAWNER = register(
        "mob_spawner", BlockEntityType.Builder.m_33563020(MobSpawnerBlockEntity::new, Blocks.MOB_SPAWNER)
    );
    public static final BlockEntityType<MovingBlockEntity> PISTON = register(
        "piston", BlockEntityType.Builder.m_33563020(MovingBlockEntity::new, Blocks.MOVING_BLOCK)
    );
    public static final BlockEntityType<BrewingStandBlockEntity> BREWING_STAND = register(
        "brewing_stand", BlockEntityType.Builder.m_33563020(BrewingStandBlockEntity::new, Blocks.BREWING_STAND)
    );
    public static final BlockEntityType<EnchantingTableBlockEntity> ENCHANTING_TABLE = register(
        "enchanting_table", BlockEntityType.Builder.m_33563020(EnchantingTableBlockEntity::new, Blocks.ENCHANTING_TABLE)
    );
    public static final BlockEntityType<EndPortalBlockEntity> END_PORTAL = register(
        "end_portal", BlockEntityType.Builder.m_33563020(EndPortalBlockEntity::new, Blocks.END_PORTAL)
    );
    public static final BlockEntityType<BeaconBlockEntity> BEACON = register(
        "beacon", BlockEntityType.Builder.m_33563020(BeaconBlockEntity::new, Blocks.BEACON)
    );
    public static final BlockEntityType<SkullBlockEntity> SKULL = register(
        "skull",
        BlockEntityType.Builder.m_33563020(
            SkullBlockEntity::new,
            Blocks.SKELETON_SKULL,
            Blocks.SKELETON_WALL_SKULL,
            Blocks.CREEPER_HEAD,
            Blocks.CREEPER_WALL_HEAD,
            Blocks.DRAGON_HEAD,
            Blocks.DRAGON_WALL_HEAD,
            Blocks.ZOMBIE_HEAD,
            Blocks.ZOMBIE_WALL_HEAD,
            Blocks.WITHER_SKELETON_SKULL,
            Blocks.WITHER_SKELETON_WALL_SKULL,
            Blocks.PLAYER_HEAD,
            Blocks.PLAYER_WALL_HEAD
        )
    );
    public static final BlockEntityType<DaylightDetectorBlockEntity> DAYLIGHT_DETECTOR = register(
        "daylight_detector", BlockEntityType.Builder.m_33563020(DaylightDetectorBlockEntity::new, Blocks.DAYLIGHT_DETECTOR)
    );
    public static final BlockEntityType<HopperBlockEntity> HOPPER = register(
        "hopper", BlockEntityType.Builder.m_33563020(HopperBlockEntity::new, Blocks.HOPPER)
    );
    public static final BlockEntityType<ComparatorBlockEntity> COMPARATOR = register(
        "comparator", BlockEntityType.Builder.m_33563020(ComparatorBlockEntity::new, Blocks.COMPARATOR)
    );
    public static final BlockEntityType<BannerBlockEntity> BANNER = register(
        "banner",
        BlockEntityType.Builder.m_33563020(
            BannerBlockEntity::new,
            Blocks.WHITE_BANNER,
            Blocks.ORANGE_BANNER,
            Blocks.MAGENTA_BANNER,
            Blocks.LIGHT_BLUE_BANNER,
            Blocks.YELLOW_BANNER,
            Blocks.LIME_BANNER,
            Blocks.PINK_BANNER,
            Blocks.GRAY_BANNER,
            Blocks.LIGHT_GRAY_BANNER,
            Blocks.CYAN_BANNER,
            Blocks.PURPLE_BANNER,
            Blocks.BLUE_BANNER,
            Blocks.BROWN_BANNER,
            Blocks.GREEN_BANNER,
            Blocks.RED_BANNER,
            Blocks.BLACK_BANNER,
            Blocks.WHITE_WALL_BANNER,
            Blocks.ORANGE_WALL_BANNER,
            Blocks.MAGENTA_WALL_BANNER,
            Blocks.LIGHT_BLUE_WALL_BANNER,
            Blocks.YELLOW_WALL_BANNER,
            Blocks.LIME_WALL_BANNER,
            Blocks.PINK_WALL_BANNER,
            Blocks.GRAY_WALL_BANNER,
            Blocks.LIGHT_GRAY_WALL_BANNER,
            Blocks.CYAN_WALL_BANNER,
            Blocks.PURPLE_WALL_BANNER,
            Blocks.BLUE_WALL_BANNER,
            Blocks.BROWN_WALL_BANNER,
            Blocks.GREEN_WALL_BANNER,
            Blocks.RED_WALL_BANNER,
            Blocks.BLACK_WALL_BANNER
        )
    );
    public static final BlockEntityType<StructureBlockEntity> STRUCTURE_BLOCK = register(
        "structure_block", BlockEntityType.Builder.m_33563020(StructureBlockEntity::new, Blocks.STRUCTURE_BLOCK)
    );
    public static final BlockEntityType<EndGatewayBlockEntity> END_GATEWAY = register(
        "end_gateway", BlockEntityType.Builder.m_33563020(EndGatewayBlockEntity::new, Blocks.END_GATEWAY)
    );
    public static final BlockEntityType<CommandBlockBlockEntity> COMMAND_BLOCK = register(
        "command_block",
        BlockEntityType.Builder.m_33563020(CommandBlockBlockEntity::new, Blocks.COMMAND_BLOCK, Blocks.CHAIN_COMMAND_BLOCK, Blocks.REPEATING_COMMAND_BLOCK)
    );
    public static final BlockEntityType<ShulkerBoxBlockEntity> SHULKER_BOX = register(
        "shulker_box",
        BlockEntityType.Builder.m_33563020(
            ShulkerBoxBlockEntity::new,
            Blocks.SHULKER_BOX,
            Blocks.BLACK_SHULKER_BOX,
            Blocks.BLUE_SHULKER_BOX,
            Blocks.BROWN_SHULKER_BOX,
            Blocks.CYAN_SHULKER_BOX,
            Blocks.GRAY_SHULKER_BOX,
            Blocks.GREEN_SHULKER_BOX,
            Blocks.LIGHT_BLUE_SHULKER_BOX,
            Blocks.SILVER_SHULKER_BOX,
            Blocks.LIME_SHULKER_BOX,
            Blocks.MAGENTA_SHULKER_BOX,
            Blocks.ORANGE_SHULKER_BOX,
            Blocks.PINK_SHULKER_BOX,
            Blocks.PURPLE_SHULKER_BOX,
            Blocks.RED_SHULKER_BOX,
            Blocks.WHITE_SHULKER_BOX,
            Blocks.YELLOW_SHULKER_BOX
        )
    );
    public static final BlockEntityType<BedBlockEntity> BED = register(
        "bed",
        BlockEntityType.Builder.m_33563020(
            BedBlockEntity::new,
            Blocks.RED_BED,
            Blocks.BLACK_BED,
            Blocks.BLUE_BED,
            Blocks.BROWN_BED,
            Blocks.CYAN_BED,
            Blocks.GRAY_BED,
            Blocks.GREEN_BED,
            Blocks.LIGHT_BLUE_BED,
            Blocks.LIGHT_GRAY_BED,
            Blocks.LIME_BED,
            Blocks.MAGENTA_BED,
            Blocks.ORANGE_BED,
            Blocks.PINK_BED,
            Blocks.PURPLE_BED,
            Blocks.WHITE_BED,
            Blocks.YELLOW_BED
        )
    );
    public static final BlockEntityType<ConduitBlockEntity> CONDUIT = register(
        "conduit", BlockEntityType.Builder.m_33563020(ConduitBlockEntity::new, Blocks.CONDUIT)
    );
    public static final BlockEntityType<BarrelBlockEntity> BARREL = register(
        "barrel", BlockEntityType.Builder.m_33563020(BarrelBlockEntity::new, Blocks.BARREL)
    );
    public static final BlockEntityType<SmokerBlockEntity> SMOKER = register(
        "smoker", BlockEntityType.Builder.m_33563020(SmokerBlockEntity::new, Blocks.SMOKER)
    );
    public static final BlockEntityType<BlastFurnaceBlockEntity> BLAST_FURNACE = register(
        "blast_furnace", BlockEntityType.Builder.m_33563020(BlastFurnaceBlockEntity::new, Blocks.BLAST_FURNACE)
    );
    public static final BlockEntityType<LecternBlockEntity> LECTERN = register(
        "lectern", BlockEntityType.Builder.m_33563020(LecternBlockEntity::new, Blocks.LECTERN)
    );
    public static final BlockEntityType<BellBlockEntity> BELL = register("bell", BlockEntityType.Builder.m_33563020(BellBlockEntity::new, Blocks.BELL));
    public static final BlockEntityType<JigsawBlockEntity> JIGSAW = register(
        "jigsaw", BlockEntityType.Builder.m_33563020(JigsawBlockEntity::new, Blocks.JIGSAW)
    );
    public static final BlockEntityType<CampfireBlockEntity> CAMPFIRE = register(
        "campfire", BlockEntityType.Builder.m_33563020(CampfireBlockEntity::new, Blocks.CAMPFIRE)
    );
    private final Supplier<? extends T> factory;
    private final Set<Block> f_11977594;
    private final Type<?> type;

    @Nullable
    public static Identifier getKey(BlockEntityType<?> blockEntityType) {
        return Registry.BLOCK_ENTITY_TYPE.getKey(blockEntityType);
    }

    private static <T extends BlockEntity> BlockEntityType<T> register(String string, BlockEntityType.Builder<T> builder) {
        Type<?> type = null;

        try {
            type = DataFixes.getDataFixer()
                .getSchema(DataFixUtils.makeKey(SharedConstants.m_66841122().getWorldVersion()))
                .getChoiceType(TypeReferences.BLOCK_ENTITY, string);
        } catch (IllegalStateException illegalStateException) {
            if (SharedConstants.isDevelopment) {
                throw illegalStateException;
            }

            LOGGER.warn("No data fixer registered for block entity {}", string);
        }

        if (builder.f_65134954.isEmpty()) {
            LOGGER.warn("Block entity type {} requires at least one valid block to be defined!", string);
        }

        return Registry.register(Registry.BLOCK_ENTITY_TYPE, string, builder.build(type));
    }

    public BlockEntityType(Supplier<? extends T> supplier, Set<Block> set, Type<?> type) {
        this.factory = supplier;
        this.f_11977594 = set;
        this.type = type;
    }

    @Nullable
    public T create() {
        return (T)this.factory.get();
    }

    public boolean m_03153006(Block block) {
        return this.f_11977594.contains(block);
    }

    public static final class Builder<T extends BlockEntity> {
        private final Supplier<? extends T> factory;
        private final Set<Block> f_65134954;

        private Builder(Supplier<? extends T> supplier, Set<Block> set) {
            this.factory = supplier;
            this.f_65134954 = set;
        }

        public static <T extends BlockEntity> BlockEntityType.Builder<T> m_33563020(Supplier<? extends T> supplier, Block... blocks) {
            return new BlockEntityType.Builder<>(supplier, ImmutableSet.copyOf(blocks));
        }

        public BlockEntityType<T> build(Type<?> type) {
            return new BlockEntityType<>(this.factory, this.f_65134954, type);
        }
    }
}

