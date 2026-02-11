package io.github.fix448.serverpvputils.command;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.github.fix448.serverpvputils.PVPPlayerState;
import io.github.fix448.serverpvputils.Serverpvputils;
import io.github.fix448.serverpvputils.States;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import xyz.nucleoid.fantasy.Fantasy;
import xyz.nucleoid.fantasy.RuntimeWorldConfig;
import xyz.nucleoid.fantasy.RuntimeWorldHandle;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;

public class PVPUtilsCommand {

    public static List<RuntimeWorldHandle> worlds = new ArrayList<>();

    public static void init() {
        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) -> {
            dispatcher.register(Commands.literal("pvputils")
                    .then(Commands.literal("duplicateinv")
                            .then(Commands.argument("player 1", EntityArgument.player())
                                    .then(Commands.argument("player 2", EntityArgument.players())
                                            .executes(PVPUtilsCommand::duplicateInv)
                                    )
                            )
                    )
                    .then(Commands.literal("dimension")
                            .then(Commands.literal("create")
                                    .executes(PVPUtilsCommand::createDimension)
                            )
                    )
                    .then(Commands.literal("pvpstatus")
                            .then(Commands.literal("show")
                                    .executes(PVPUtilsCommand::showSidebar)
                            )
                            .then(Commands.literal("track")
                                    .then(Commands.argument("player", EntityArgument.player())
                                            .executes(PVPUtilsCommand::trackPlayer)
                                    )
                            )
                    )
            );
        });
    }

    private static int trackPlayer(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = null;
        try {
            player = EntityArgument.getPlayer(context, "player");
        } catch (CommandSyntaxException e) {
            throw new RuntimeException(e);
        }
        States.pvpStates.put(player, new PVPPlayerState());
        States.sidebar.build();
        States.sidebar.show();
        return 1;
    }

    private static int showSidebar(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        States.pvpStates.put(player, new PVPPlayerState());
        States.sidebar.addPlayer(player);
        States.sidebar.build();
        States.sidebar.show();
        return 1;
    }

    private static int createDimension(CommandContext<CommandSourceStack> context) {
        MinecraftServer server = context.getSource().getServer();
        ServerPlayer player = context.getSource().getPlayer();
        Fantasy fantasy = Fantasy.get(server);
        RuntimeWorldConfig config = new RuntimeWorldConfig()
                .setDimensionType(BuiltinDimensionTypes.OVERWORLD)
                .setDifficulty(Difficulty.EASY)
                .setGameRule(GameRules.SPAWN_MOBS, false)
                .setGenerator(new FlatLevelSource(
                        FlatLevelGeneratorSettings.getDefault(
                                server.registryAccess().lookupOrThrow(Registries.BIOME),
                                server.registryAccess().lookupOrThrow(Registries.STRUCTURE_SET),
                                server.registryAccess().lookupOrThrow(Registries.PLACED_FEATURE)
                        )
                ));
        RuntimeWorldHandle worldHandle = fantasy.openTemporaryWorld(config);
        worlds.add(worldHandle);
        ServerLevel level = worldHandle.asWorld();
        BlockPos spawn = level.getLevelData().getRespawnData().pos();
        assert player != null;
        player.teleportTo(level, spawn.getX(), spawn.getY(), spawn.getZ(), Set.of(), player.getYRot(), player.getXRot(), false);
        return 1;
    }

    private static int duplicateInv(CommandContext<CommandSourceStack> context) {
        try {
            ServerPlayer fromPlayer = EntityArgument.getPlayer(context, "player 1");
            Collection<ServerPlayer> toPlayers = EntityArgument.getPlayers(context, "player 2");
            Inventory fromInv = fromPlayer.getInventory();
            for (ServerPlayer serverPlayer : toPlayers) {
                Inventory toInv = serverPlayer.getInventory();
                toInv.clearContent();
                toInv.replaceWith(fromInv);
                serverPlayer.containerMenu.broadcastChanges();
            }

        }
        catch (CommandSyntaxException e) {
            Serverpvputils.LOGGER.error(e.getMessage());
            return 0;
        }
        return 1;
    }
}
