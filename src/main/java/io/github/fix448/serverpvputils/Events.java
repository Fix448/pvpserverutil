package io.github.fix448.serverpvputils;

import io.github.fix448.serverpvputils.command.PVPUtilsCommand;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import xyz.nucleoid.fantasy.RuntimeWorldHandle;

import java.util.ArrayList;
import java.util.List;

public class Events {

    static PVPSidebar sidebar = new PVPSidebar();

    public static void init() {
        ServerTickEvents.START_SERVER_TICK.register(Events::tick);
        ServerPlayerEvents.JOIN.register(serverPlayer -> {

        });
        /*ServerLivingEntityEvents.AFTER_DAMAGE.register((livingEntity, damageSource, v, v1, b) -> {
            if (livingEntity instanceof ServerPlayer player) {
                PVPPlayerState state = States.pvpStates.get(player);
                if (!(state == null)) {
                    state.damage_taken += (int) v1;
                    States.sidebar.build();
                    States.sidebar.show();
                    System.out.println(v);
                    System.out.println(v1);
                }
            }
        });*/
    }
    public static void tick(MinecraftServer server) {
        List<RuntimeWorldHandle> toRemove = new ArrayList<>();
        for (RuntimeWorldHandle world : PVPUtilsCommand.worlds) {
            ServerLevel level = world.asWorld();
            if (level.players().isEmpty()) {
                world.delete();
                toRemove.add(world);
                Serverpvputils.LOGGER.info("Deleted temporary world");
            }
        }
        PVPUtilsCommand.worlds.removeAll(toRemove);
        toRemove.clear();
    }
}
