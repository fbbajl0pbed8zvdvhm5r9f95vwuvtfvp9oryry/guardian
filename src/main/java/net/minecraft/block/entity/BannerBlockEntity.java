package net.minecraft.block.entity;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.DyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;

public class BannerBlockEntity extends BlockEntity {
    private int baseColor;
    private NbtList patternsNbt;
    private boolean hasPatternData;
    private List patterns;
    private List colors;
    private String texture;

    public void set(ItemStack var1) {
        this.patternsNbt = null;
        if (var1.hasNbt() && var1.getNbt().contains("BlockEntityTag", 10)) {
            NbtCompound var2 = var1.getNbt().getCompound("BlockEntityTag");
            if (var2.contains("Patterns")) {
                this.patternsNbt = (NbtList)var2.getList("Patterns", 10).copy();
            }

            if (var2.contains("Base", 99)) {
                this.baseColor = var2.getInt("Base");
            } else {
                this.baseColor = var1.getMetadata() & 15;
            }
        } else {
            this.baseColor = var1.getMetadata() & 15;
        }

        this.patterns = null;
        this.colors = null;
        this.texture = "";
        this.hasPatternData = true;
    }

    @Override
    public void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        writeNbt(var1, this.baseColor, this.patternsNbt);
    }

    public static void writeNbt(NbtCompound var0, int var1, NbtList var2) {
        var0.putInt("Base", var1);
        if (var2 != null) {
            var0.put("Patterns", var2);
        }
    }

    @Override
    public void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        this.baseColor = var1.getInt("Base");
        this.patternsNbt = var1.getList("Patterns", 10);
        this.patterns = null;
        this.colors = null;
        this.texture = null;
        this.hasPatternData = true;
    }

    @Override
    public Packet createUpdatePacket() {
        NbtCompound var1 = new NbtCompound();
        this.writeNbt(var1);
        return new BlockEntityUpdateS2CPacket(this.pos, 6, var1);
    }

    public int getBase() {
        return this.baseColor;
    }

    public static int getBaseColor(ItemStack var0) {
        NbtCompound var1 = var0.getNbt("BlockEntityTag", false);
        return var1 != null && var1.contains("Base") ? var1.getInt("Base") : var0.getMetadata();
    }

    public static int getPatternCount(ItemStack var0) {
        NbtCompound var1 = var0.getNbt("BlockEntityTag", false);
        return var1 != null && var1.contains("Patterns") ? var1.getList("Patterns", 10).size() : 0;
    }

    @Environment(EnvType.CLIENT)
    public List getPatterns() {
        this.setPatterns();
        return this.patterns;
    }

    public NbtList getPatternsNbt() {
        return this.patternsNbt;
    }

    public static void removeLastPattern(ItemStack var0) {
        NbtCompound var1 = var0.getNbt("BlockEntityTag", false);
        if (var1 != null && var1.contains("Patterns", 9)) {
            NbtList var2 = var1.getList("Patterns", 10);
            if (var2.size() > 0) {
                var2.removeElement(var2.size() - 1);
                if (var2.isEmpty()) {
                    var0.getNbt().remove("BlockEntityTag");
                    if (var0.getNbt().isEmpty()) {
                        var0.setNbt(null);
                    }
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public List getColors() {
        this.setPatterns();
        return this.colors;
    }

    @Environment(EnvType.CLIENT)
    public String getTexture() {
        this.setPatterns();
        return this.texture;
    }

    @Environment(EnvType.CLIENT)
    private void setPatterns() {
        if (this.patterns == null || this.colors == null || this.texture == null) {
            if (!this.hasPatternData) {
                this.texture = "";
            } else {
                this.patterns = Lists.newArrayList();
                this.colors = Lists.newArrayList();
                this.patterns.add(BannerBlockEntity__Pattern.BASE);
                this.colors.add(DyeColor.byMetadata(this.baseColor));
                this.texture = "b" + this.baseColor;
                if (this.patternsNbt != null) {
                    for (int var1 = 0; var1 < this.patternsNbt.size(); var1++) {
                        NbtCompound var2 = this.patternsNbt.getCompound(var1);
                        BannerBlockEntity__Pattern var3 = BannerBlockEntity__Pattern.byHash(var2.getString("Pattern"));
                        if (var3 != null) {
                            this.patterns.add(var3);
                            int var4 = var2.getInt("Color");
                            this.colors.add(DyeColor.byMetadata(var4));
                            this.texture = this.texture + var3.getHash() + var4;
                        }
                    }
                }
            }
        }
    }
}

