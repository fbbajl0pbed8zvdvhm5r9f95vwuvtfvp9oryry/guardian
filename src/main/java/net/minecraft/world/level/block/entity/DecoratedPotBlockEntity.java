package net.minecraft.world.level.block.entity;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class DecoratedPotBlockEntity extends BlockEntity {
    private static final String TAG_SHARDS = "shards";
    private static final int SHARDS_IN_POT = 4;
    private boolean isBroken = false;
    private final List<Item> shards = Util.make(new ArrayList<>(4), list -> {
        list.add(Items.BRICK);
        list.add(Items.BRICK);
        list.add(Items.BRICK);
        list.add(Items.BRICK);
    });

    public DecoratedPotBlockEntity(BlockPos pos, BlockState state) {
        super(BlockEntityType.DECORATED_POT, pos, state);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        saveShards(this.shards, tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("shards", 9)) {
            ListTag listTag = tag.getList("shards", 8);
            this.shards.clear();
            int i = Math.min(4, listTag.size());

            for (int j = 0; j < i; j++) {
                if (listTag.get(j) instanceof StringTag stringTag) {
                    this.shards.add(BuiltInRegistries.ITEM.get(new ResourceLocation(stringTag.getAsString())));
                } else {
                    this.shards.add(Items.BRICK);
                }
            }

            int k = 4 - i;

            for (int l = 0; l < k; l++) {
                this.shards.add(Items.BRICK);
            }
        }
    }

    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag() {
        return this.saveWithoutMetadata();
    }

    public static void saveShards(List<Item> shards, CompoundTag tag) {
        ListTag listTag = new ListTag();

        for (Item item : shards) {
            listTag.add(StringTag.valueOf(BuiltInRegistries.ITEM.getKey(item).toString()));
        }

        tag.put("shards", listTag);
    }

    public ItemStack getItem() {
        ItemStack itemStack = new ItemStack(Blocks.DECORATED_POT);
        CompoundTag compoundTag = new CompoundTag();
        saveShards(this.shards, compoundTag);
        BlockItem.setBlockEntityData(itemStack, BlockEntityType.DECORATED_POT, compoundTag);
        return itemStack;
    }

    public List<Item> getShards() {
        return this.shards;
    }

    public void playerDestroy(Level level, BlockPos pos, ItemStack stack, Player player) {
        if (player.isCreative()) {
            this.isBroken = true;
        } else {
            if (stack.is(ItemTags.BREAKS_DECORATED_POTS) && !EnchantmentHelper.hasSilkTouch(stack)) {
                List<Item> list = this.getShards();
                NonNullList<ItemStack> nonNullList = NonNullList.createWithCapacity(list.size());
                nonNullList.addAll(0, list.stream().map(Item::getDefaultInstance).toList());
                Containers.dropContents(level, pos, nonNullList);
                this.isBroken = true;
                level.playSound((Player)null, pos, SoundEvents.DECORATED_POT_SHATTER, SoundSource.PLAYERS, 1.0F, 1.0F);
            }
        }
    }

    public boolean isBroken() {
        return this.isBroken;
    }

    public Direction getDirection() {
        return this.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
    }

    public void setFromItem(ItemStack item) {
        CompoundTag compoundTag = BlockItem.getBlockEntityData(item);
        if (compoundTag != null) {
            this.load(compoundTag);
        }
    }
}

