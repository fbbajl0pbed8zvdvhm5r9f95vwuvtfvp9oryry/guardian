package net.minecraft.block.entity;

import java.util.Random;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.screen.EnchantingScreenHandler;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Tickable;
import net.minecraft.util.math.MathHelper;

public class EnchantingTableBlockEntity extends BlockEntity implements Tickable, NamedScreenHandlerFactory {
    public int ticks;
    public float nextPageAngle;
    public float pageAngle;
    public float nextPageTurningVelocity;
    public float pageTurningVelocity;
    public float nextPageTurningSpeed;
    public float pageTurningSpeed;
    public float openBookAngle;
    public float openBookAnglePrev;
    public float closedBookAngle;
    private static Random RANDOM = new Random();
    private String customName;

    @Override
    public void toNbt(NbtCompound var1) {
        super.toNbt(var1);
        if (this.hasCustomName()) {
            var1.putString("CustomName", this.customName);
        }
    }

    @Override
    public void fromNbt(NbtCompound var1) {
        super.fromNbt(var1);
        if (var1.contains("CustomName", 8)) {
            this.customName = var1.getString("CustomName");
        }
    }

    @Override
    public void tick() {
        this.pageTurningSpeed = this.nextPageTurningSpeed;
        this.openBookAnglePrev = this.openBookAngle;
        PlayerEntity var1 = this.world.getClosestPlayer(this.pos.getX() + 0.5F, this.pos.getY() + 0.5F, this.pos.getZ() + 0.5F, 3.0);
        if (var1 != null) {
            double var2 = var1.x - (this.pos.getX() + 0.5F);
            double var4 = var1.z - (this.pos.getZ() + 0.5F);
            this.closedBookAngle = (float)MathHelper.atan2(var4, var2);
            this.nextPageTurningSpeed += 0.1F;
            if (this.nextPageTurningSpeed < 0.5F || RANDOM.nextInt(40) == 0) {
                float var6 = this.nextPageTurningVelocity;

                do {
                    this.nextPageTurningVelocity = this.nextPageTurningVelocity + (RANDOM.nextInt(4) - RANDOM.nextInt(4));
                } while (var6 == this.nextPageTurningVelocity);
            }
        } else {
            this.closedBookAngle += 0.02F;
            this.nextPageTurningSpeed -= 0.1F;
        }

        while (this.openBookAngle >= (float) Math.PI) {
            this.openBookAngle -= (float) (Math.PI * 2);
        }

        while (this.openBookAngle < (float) -Math.PI) {
            this.openBookAngle += (float) (Math.PI * 2);
        }

        while (this.closedBookAngle >= (float) Math.PI) {
            this.closedBookAngle -= (float) (Math.PI * 2);
        }

        while (this.closedBookAngle < (float) -Math.PI) {
            this.closedBookAngle += (float) (Math.PI * 2);
        }

        float var7 = this.closedBookAngle - this.openBookAngle;

        while (var7 >= (float) Math.PI) {
            var7 -= (float) (Math.PI * 2);
        }

        while (var7 < (float) -Math.PI) {
            var7 += (float) (Math.PI * 2);
        }

        this.openBookAngle += var7 * 0.4F;
        this.nextPageTurningSpeed = MathHelper.clamp(this.nextPageTurningSpeed, 0.0F, 1.0F);
        this.ticks++;
        this.pageAngle = this.nextPageAngle;
        float var3 = (this.nextPageTurningVelocity - this.nextPageAngle) * 0.4F;
        float var9 = 0.2F;
        var3 = MathHelper.clamp(var3, -var9, var9);
        this.pageTurningVelocity = this.pageTurningVelocity + (var3 - this.pageTurningVelocity) * 0.9F;
        this.nextPageAngle = this.nextPageAngle + this.pageTurningVelocity;
    }

    @Override
    public String getTranslationKey() {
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
    public Text getName() {
        return this.hasCustomName() ? new LiteralText(this.getTranslationKey()) : new TranslatableText(this.getTranslationKey());
    }

    @Override
    public ScreenHandler createScreenHandler(PlayerInventory var1, PlayerEntity var2) {
        return new EnchantingScreenHandler(var1, this.world, this.pos);
    }

    @Override
    public String getId() {
        return "minecraft:enchanting_table";
    }
}

