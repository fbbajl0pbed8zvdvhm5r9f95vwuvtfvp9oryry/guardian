package net.minecraft.world.item;

import com.mojang.authlib.GameProfile;
import net.minecraft.Util;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.SkullBlockEntity;

public class PlayerHeadItem extends StandingAndWallBlockItem {
    public static final String TAG_SKULL_OWNER = "SkullOwner";

    public PlayerHeadItem(Block block, Block wallBlock, Item.Properties properties) {
        super(block, wallBlock, properties, Direction.DOWN);
    }

    @Override
    public Component getName(ItemStack stack) {
        if (stack.is(Items.PLAYER_HEAD) && stack.hasTag()) {
            String string = null;
            CompoundTag compoundTag = stack.getTag();
            if (compoundTag.contains("SkullOwner", 8)) {
                string = compoundTag.getString("SkullOwner");
            } else if (compoundTag.contains("SkullOwner", 10)) {
                CompoundTag compoundTag2 = compoundTag.getCompound("SkullOwner");
                if (compoundTag2.contains("Name", 8)) {
                    string = compoundTag2.getString("Name");
                }
            }

            if (string != null) {
                return Component.translatable(this.getDescriptionId() + ".named", string);
            }
        }

        return super.getName(stack);
    }

    @Override
    public void verifyTagAfterLoad(CompoundTag tag) {
        super.verifyTagAfterLoad(tag);
        if (tag.contains("SkullOwner", 8) && !Util.isBlank(tag.getString("SkullOwner"))) {
            GameProfile gameProfile = new GameProfile(null, tag.getString("SkullOwner"));
            SkullBlockEntity.updateGameprofile(gameProfile, profile -> tag.put("SkullOwner", NbtUtils.writeGameProfile(new CompoundTag(), profile)));
        }
    }
}

