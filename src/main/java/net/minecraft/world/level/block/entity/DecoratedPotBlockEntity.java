package net.minecraft.world.level.block.entity;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class DecoratedPotBlockEntity extends BlockEntity {
    public static final String TAG_SHERDS = "sherds";
    private static final int SHERDS_IN_POT = 4;
    private final List<Item> sherds = (List)Util.make(new ArrayList(4), (arrayList) -> {
        arrayList.add(Items.BRICK);
        arrayList.add(Items.BRICK);
        arrayList.add(Items.BRICK);
        arrayList.add(Items.BRICK);
    });

    public DecoratedPotBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(BlockEntityType.DECORATED_POT, blockPos, blockState);
    }

    protected void saveAdditional(CompoundTag compoundTag) {
        super.saveAdditional(compoundTag);
        saveSherds(this.sherds, compoundTag);
    }

    public void load(CompoundTag compoundTag) {
        super.load(compoundTag);
        if (compoundTag.contains("sherds", 9)) {
            ListTag listTag = compoundTag.getList("sherds", 8);
            this.sherds.clear();
            int i = Math.min(4, listTag.size());

            int k;
            for(k = 0; k < i; ++k) {
                Tag var6 = listTag.get(k);
                if (var6 instanceof StringTag) {
                    StringTag stringTag = (StringTag)var6;
                    this.sherds.add((Item)BuiltInRegistries.ITEM.get(new ResourceLocation(stringTag.getAsString())));
                } else {
                    this.sherds.add(Items.BRICK);
                }
            }

            k = 4 - i;

            for(int l = 0; l < k; ++l) {
                this.sherds.add(Items.BRICK);
            }
        }

    }

    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public CompoundTag getUpdateTag() {
        return this.saveWithoutMetadata();
    }

    public static void saveSherds(List<Item> list, CompoundTag compoundTag) {
        ListTag listTag = new ListTag();
        Iterator var3 = list.iterator();

        while(var3.hasNext()) {
            Item item = (Item)var3.next();
            listTag.add(StringTag.valueOf(BuiltInRegistries.ITEM.getKey(item).toString()));
        }

        compoundTag.put("sherds", listTag);
    }

    public List<Item> getSherds() {
        return this.sherds;
    }

    public Direction getDirection() {
        return (Direction)this.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
    }

    public void setFromItem(ItemStack itemStack) {
        CompoundTag compoundTag = BlockItem.getBlockEntityData(itemStack);
        if (compoundTag != null) {
            this.load(compoundTag);
        } else {
            this.sherds.clear();

            for(int i = 0; i < 4; ++i) {
                this.sherds.add(Items.BRICK);
            }
        }

    }
}

