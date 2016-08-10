package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.entity.living.mob.monster.SilverfishEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class InfestedBlock extends Block {
    public static final EnumProperty<InfestedBlock.Variant> VARIANT = EnumProperty.of("variant", InfestedBlock.Variant.class);

    public InfestedBlock() {
        super(Material.CLAY);
        this.setDefaultState(this.stateDefinition.any().set(VARIANT, InfestedBlock.Variant.STONE));
        this.setStrength(0.0F);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public int getBaseDropCount(Random random) {
        return 0;
    }

    public static boolean canBeInfested(BlockState blockState) {
        Block block = blockState.getBlock();
        return blockState == Blocks.STONE.defaultState().set(StoneBlock.VARIANT, StoneBlock.Variant.STONE)
            || block == Blocks.COBBLESTONE
            || block == Blocks.STONE_BRICKS;
    }

    @Override
    protected ItemStack getSilkTouchDrop(BlockState blockState) {
        switch ((InfestedBlock.Variant)blockState.get(VARIANT)) {
            case COBBLESTONE:
                return new ItemStack(Blocks.COBBLESTONE);
            case STONEBRICK:
                return new ItemStack(Blocks.STONE_BRICKS);
            case MOSSY_STONEBRICK:
                return new ItemStack(Blocks.STONE_BRICKS, 1, StonebrickBlock.Variant.MOSSY.getId());
            case CRACKED_STONEBRICK:
                return new ItemStack(Blocks.STONE_BRICKS, 1, StonebrickBlock.Variant.CRACKED.getId());
            case CHISELED_STONEBRICK:
                return new ItemStack(Blocks.STONE_BRICKS, 1, StonebrickBlock.Variant.CHISELED.getId());
            default:
                return new ItemStack(Blocks.STONE);
        }
    }

    @Override
    public void dropItems(World world, BlockPos blockPos, BlockState blockState, float f, int i) {
        if (!world.isClient && world.getGameRules().getBoolean("doTileDrops")) {
            SilverfishEntity silverfishEntity = new SilverfishEntity(world);
            silverfishEntity.setPositionAndAngles(blockPos.getX() + 0.5, blockPos.getY(), blockPos.getZ() + 0.5, 0.0F, 0.0F);
            world.addEntity(silverfishEntity);
            silverfishEntity.animateSpawn();
        }
    }

    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(this, 1, blockState.getBlock().getMetadataFromState(blockState));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item item, CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        for (InfestedBlock.Variant variant : InfestedBlock.Variant.values()) {
            defaultedList.add(new ItemStack(item, 1, variant.getId()));
        }
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(VARIANT, InfestedBlock.Variant.byId(i));
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(VARIANT).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, VARIANT);
    }

    public enum Variant implements StringSerializable {
        STONE(0, "stone") {
            @Override
            public BlockState getHostState() {
                return Blocks.STONE.defaultState().set(StoneBlock.VARIANT, StoneBlock.Variant.STONE);
            }
        },
        COBBLESTONE(1, "cobblestone", "cobble") {
            @Override
            public BlockState getHostState() {
                return Blocks.COBBLESTONE.defaultState();
            }
        },
        STONEBRICK(2, "stone_brick", "brick") {
            @Override
            public BlockState getHostState() {
                return Blocks.STONE_BRICKS.defaultState().set(StonebrickBlock.VARIANT, StonebrickBlock.Variant.DEFAULT);
            }
        },
        MOSSY_STONEBRICK(3, "mossy_brick", "mossybrick") {
            @Override
            public BlockState getHostState() {
                return Blocks.STONE_BRICKS.defaultState().set(StonebrickBlock.VARIANT, StonebrickBlock.Variant.MOSSY);
            }
        },
        CRACKED_STONEBRICK(4, "cracked_brick", "crackedbrick") {
            @Override
            public BlockState getHostState() {
                return Blocks.STONE_BRICKS.defaultState().set(StonebrickBlock.VARIANT, StonebrickBlock.Variant.CRACKED);
            }
        },
        CHISELED_STONEBRICK(5, "chiseled_brick", "chiseledbrick") {
            @Override
            public BlockState getHostState() {
                return Blocks.STONE_BRICKS.defaultState().set(StonebrickBlock.VARIANT, StonebrickBlock.Variant.CHISELED);
            }
        };

        private static final InfestedBlock.Variant[] BY_ID = new InfestedBlock.Variant[values().length];
        private final int id;
        private final String key;
        private final String name;

        Variant(int i, String string) {
            this(i, string, string);
        }

        Variant(int i, String string, String string2) {
            this.id = i;
            this.key = string;
            this.name = string2;
        }

        public int getId() {
            return this.id;
        }

        @Override
        public String toString() {
            return this.key;
        }

        public static InfestedBlock.Variant byId(int i) {
            if (i < 0 || i >= BY_ID.length) {
                i = 0;
            }

            return BY_ID[i];
        }

        @Override
        public String serializeToString() {
            return this.key;
        }

        public String getName() {
            return this.name;
        }

        public abstract BlockState getHostState();

        public static InfestedBlock.Variant byHostState(BlockState blockState) {
            for (InfestedBlock.Variant variant : values()) {
                if (blockState == variant.getHostState()) {
                    return variant;
                }
            }

            return STONE;
        }

        static {
            for (InfestedBlock.Variant variant : values()) {
                BY_ID[variant.getId()] = variant;
            }
        }
    }
}

