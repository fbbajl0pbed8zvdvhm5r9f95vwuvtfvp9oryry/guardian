package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.FlowerPotBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.locale.I18n;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class FlowerPotBlock extends BlockWithBlockEntity {
    public static final IntegerProperty LEGACY_DATA = IntegerProperty.of("legacy_data", 0, 15);
    public static final EnumProperty CONTENTS = EnumProperty.of("contents", FlowerPotBlock__Contents.class);

    public FlowerPotBlock() {
        super(Material.DECORATION);
        this.setDefaultState(this.stateDefinition.any().set(CONTENTS, FlowerPotBlock__Contents.EMPTY).set(LEGACY_DATA, 0));
        this.resetShape();
    }

    @Override
    public String getName() {
        return I18n.translate("item.flowerPot.name");
    }

    @Override
    public void resetShape() {
        float var1 = 0.375F;
        float var2 = var1 / 2.0F;
        this.setShape(0.5F - var2, 0.0F, 0.5F - var2, 0.5F + var2, var1, 0.5F + var2);
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView var1, BlockPos var2, int var3) {
        BlockEntity var4 = var1.getBlockEntity(var2);
        if (var4 instanceof FlowerPotBlockEntity) {
            Item var5 = ((FlowerPotBlockEntity)var4).getPlant();
            if (var5 instanceof BlockItem) {
                return Block.byItem(var5).getColor(var1, var2, var3);
            }
        }

        return 16777215;
    }

    @Override
    public boolean use(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        ItemStack var9 = var4.inventory.getSelectedItem();
        if (var9 != null && var9.getItem() instanceof BlockItem) {
            FlowerPotBlockEntity var10 = this.getFlowerPotBlockEntity(var1, var2);
            if (var10 == null) {
                return false;
            }

            if (var10.getPlant() != null) {
                return false;
            }

            Block var11 = Block.byItem(var9.getItem());
            if (!this.isPottablePlant(var11, var9.getMetadata())) {
                return false;
            }

            var10.setPlant(var9.getItem(), var9.getMetadata());
            var10.markDirty();
            var1.notifyBlockChanged(var2);
            var4.incrementStat(Stats.FLOWERS_POTTED);
            if (!var4.abilities.creativeMode && --var9.size <= 0) {
                var4.inventory.setItem(var4.inventory.selectedSlot, null);
            }

            return true;
        } else {
            return false;
        }
    }

    private boolean isPottablePlant(Block var1, int var2) {
        return var1 == Blocks.YELLOW_FLOWER
                || var1 == Blocks.RED_FLOWER
                || var1 == Blocks.CACTUS
                || var1 == Blocks.BROWN_MUSHROOM
                || var1 == Blocks.RED_MUSHROOM
                || var1 == Blocks.SAPLING
                || var1 == Blocks.DEADBUSH
            ? true
            : var1 == Blocks.TALLGRASS && var2 == TallPlantBlock__Type.FERN.getId();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        FlowerPotBlockEntity var3 = this.getFlowerPotBlockEntity(var1, var2);
        return var3 != null && var3.getPlant() != null ? var3.getPlant() : Items.FLOWER_POT;
    }

    @Override
    public int getPickItemMetadata(World var1, BlockPos var2) {
        FlowerPotBlockEntity var3 = this.getFlowerPotBlockEntity(var1, var2);
        return var3 != null && var3.getPlant() != null ? var3.getMetadata() : 0;
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        return super.canBePlaced(var1, var2) && World.hasSolidTop(var1, var2.down());
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasPickItemMetadata() {
        return true;
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (!World.hasSolidTop(var1, var2.down())) {
            this.dropItems(var1, var2, var3, 0);
            var1.removeBlock(var2);
        }
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, BlockState var3) {
        FlowerPotBlockEntity var4 = this.getFlowerPotBlockEntity(var1, var2);
        if (var4 != null && var4.getPlant() != null) {
            dropItem(var1, var2, new ItemStack(var4.getPlant(), 1, var4.getMetadata()));
        }

        super.onRemoved(var1, var2, var3);
    }

    @Override
    public void beforeMinedByPlayer(World var1, BlockPos var2, BlockState var3, PlayerEntity var4) {
        super.beforeMinedByPlayer(var1, var2, var3, var4);
        if (var4.abilities.creativeMode) {
            FlowerPotBlockEntity var5 = this.getFlowerPotBlockEntity(var1, var2);
            if (var5 != null) {
                var5.setPlant(null, 0);
            }
        }
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Items.FLOWER_POT;
    }

    private FlowerPotBlockEntity getFlowerPotBlockEntity(World var1, BlockPos var2) {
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
                var4 = FlowerBlock__Type.POPPY.getId();
                break;
            case 2:
                var3 = Blocks.YELLOW_FLOWER;
                break;
            case 3:
                var3 = Blocks.SAPLING;
                var4 = PlanksBlock__Variant.OAK.getId();
                break;
            case 4:
                var3 = Blocks.SAPLING;
                var4 = PlanksBlock__Variant.SPRUCE.getId();
                break;
            case 5:
                var3 = Blocks.SAPLING;
                var4 = PlanksBlock__Variant.BIRCH.getId();
                break;
            case 6:
                var3 = Blocks.SAPLING;
                var4 = PlanksBlock__Variant.JUNGLE.getId();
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
                var4 = TallPlantBlock__Type.FERN.getId();
                break;
            case 12:
                var3 = Blocks.SAPLING;
                var4 = PlanksBlock__Variant.ACACIA.getId();
                break;
            case 13:
                var3 = Blocks.SAPLING;
                var4 = PlanksBlock__Variant.DARK_OAK.getId();
        }

        return new FlowerPotBlockEntity(Item.byBlock(var3), var4);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, CONTENTS, LEGACY_DATA);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return (Integer)var1.get(LEGACY_DATA);
    }

    @Override
    public BlockState resolveVirtualProperties(BlockState var1, WorldView var2, BlockPos var3) {
        FlowerPotBlock__Contents var4 = FlowerPotBlock__Contents.EMPTY;
        BlockEntity var5 = var2.getBlockEntity(var3);
        if (var5 instanceof FlowerPotBlockEntity) {
            FlowerPotBlockEntity var6 = (FlowerPotBlockEntity)var5;
            Item var7 = var6.getPlant();
            if (var7 instanceof BlockItem) {
                int var8 = var6.getMetadata();
                Block var9 = Block.byItem(var7);
                if (var9 == Blocks.SAPLING) {
                    switch (PlanksBlock__Variant.byId(var8)) {
                        case OAK:
                            var4 = FlowerPotBlock__Contents.OAK_SAPLING;
                            break;
                        case SPRUCE:
                            var4 = FlowerPotBlock__Contents.SPRUCE_SAPLING;
                            break;
                        case BIRCH:
                            var4 = FlowerPotBlock__Contents.BIRCH_SAPLING;
                            break;
                        case JUNGLE:
                            var4 = FlowerPotBlock__Contents.JUNGLE_SAPLING;
                            break;
                        case ACACIA:
                            var4 = FlowerPotBlock__Contents.ACACIA_SAPLING;
                            break;
                        case DARK_OAK:
                            var4 = FlowerPotBlock__Contents.DARK_OAK_SAPLING;
                            break;
                        default:
                            var4 = FlowerPotBlock__Contents.EMPTY;
                    }
                } else if (var9 == Blocks.TALLGRASS) {
                    switch (var8) {
                        case 0:
                            var4 = FlowerPotBlock__Contents.DEAD_BUSH;
                            break;
                        case 2:
                            var4 = FlowerPotBlock__Contents.FERN;
                            break;
                        default:
                            var4 = FlowerPotBlock__Contents.EMPTY;
                    }
                } else if (var9 == Blocks.YELLOW_FLOWER) {
                    var4 = FlowerPotBlock__Contents.DANDELION;
                } else if (var9 == Blocks.RED_FLOWER) {
                    switch (FlowerBlock__Type.byId(FlowerBlock__Group.RED, var8)) {
                        case POPPY:
                            var4 = FlowerPotBlock__Contents.POPPY;
                            break;
                        case BLUE_ORCHID:
                            var4 = FlowerPotBlock__Contents.BLUE_ORCHID;
                            break;
                        case ALLIUM:
                            var4 = FlowerPotBlock__Contents.ALLIUM;
                            break;
                        case HOUSTONIA:
                            var4 = FlowerPotBlock__Contents.HOUSTONIA;
                            break;
                        case RED_TULIP:
                            var4 = FlowerPotBlock__Contents.RED_TULIP;
                            break;
                        case ORANGE_TULIP:
                            var4 = FlowerPotBlock__Contents.ORANGE_TULIP;
                            break;
                        case WHITE_TULIP:
                            var4 = FlowerPotBlock__Contents.WHITE_TULIP;
                            break;
                        case PINK_TULIP:
                            var4 = FlowerPotBlock__Contents.PINK_TULIP;
                            break;
                        case OXEY_DAISY:
                            var4 = FlowerPotBlock__Contents.OXEYE_DAISY;
                            break;
                        default:
                            var4 = FlowerPotBlock__Contents.EMPTY;
                    }
                } else if (var9 == Blocks.RED_MUSHROOM) {
                    var4 = FlowerPotBlock__Contents.MUSHROOM_RED;
                } else if (var9 == Blocks.BROWN_MUSHROOM) {
                    var4 = FlowerPotBlock__Contents.MUSHROOM_BROWN;
                } else if (var9 == Blocks.DEADBUSH) {
                    var4 = FlowerPotBlock__Contents.DEAD_BUSH;
                } else if (var9 == Blocks.CACTUS) {
                    var4 = FlowerPotBlock__Contents.CACTUS;
                }
            }
        }

        return var1.set(CONTENTS, var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }
}

