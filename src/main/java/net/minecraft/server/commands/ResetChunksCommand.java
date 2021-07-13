package net.minecraft.server.commands;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.UnmodifiableIterator;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.util.Unit;
import java.io.PrintStream;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.Util;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.thread.ProcessorMailbox;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.TerrainShaper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.RegenProtoChunk;
import net.minecraft.world.phys.Vec3;

public class ResetChunksCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("resetchunks").requires((commandSourceStack) -> {
            return commandSourceStack.hasPermission(2);
        })).then(Commands.argument("radius", IntegerArgumentType.integer(0, 8)).executes((commandContext) -> {
            return resetChunks((CommandSourceStack)commandContext.getSource(), IntegerArgumentType.getInteger(commandContext, "radius"));
        })));
    }

    private static int resetChunks(CommandSourceStack commandSourceStack, int i) throws CommandSyntaxException {
        ServerLevel serverLevel = commandSourceStack.getLevel();
        ServerChunkCache serverChunkCache = serverLevel.getChunkSource();
        Vec3 vec3 = commandSourceStack.getPosition();
        TerrainShaper.init();
        ChunkPos chunkPos = new ChunkPos(Mth.floor(vec3.x() / 16.0), Mth.floor(vec3.z() / 16.0));

        for(int j = chunkPos.z - i; j <= chunkPos.z + i; ++j) {
            for(int k = chunkPos.x - i; k <= chunkPos.x + i; ++k) {
                ChunkPos chunkPos2 = new ChunkPos(k, j);
                Iterator var9 = BlockPos.betweenClosed(chunkPos2.getMinBlockX(), serverLevel.getMinBuildHeight(), chunkPos2.getMinBlockZ(), chunkPos2.getMaxBlockX(), serverLevel.getMaxBuildHeight() - 1, chunkPos2.getMaxBlockZ()).iterator();

                while(var9.hasNext()) {
                    BlockPos blockPos = (BlockPos)var9.next();
                    serverLevel.setBlock(blockPos, Blocks.AIR.defaultBlockState(), 16);
                }
            }
        }

        ProcessorMailbox<Runnable> processorMailbox = ProcessorMailbox.create(Util.backgroundExecutor(), "worldgen-resetchunks");
        long l = System.currentTimeMillis();
        int m = (i * 2 + 1) * (i * 2 + 1);
        UnmodifiableIterator var26 = ImmutableList.of(ChunkStatus.BIOMES, ChunkStatus.NOISE, ChunkStatus.SURFACE, ChunkStatus.CARVERS, ChunkStatus.LIQUID_CARVERS, ChunkStatus.FEATURES).iterator();

        long v;
        while(var26.hasNext()) {
            ChunkStatus chunkStatus = (ChunkStatus)var26.next();
            v = System.currentTimeMillis();
            Supplier var10000 = () -> {
                return Unit.INSTANCE;
            };
            Objects.requireNonNull(processorMailbox);
            CompletableFuture<Unit> completableFuture = CompletableFuture.supplyAsync(var10000, processorMailbox::tell);

            for(int o = chunkPos.z - i; o <= chunkPos.z + i; ++o) {
                for(int p = chunkPos.x - i; p <= chunkPos.x + i; ++p) {
                    ChunkPos chunkPos3 = new ChunkPos(p, o);
                    List<ChunkAccess> list = Lists.newArrayList();

                    for(int q = chunkPos3.z - 8; q <= chunkPos3.z + 8; ++q) {
                        for(int r = chunkPos3.x - 8; r <= chunkPos3.x + 8; ++r) {
                            ChunkAccess chunkAccess = serverChunkCache.getChunk(r, q, chunkStatus.getParent(), true);
                            Object chunkAccess4;
                            if (chunkAccess instanceof ImposterProtoChunk) {
                                chunkAccess4 = new RegenProtoChunk(((ImposterProtoChunk)chunkAccess).getWrapped());
                            } else if (chunkAccess instanceof LevelChunk) {
                                chunkAccess4 = new RegenProtoChunk((LevelChunk)chunkAccess);
                            } else {
                                chunkAccess4 = chunkAccess;
                            }

                            list.add(chunkAccess4);
                        }
                    }

                    Function var10001 = (unit) -> {
                        Objects.requireNonNull(processorMailbox);
                        return chunkStatus.generate(processorMailbox::tell, serverLevel, serverLevel.getChunkSource().getGenerator(), serverLevel.getStructureManager(), serverChunkCache.getLightEngine(), (chunkAccess) -> {
                            throw new UnsupportedOperationException("Not creating full chunks here");
                        }, list, true).thenApply((either) -> {
                            return Unit.INSTANCE;
                        });
                    };
                    Objects.requireNonNull(processorMailbox);
                    completableFuture = completableFuture.thenComposeAsync(var10001, processorMailbox::tell);
                }
            }

            MinecraftServer var31 = commandSourceStack.getServer();
            Objects.requireNonNull(completableFuture);
            var31.managedBlock(completableFuture::isDone);
            PrintStream var32 = System.out;
            String var34 = chunkStatus.getName();
            var32.println(var34 + " took " + (System.currentTimeMillis() - v) + " ms");
        }

        long s = System.currentTimeMillis();

        for(int t = chunkPos.z - i; t <= chunkPos.z + i; ++t) {
            for(int u = chunkPos.x - i; u <= chunkPos.x + i; ++u) {
                ChunkPos chunkPos4 = new ChunkPos(u, t);
                Iterator var30 = BlockPos.betweenClosed(chunkPos4.getMinBlockX(), serverLevel.getMinBuildHeight(), chunkPos4.getMinBlockZ(), chunkPos4.getMaxBlockX(), serverLevel.getMaxBuildHeight() - 1, chunkPos4.getMaxBlockZ()).iterator();

                while(var30.hasNext()) {
                    BlockPos blockPos2 = (BlockPos)var30.next();
                    serverChunkCache.blockChanged(blockPos2);
                }
            }
        }

        System.out.println("blockChanged took " + (System.currentTimeMillis() - s) + " ms");
        v = System.currentTimeMillis() - l;
        commandSourceStack.sendSuccess(new TextComponent("Chunks have been reset. This took " + v + " ms for " + m + " chunks, or " + v / (long)m + " ms/chunk"), true);
        return 1;
    }
}

