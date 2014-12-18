package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2185;
import net.minecraft.class_2186;
import net.minecraft.class_2187;
import net.minecraft.class_2202;
import net.minecraft.class_2220;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.FlowerPotBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class FlowerPotBlock extends BlockWithEntity {
    public static final IntProperty LEGACY_DATA = IntProperty.of("legacy_data", 0, 15);
    public static final EnumProperty CONTENTS = EnumProperty.of("contents", class_2187.class);

    public FlowerPotBlock() {
        super(Material.DECORATION);
        this.setDefaultState(this.stateManager.getDefaultState().with(CONTENTS, class_2187.EMPTY).with(LEGACY_DATA, 0));
        this.setBlockItemBounds();
    }

    @Override
    public String getTranslatedName() {
        return CommonI18n.translate("item.flowerPot.name");
    }

    @Override
    public void setBlockItemBounds() {
        float var1 = 0.375F;
        float var2 = var1 / 2.0F;
        this.setBoundingBox(0.5F - var2, 0.0F, 0.5F - var2, 0.5F + var2, var1, 0.5F + var2);
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public int getBlockType() {
        return 3;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getBlockColor(BlockView var1, BlockPos var2, int var3) {
        BlockEntity var4 = var1.getBlockEntity(var2);
        if (var4 instanceof FlowerPotBlockEntity) {
            Item var5 = ((FlowerPotBlockEntity)var4).getItem();
            if (var5 instanceof BlockItem) {
                return Block.getBlockFromItem(var5).getBlockColor(var1, var2, var3);
            }
        }

        return 16777215;
    }

    @Override
    public boolean onUse(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        ItemStack var9 = var4.inventory.getMainHandStack();
        if (var9 != null && var9.getItem() instanceof BlockItem) {
            FlowerPotBlockEntity var10 = this.getPotEntity(var1, var2);
            if (var10 == null) {
                return false;
            }

            if (var10.getItem() != null) {
                return false;
            }

            Block var11 = Block.getBlockFromItem(var9.getItem());
            if (!this.isPottable(var11, var9.getData())) {
                return false;
            }

            var10.setFlower(var9.getItem(), var9.getData());
            var10.markDirty();
            var1.onBlockUpdate(var2);
            var4.incrementStat(Stats.FLOWER_POTTED);
            if (!var4.abilities.creativeMode && --var9.count <= 0) {
                var4.inventory.setInvStack(var4.inventory.selectedSlot, null);
            }

            return true;
        } else {
            return false;
        }
    }

    private boolean isPottable(Block var1, int var2) {
        return var1 == Blocks.YELLOW_FLOWER
                || var1 == Blocks.RED_FLOWER
                || var1 == Blocks.CACTUS
                || var1 == Blocks.BROWN_MUSHROOM
                || var1 == Blocks.RED_MUSHROOM
                || var1 == Blocks.SAPLING
                || var1 == Blocks.DEADBUSH
            ? true
            : var1 == Blocks.TALLGRASS && var2 == class_2220.FERN.method_8930();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        FlowerPotBlockEntity var3 = this.getPotEntity(var1, var2);
        return var3 != null && var3.getItem() != null ? var3.getItem() : Items.FLOWER_POT;
    }

    @Override
    public int getMeta(World var1, BlockPos var2) {
        FlowerPotBlockEntity var3 = this.getPotEntity(var1, var2);
        return var3 != null && var3.getItem() != null ? var3.getData() : 0;
    }

    @Override
    public boolean canBePlacedAtPos(World var1, BlockPos var2) {
        return super.canBePlacedAtPos(var1, var2) && World.isOpaque(var1, var2.down());
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isFlowerPot() {
        return true;
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (!World.isOpaque(var1, var2.down())) {
            this.dropAsItem(var1, var2, var3, 0);
            var1.setAir(var2);
        }
    }

    @Override
    public void onBreaking(World var1, BlockPos var2, BlockState var3) {
        FlowerPotBlockEntity var4 = this.getPotEntity(var1, var2);
        if (var4 != null && var4.getItem() != null) {
            onBlockBreak(var1, var2, new ItemStack(var4.getItem(), 1, var4.getData()));
        }

        super.onBreaking(var1, var2, var3);
    }

    @Override
    public void onBreakByPlayer(World var1, BlockPos var2, BlockState var3, PlayerEntity var4) {
        super.onBreakByPlayer(var1, var2, var3, var4);
        if (var4.abilities.creativeMode) {
            FlowerPotBlockEntity var5 = this.getPotEntity(var1, var2);
            if (var5 != null) {
                var5.setFlower(null, 0);
            }
        }
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Items.FLOWER_POT;
    }

    private FlowerPotBlockEntity getPotEntity(World var1, BlockPos var2) {
        BlockEntity var3 = var1.getBlockEntity(var2);
        return var3 instanceof FlowerPotBlockEntity ? (FlowerPotBlockEntity)var3 : null;
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        Block var3 = null;
        int var4 = 0;
        switch (var2) {
            case 1:
                var3 = Blocks.RED_FLOWER;
                var4 = class_2185.POPPY.method_8786();
                break;
            case 2:
                var3 = Blocks.YELLOW_FLOWER;
                break;
            case 3:
                var3 = Blocks.SAPLING;
                var4 = class_2202.OAK.method_8842();
                break;
            case 4:
                var3 = Blocks.SAPLING;
                var4 = class_2202.SPRUCE.method_8842();
                break;
            case 5:
                var3 = Blocks.SAPLING;
                var4 = class_2202.BIRCH.method_8842();
                break;
            case 6:
                var3 = Blocks.SAPLING;
                var4 = class_2202.JUNGLE.method_8842();
                break;
            case 7:
                var3 = Blocks.RED_MUSHROOM;
                break;
            case 8:
                var3 = Blocks.BROWN_MUSHROOM;
                break;
            case 9:
                var3 = Blocks.CACTUS;
                break;
            case 10:
                var3 = Blocks.DEADBUSH;
                break;
            case 11:
                var3 = Blocks.TALLGRASS;
                var4 = class_2220.FERN.method_8930();
                break;
            case 12:
                var3 = Blocks.SAPLING;
                var4 = class_2202.ACACIA.method_8842();
                break;
            case 13:
                var3 = Blocks.SAPLING;
                var4 = class_2202.DARK_OAK.method_8842();
        }

        return new FlowerPotBlockEntity(Item.fromBlock(var3), var4);
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, CONTENTS, LEGACY_DATA);
    }

    @Override
    public int getData(BlockState var1) {
        return (Integer)var1.get(LEGACY_DATA);
    }

    @Override
    public BlockState getBlockState(BlockState var1, BlockView var2, BlockPos var3) {
        class_2187 var4 = class_2187.EMPTY;
        BlockEntity var5 = var2.getBlockEntity(var3);
        if (var5 instanceof FlowerPotBlockEntity) {
            FlowerPotBlockEntity var6 = (FlowerPotBlockEntity)var5;
            Item var7 = var6.getItem();
            if (var7 instanceof BlockItem) {
                int var8 = var6.getData();
                Block var9 = Block.getBlockFromItem(var7);
                if (var9 == Blocks.SAPLING) {
                    switch (class_2202.method_8843(var8)) {
                        case OAK:
                            var4 = class_2187.OAK_SAPLING;
                            break;
                        case SPRUCE:
                            var4 = class_2187.SPRUCE_SAPLING;
                            break;
                        case BIRCH:
                            var4 = class_2187.BIRCH_SAPLING;
                            break;
                        case JUNGLE:
                            var4 = class_2187.JUNGLE_SAPLING;
                            break;
                        case ACACIA:
                            var4 = class_2187.ACACIA_SAPLING;
                            break;
                        case DARK_OAK:
                            var4 = class_2187.DARK_OAK_SAPLING;
                            break;
                        default:
                            var4 = class_2187.EMPTY;
                    }
                } else if (var9 == Blocks.TALLGRASS) {
                    switch (var8) {
                        case 0:
                            var4 = class_2187.DEAD_BUSH;
                            break;
                        case 2:
                            var4 = class_2187.FERN;
                            break;
                        default:
                            var4 = class_2187.EMPTY;
                    }
                } else if (var9 == Blocks.YELLOW_FLOWER) {
                    var4 = class_2187.DANDELION;
                } else if (var9 == Blocks.RED_FLOWER) {
                    switch (class_2185.method_8785(class_2186.RED, var8)) {
                        case POPPY:
                            var4 = class_2187.POPPY;
                            break;
                        case BLUE_ORCHID:
                            var4 = class_2187.BLUE_ORCHID;
                            break;
                        case ALLIUM:
                            var4 = class_2187.ALLIUM;
                            break;
                        case HOUSTONIA:
                            var4 = class_2187.HOUSTONIA;
                            break;
                        case RED_TULIP:
                            var4 = class_2187.RED_TULIP;
                            break;
                        case ORANGE_TULIP:
                            var4 = class_2187.ORANGE_TULIP;
                            break;
                        case WHITE_TULIP:
                            var4 = class_2187.WHITE_TULIP;
                            break;
                        case PINK_TULIP:
                            var4 = class_2187.PINK_TULIP;
                            break;
                        case OXEYE_DAISY:
                            var4 = class_2187.OXEYE_DAISY;
                            break;
                        default:
                            var4 = class_2187.EMPTY;
                    }
                } else if (var9 == Blocks.RED_MUSHROOM) {
                    var4 = class_2187.MUSHROOM_RED;
                } else if (var9 == Blocks.BROWN_MUSHROOM) {
                    var4 = class_2187.MUSHROOM_BROWN;
                } else if (var9 == Blocks.DEADBUSH) {
                    var4 = class_2187.DEAD_BUSH;
                } else if (var9 == Blocks.CACTUS) {
                    var4 = class_2187.CACTUS;
                }
            }
        }

        return var1.with(CONTENTS, var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public RenderLayer getRenderLayerType() {
        return RenderLayer.CUTOUT;
    }
}

