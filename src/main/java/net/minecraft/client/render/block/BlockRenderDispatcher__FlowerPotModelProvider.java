package net.minecraft.client.render.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowerBlock__Group;
import net.minecraft.block.FlowerBlock__Type;
import net.minecraft.block.entity.FlowerPotBlockEntity;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.model.BlockModelProvider;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
class BlockRenderDispatcher__FlowerPotModelProvider implements BlockModelProvider {
    private final List models = Lists.newArrayList();

    public BlockRenderDispatcher__FlowerPotModelProvider() {
        this.models.add(new ModelIdentifier("flower_pot", "empty"));
        this.models.add(new ModelIdentifier("flower_pot", "rose"));
        this.models.add(new ModelIdentifier("flower_pot", "orchid"));
        this.models.add(new ModelIdentifier("flower_pot", "allium"));
        this.models.add(new ModelIdentifier("flower_pot", "houstonia"));
        this.models.add(new ModelIdentifier("flower_pot", "tulip_red"));
        this.models.add(new ModelIdentifier("flower_pot", "tulip_orange"));
        this.models.add(new ModelIdentifier("flower_pot", "tulip_white"));
        this.models.add(new ModelIdentifier("flower_pot", "tulip_pink"));
        this.models.add(new ModelIdentifier("flower_pot", "daisy"));
        this.models.add(new ModelIdentifier("flower_pot", "dandelion"));
        this.models.add(new ModelIdentifier("flower_pot", "oak"));
        this.models.add(new ModelIdentifier("flower_pot", "spruce"));
        this.models.add(new ModelIdentifier("flower_pot", "birch"));
        this.models.add(new ModelIdentifier("flower_pot", "jungle"));
        this.models.add(new ModelIdentifier("flower_pot", "acacia"));
        this.models.add(new ModelIdentifier("flower_pot", "dark_oak"));
        this.models.add(new ModelIdentifier("flower_pot", "mushroom_red"));
        this.models.add(new ModelIdentifier("flower_pot", "mushroom_brown"));
        this.models.add(new ModelIdentifier("flower_pot", "dead_bush"));
        this.models.add(new ModelIdentifier("flower_pot", "fern"));
        this.models.add(new ModelIdentifier("flower_pot", "cactus"));
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public ModelIdentifier provide(WorldView var1, BlockPos var2) {
        FlowerPotBlockEntity var3 = (FlowerPotBlockEntity)var1.getBlockEntity(var2);
        if (var3 == null) {
            return (ModelIdentifier)this.models.get(0);
        }

        Item var4 = var3.getPlant();
        int var5 = var3.getMetadata();
        if (var4 instanceof BlockItem) {
            Block var6 = Block.byItem(var4);
            if (var6 == Blocks.SAPLING) {
                switch (var5) {
                    case 0:
                        return (ModelIdentifier)this.models.get(11);
                    case 1:
                        return (ModelIdentifier)this.models.get(12);
                    case 2:
                        return (ModelIdentifier)this.models.get(13);
                    case 3:
                        return (ModelIdentifier)this.models.get(14);
                    case 4:
                        return (ModelIdentifier)this.models.get(15);
                    case 5:
                        return (ModelIdentifier)this.models.get(16);
                    default:
                        return (ModelIdentifier)this.models.get(0);
                }
            }

            if (var6 == Blocks.TALLGRASS) {
                switch (var5) {
                    case 0:
                        return (ModelIdentifier)this.models.get(19);
                    case 2:
                        return (ModelIdentifier)this.models.get(20);
                    default:
                        return (ModelIdentifier)this.models.get(0);
                }
            }

            if (var6 == Blocks.YELLOW_FLOWER) {
                return (ModelIdentifier)this.models.get(10);
            }

            if (var6 == Blocks.RED_FLOWER) {
                switch (FlowerBlock__Type.byId(FlowerBlock__Group.RED, var5)) {
                    case POPPY:
                        return (ModelIdentifier)this.models.get(1);
                    case BLUE_ORCHID:
                        return (ModelIdentifier)this.models.get(2);
                    case ALLIUM:
                        return (ModelIdentifier)this.models.get(3);
                    case HOUSTONIA:
                        return (ModelIdentifier)this.models.get(4);
                    case RED_TULIP:
                        return (ModelIdentifier)this.models.get(5);
                    case ORANGE_TULIP:
                        return (ModelIdentifier)this.models.get(6);
                    case WHITE_TULIP:
                        return (ModelIdentifier)this.models.get(7);
                    case PINK_TULIP:
                        return (ModelIdentifier)this.models.get(8);
                    case OXEY_DAISY:
                        return (ModelIdentifier)this.models.get(9);
                    default:
                        return (ModelIdentifier)this.models.get(0);
                }
            }

            if (var6 == Blocks.RED_MUSHROOM) {
                return (ModelIdentifier)this.models.get(17);
            }

            if (var6 == Blocks.BROWN_MUSHROOM) {
                return (ModelIdentifier)this.models.get(18);
            }

            if (var6 == Blocks.DEADBUSH) {
                return (ModelIdentifier)this.models.get(19);
            }

            if (var6 == Blocks.CACTUS) {
                return (ModelIdentifier)this.models.get(21);
            }
        }

        return (ModelIdentifier)this.models.get(0);
    }
}

