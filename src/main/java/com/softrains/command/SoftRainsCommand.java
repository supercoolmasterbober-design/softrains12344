package com.softrains.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.softrains.SoftRains;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** /softrains — попасть в мёртвый город, /softrains home — вернуться. */
public final class SoftRainsCommand {
    public static final ResourceKey<Level> CALIFORNIA =
            ResourceKey.create(Registries.DIMENSION, SoftRains.id("california"));

    private SoftRainsCommand() {
    }

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("softrains")
                .executes(context -> travel(context.getSource()))
                .then(Commands.literal("home")
                        .executes(context -> home(context.getSource()))));
    }

    private static int travel(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ServerLevel level = source.getServer().getLevel(CALIFORNIA);
        if (level == null) {
            source.sendFailure(Component.translatable("message.softrains.no_dimension"));
            return 0;
        }
        // Перекрёсток в чанке (0, 0): посреди улицы, дома рядом.
        level.getChunk(0, 0);
        teleport(player, level, new Vec3(2.5, 64.0, 2.5));
        player.sendSystemMessage(Component.translatable("message.softrains.arrive"));
        return 1;
    }

    private static int home(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ServerLevel overworld = source.getServer().overworld();
        BlockPos spawn = overworld.getSharedSpawnPos();
        overworld.getChunk(spawn.getX() >> 4, spawn.getZ() >> 4);
        int y = overworld.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, spawn.getX(), spawn.getZ());
        teleport(player, overworld, new Vec3(spawn.getX() + 0.5, y, spawn.getZ() + 0.5));
        return 1;
    }

    private static void teleport(ServerPlayer player, ServerLevel level, Vec3 pos) {
        player.teleport(new TeleportTransition(level, pos, Vec3.ZERO,
                -45.0F, 0.0F, TeleportTransition.DO_NOTHING));
    }
}
