package net.minecraft.item;

import com.mojang.authlib.GameProfile;
import net.minecraft.block.Block;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import org.apache.commons.lang3.StringUtils;

public class SkullItem extends WheatSeedsItem {
    public SkullItem(Block block, Block block2, Item.Properties properties) {
        super(block, block2, properties);
    }

    @Override
    public Text getName(ItemStack itemStack) {
        if (itemStack.getItem() == Items.PLAYER_HEAD && itemStack.hasNbt()) {
            String string = null;
            NbtCompound nbtCompound = itemStack.getNbt();
            if (nbtCompound.contains("SkullOwner", 8)) {
                string = nbtCompound.getString("SkullOwner");
            } else if (nbtCompound.contains("SkullOwner", 10)) {
                NbtCompound nbtCompound2 = nbtCompound.getCompound("SkullOwner");
                if (nbtCompound2.contains("Name", 8)) {
                    string = nbtCompound2.getString("Name");
                }
            }

            if (string != null) {
                return new TranslatableText(this.getTranslationKey() + ".named", string);
            }
        }

        return super.getName(itemStack);
    }

    @Override
    public boolean validateNbt(NbtCompound nbtCompound) {
        super.validateNbt(nbtCompound);
        if (nbtCompound.contains("SkullOwner", 8) && !StringUtils.isBlank(nbtCompound.getString("SkullOwner"))) {
            GameProfile gameProfile = new GameProfile(null, nbtCompound.getString("SkullOwner"));
            gameProfile = SkullBlockEntity.updateProfile(gameProfile);
            nbtCompound.put("SkullOwner", NbtUtils.writeProfile(new NbtCompound(), gameProfile));
            return true;
        } else {
            return false;
        }
    }
}

