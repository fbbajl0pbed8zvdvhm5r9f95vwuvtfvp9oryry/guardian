package net.minecraft.server.command;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.exception.InvalidNumberException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.TranslatableText;
import net.minecraft.world.World;

public class TestForBlockCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "testforblock";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.testforblock.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length >= 4) {
            int var3 = var1.getCommandSourceBlockPos().x;
            int var4 = var1.getCommandSourceBlockPos().y;
            int var5 = var1.getCommandSourceBlockPos().z;
            var3 = (int)parseCoordinate(var1, var3, var2[0]);
            var4 = (int)parseCoordinate(var1, var4, var2[1]);
            var5 = (int)parseCoordinate(var1, var5, var2[2]);
            Block var6 = Block.byKey(var2[3]);
            if (var6 == null && !"minecraft:air".equalsIgnoreCase(var2[3]) && !"air".equalsIgnoreCase(var2[3]) && !"0".equals(var2[3])) {
                throw new InvalidNumberException("commands.setblock.notFound", var2[3]);
            }

            int var7 = -1;
            if (var2.length >= 5) {
                var7 = parseInt(var1, var2[4], -1, 15);
            }

            World var8 = var1.getCommandSourceWorld();
            if (!var8.isChunkLoaded(var3, var4, var5)) {
                throw new CommandException("commands.testforblock.outOfWorld");
            }

            NbtCompound var9 = new NbtCompound();
            boolean var10 = false;
            if (var2.length >= 6 && var6 != null && var6.hasBlockEntity()) {
                String var11 = parseText(var1, var2, 5).getString();

                try {
                    NbtElement var12 = SnbtParser.parse(var11);
                    if (!(var12 instanceof NbtCompound)) {
                        throw new CommandException("commands.setblock.tagError", "Not a valid tag");
                    }

                    var9 = (NbtCompound)var12;
                    var10 = true;
                } catch (NbtException var14) {
                    throw new CommandException("commands.setblock.tagError", var14.getMessage());
                }
            }

            Block var18 = var8.getBlock(var3, var4, var5);
            if (var18 != var6) {
                throw new CommandException(
                    "commands.testforblock.failed.tile", var3, var4, var5, var18 == null ? "air" : var18.getName(), var6 == null ? "air" : var6.getName()
                );
            }

            if (var7 > -1) {
                int var19 = var8.getBlockMetadata(var3, var4, var5);
                if (var19 != var7) {
                    throw new CommandException("commands.testforblock.failed.data", var3, var4, var5, var19, var7);
                }
            }

            if (var10) {
                BlockEntity var20 = var8.getBlockEntity(var3, var4, var5);
                if (var20 == null) {
                    throw new CommandException("commands.testforblock.failed.tileEntity", var3, var4, var5);
                }

                NbtCompound var13 = new NbtCompound();
                var20.writeNbt(var13);
                if (!this.matchesNbt(var9, var13)) {
                    throw new CommandException("commands.testforblock.failed.nbt", var3, var4, var5);
                }
            }

            var1.sendMessage(new TranslatableText("commands.testforblock.success", var3, var4, var5));
        } else {
            throw new IncorrectUsageException("commands.testforblock.usage");
        }
    }

    public boolean matchesNbt(NbtElement var1, NbtElement var2) {
        if (var1 == var2) {
            return true;
        }

        if (var1 == null) {
            return true;
        }

        if (var2 == null) {
            return false;
        }

        if (!var1.getClass().equals(var2.getClass())) {
            return false;
        }

        if (var1 instanceof NbtCompound) {
            NbtCompound var3 = (NbtCompound)var1;
            NbtCompound var4 = (NbtCompound)var2;

            for (String var6 : var3.getKeys()) {
                NbtElement var7 = var3.get(var6);
                if (!this.matchesNbt(var7, var4.get(var6))) {
                    return false;
                }
            }

            return true;
        } else {
            return var1.equals(var2);
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2) {
        return var2.length == 4 ? suggestMatching(var2, Block.REGISTRY.keySet()) : null;
    }
}

