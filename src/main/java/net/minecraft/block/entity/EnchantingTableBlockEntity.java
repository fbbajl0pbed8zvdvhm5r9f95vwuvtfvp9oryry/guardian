package net.minecraft.block.entity;

import java.util.Random;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.EnchantingTableMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.MenuProvider;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class EnchantingTableBlockEntity extends BlockEntity implements MenuProvider {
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
    private static Random RANDOM = new Random();
    private String customName;

    @Override
    public void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        if (this.hasCustomName()) {
            var1.putString("CustomName", this.customName);
        }
    }

    @Override
    public void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        if (var1.contains("CustomName", 8)) {
            this.customName = var1.getString("CustomName");
        }
    }

    @Override
    public void tick() {
        super.tick();
        this.lastPageTurningSpeed = this.pageTurningSpeed;
        this.lastPageRotation = this.pageRotation;
        PlayerEntity var1 = this.world.getNearestPlayer(this.pos.getX() + 0.5F, this.pos.getY() + 0.5F, this.pos.getZ() + 0.5F, 3.0);
        if (var1 != null) {
            double var2 = var1.x - (this.pos.getX() + 0.5F);
            double var4 = var1.z - (this.pos.getZ() + 0.5F);
            this.rotation = (float)Math.atan2(var4, var2);
            this.pageTurningSpeed += 0.1F;
            if (this.pageTurningSpeed < 0.5F || RANDOM.nextInt(40) == 0) {
                float var6 = this.flip;

                do {
                    this.flip = this.flip + (RANDOM.nextInt(4) - RANDOM.nextInt(4));
                } while (var6 == this.flip);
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

        float var7 = this.rotation - this.pageRotation;

        while (var7 >= (float) Math.PI) {
            var7 -= (float) (Math.PI * 2);
        }

        while (var7 < (float) -Math.PI) {
            var7 += (float) (Math.PI * 2);
        }

        this.pageRotation += var7 * 0.4F;
        if (this.pageTurningSpeed < 0.0F) {
            this.pageTurningSpeed = 0.0F;
        }

        if (this.pageTurningSpeed > 1.0F) {
            this.pageTurningSpeed = 1.0F;
        }

        this.ticks++;
        this.lastPageAngle = this.pageAngle;
        float var3 = (this.flip - this.pageAngle) * 0.4F;
        float var8 = 0.2F;
        if (var3 < -var8) {
            var3 = -var8;
        }

        if (var3 > var8) {
            var3 = var8;
        }

        this.lastFlip = this.lastFlip + (var3 - this.lastFlip) * 0.9F;
        this.pageAngle = this.pageAngle + this.lastFlip;
    }

    @Override
    public String getName() {
        return this.hasCustomName() ? this.customName : "container.enchant";
    }

    @Override
    public boolean hasCustomName() {
        return this.customName != null && this.customName.length() > 0;
    }

    public void setCustomName(String var1) {
        this.customName = var1;
    }

    @Override
    public Text getDisplayName() {
        return this.hasCustomName() ? new LiteralText(this.getName()) : new TranslatableText(this.getName());
    }

    @Override
    public InventoryMenu createMenu(PlayerInventory var1, PlayerEntity var2) {
        return new EnchantingTableMenu(var1, this.world, this.pos);
    }

    @Override
    public String getMenuType() {
        return "minecraft:enchanting_table";
    }
}

