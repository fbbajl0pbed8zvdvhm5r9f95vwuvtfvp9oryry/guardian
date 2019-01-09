package net.minecraft.block.entity;

import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.types.Type;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.datafixer.TypeReferences;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_79922544;
import net.minecraft.util.datafix.DataFixes;
import net.minecraft.util.registry.Registry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class BlockEntityType<T extends BlockEntity> {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final BlockEntityType<C_79922544> FURNACE = register("furnace", BlockEntityType.Builder.of(C_79922544::new));
    public static final BlockEntityType<ChestBlockEntity> CHEST = register("chest", BlockEntityType.Builder.of(ChestBlockEntity::new));
    public static final BlockEntityType<TrappedChestBlockEntity> TRAPPED_CHEST = register(
        "trapped_chest", BlockEntityType.Builder.of(TrappedChestBlockEntity::new)
    );
    public static final BlockEntityType<EnderChestBlockEntity> ENDER_CHEST = register("ender_chest", BlockEntityType.Builder.of(EnderChestBlockEntity::new));
    public static final BlockEntityType<JukeboxBlockEntity> JUKEBOX = register("jukebox", BlockEntityType.Builder.of(JukeboxBlockEntity::new));
    public static final BlockEntityType<DispenserBlockEntity> DISPENSER = register("dispenser", BlockEntityType.Builder.of(DispenserBlockEntity::new));
    public static final BlockEntityType<DropperBlockEntity> DROPPER = register("dropper", BlockEntityType.Builder.of(DropperBlockEntity::new));
    public static final BlockEntityType<SignBlockEntity> SIGN = register("sign", BlockEntityType.Builder.of(SignBlockEntity::new));
    public static final BlockEntityType<MobSpawnerBlockEntity> MOB_SPAWNER = register("mob_spawner", BlockEntityType.Builder.of(MobSpawnerBlockEntity::new));
    public static final BlockEntityType<MovingBlockEntity> PISTON = register("piston", BlockEntityType.Builder.of(MovingBlockEntity::new));
    public static final BlockEntityType<BrewingStandBlockEntity> BREWING_STAND = register(
        "brewing_stand", BlockEntityType.Builder.of(BrewingStandBlockEntity::new)
    );
    public static final BlockEntityType<EnchantingTableBlockEntity> ENCHANTING_TABLE = register(
        "enchanting_table", BlockEntityType.Builder.of(EnchantingTableBlockEntity::new)
    );
    public static final BlockEntityType<EndPortalBlockEntity> END_PORTAL = register("end_portal", BlockEntityType.Builder.of(EndPortalBlockEntity::new));
    public static final BlockEntityType<BeaconBlockEntity> BEACON = register("beacon", BlockEntityType.Builder.of(BeaconBlockEntity::new));
    public static final BlockEntityType<SkullBlockEntity> SKULL = register("skull", BlockEntityType.Builder.of(SkullBlockEntity::new));
    public static final BlockEntityType<DaylightDetectorBlockEntity> DAYLIGHT_DETECTOR = register(
        "daylight_detector", BlockEntityType.Builder.of(DaylightDetectorBlockEntity::new)
    );
    public static final BlockEntityType<HopperBlockEntity> HOPPER = register("hopper", BlockEntityType.Builder.of(HopperBlockEntity::new));
    public static final BlockEntityType<ComparatorBlockEntity> COMPARATOR = register("comparator", BlockEntityType.Builder.of(ComparatorBlockEntity::new));
    public static final BlockEntityType<BannerBlockEntity> BANNER = register("banner", BlockEntityType.Builder.of(BannerBlockEntity::new));
    public static final BlockEntityType<StructureBlockEntity> STRUCTURE_BLOCK = register(
        "structure_block", BlockEntityType.Builder.of(StructureBlockEntity::new)
    );
    public static final BlockEntityType<EndGatewayBlockEntity> END_GATEWAY = register("end_gateway", BlockEntityType.Builder.of(EndGatewayBlockEntity::new));
    public static final BlockEntityType<CommandBlockBlockEntity> COMMAND_BLOCK = register(
        "command_block", BlockEntityType.Builder.of(CommandBlockBlockEntity::new)
    );
    public static final BlockEntityType<ShulkerBoxBlockEntity> SHULKER_BOX = register("shulker_box", BlockEntityType.Builder.of(ShulkerBoxBlockEntity::new));
    public static final BlockEntityType<BedBlockEntity> BED = register("bed", BlockEntityType.Builder.of(BedBlockEntity::new));
    public static final BlockEntityType<ConduitBlockEntity> CONDUIT = register("conduit", BlockEntityType.Builder.of(ConduitBlockEntity::new));
    public static final BlockEntityType<BarrelBlockEntity> BARREL = register("barrel", BlockEntityType.Builder.of(BarrelBlockEntity::new));
    public static final BlockEntityType<SmokerBlockEntity> SMOKER = register("smoker", BlockEntityType.Builder.of(SmokerBlockEntity::new));
    public static final BlockEntityType<BlastFurnaceBlockEntity> BLAST_FURNACE = register(
        "blast_furnace", BlockEntityType.Builder.of(BlastFurnaceBlockEntity::new)
    );
    public static final BlockEntityType<LecternBlockEntity> LECTERN = register("lectern", BlockEntityType.Builder.of(LecternBlockEntity::new));
    public static final BlockEntityType<BellBlockEntity> BELL = register("bell", BlockEntityType.Builder.of(BellBlockEntity::new));
    public static final BlockEntityType<JigsawBlockEntity> JIGSAW = register("jigsaw", BlockEntityType.Builder.of(JigsawBlockEntity::new));
    public static final BlockEntityType<CampfireBlockEntity> CAMPFIRE = register("campfire", BlockEntityType.Builder.of(CampfireBlockEntity::new));
    private final Supplier<? extends T> factory;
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

        return Registry.register(Registry.BLOCK_ENTITY_TYPE, string, builder.build(type));
    }

    public BlockEntityType(Supplier<? extends T> supplier, Type<?> type) {
        this.factory = supplier;
        this.type = type;
    }

    @Nullable
    public T create() {
        return (T)this.factory.get();
    }

    @Nullable
    static BlockEntity create(String string) {
        BlockEntityType<?> blockEntityType = Registry.BLOCK_ENTITY_TYPE.getOrDefault(new Identifier(string));
        return blockEntityType == null ? null : blockEntityType.create();
    }

    public static final class Builder<T extends BlockEntity> {
        private final Supplier<? extends T> factory;

        private Builder(Supplier<? extends T> supplier) {
            this.factory = supplier;
        }

        public static <T extends BlockEntity> BlockEntityType.Builder<T> of(Supplier<? extends T> supplier) {
            return new BlockEntityType.Builder<>(supplier);
        }

        public BlockEntityType<T> build(Type<?> type) {
            return new BlockEntityType<>(this.factory, type);
        }
    }
}

