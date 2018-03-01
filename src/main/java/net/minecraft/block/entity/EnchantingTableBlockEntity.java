package net.minecraft.block.entity;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.EnchantingTableMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.MenuProvider;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Tickable;
import net.minecraft.util.math.MathHelper;

public class EnchantingTableBlockEntity extends BlockEntity implements MenuProvider, Tickable {
    public int ticks;
    public float pageAngle;
    public float lastPageAngle;
    public float flip;
    public float lastFlip;
    public float pageTurningSpeed;
    public float lastPageTurningSpeed;
    public float pageRotation;
    public float lastPageRotation;
    public float rotation;
    private static final Random RANDOM = new Random();
    private Text customName;

    public EnchantingTableBlockEntity() {
        super(BlockEntityType.ENCHANTING_TABLE);
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        if (this.hasCustomName()) {
            nbtCompound.putString("CustomName", Text.Serializer.toJson(this.customName));
        }

        return nbtCompound;
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        if (nbtCompound.contains("CustomName", 8)) {
            this.customName = Text.Serializer.fromJson(nbtCompound.getString("CustomName"));
        }
    }

    @Override
    public void tick() {
        this.lastPageTurningSpeed = this.pageTurningSpeed;
        this.lastPageRotation = this.pageRotation;
        PlayerEntity playerEntity = this.world.getNearestPlayer(this.pos.getX() + 0.5F, this.pos.getY() + 0.5F, this.pos.getZ() + 0.5F, 3.0, false);
        if (playerEntity != null) {
            double d = playerEntity.x - (this.pos.getX() + 0.5F);
            double e = playerEntity.z - (this.pos.getZ() + 0.5F);
            this.rotation = (float)MathHelper.fastAtan2(e, d);
            this.pageTurningSpeed += 0.1F;
            if (this.pageTurningSpeed < 0.5F || RANDOM.nextInt(40) == 0) {
                float f = this.flip;

                do {
                    this.flip = this.flip + (RANDOM.nextInt(4) - RANDOM.nextInt(4));
                } while (f == this.flip);
            }
        } else {
            this.rotation += 0.02F;
            this.pageTurningSpeed -= 0.1F;
        }

        while (this.pageRotation >= (float) Math.PI) {
            this.pageRotation -= (float) (Math.PI * 2);
        }

        while (this.pageRotation < (float) -Math.PI) {
            this.pageRotation += (float) (Math.PI * 2);
        }

        while (this.rotation >= (float) Math.PI) {
            this.rotation -= (float) (Math.PI * 2);
        }

        while (this.rotation < (float) -Math.PI) {
            this.rotation += (float) (Math.PI * 2);
        }

        float g = this.rotation - this.pageRotation;

        while (g >= (float) Math.PI) {
            g -= (float) (Math.PI * 2);
        }

        while (g < (float) -Math.PI) {
            g += (float) (Math.PI * 2);
        }

        this.pageRotation += g * 0.4F;
        this.pageTurningSpeed = MathHelper.clamp(this.pageTurningSpeed, 0.0F, 1.0F);
        this.ticks++;
        this.lastPageAngle = this.pageAngle;
        float h = (this.flip - this.pageAngle) * 0.4F;
        float i = 0.2F;
        h = MathHelper.clamp(h, -0.2F, 0.2F);
        this.lastFlip = this.lastFlip + (h - this.lastFlip) * 0.9F;
        this.pageAngle = this.pageAngle + this.lastFlip;
    }

    @Override
    public Text getName() {
        return this.customName != null ? this.customName : new TranslatableText("container.enchant");
    }

    @Override
    public boolean hasCustomName() {
        return this.customName != null;
    }

    public void setCustomName(@Nullable Text text) {
        this.customName = text;
    }

    @Nullable
    @Override
    public Text getCustomName() {
        return this.customName;
    }

    @Override
    public InventoryMenu createMenu(PlayerInventory playerInventory, PlayerEntity playerEntity) {
        return new EnchantingTableMenu(playerInventory, this.world, this.pos);
    }

    @Override
    public String getMenuType() {
        return "minecraft:enchanting_table";
    }
}

