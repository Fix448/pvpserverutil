package io.github.fix448.serverpvputils;

import eu.pb4.sidebars.api.Sidebar;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;


public class PVPSidebar extends Sidebar {
    public PVPSidebar() {
        super(Component.literal("PVP Stats"), Priority.LOW);
        build();
    }

    public void build() {
        this.clearLines();
        List<Component> lines = new ArrayList<>();
        for (Map.Entry<ServerPlayer, PVPPlayerState> entry: States.pvpStates.entrySet()) {
            ServerPlayer player = entry.getKey();
            String playerName = player.getName().getString();
            StringBuilder builder = new StringBuilder();
            builder.append(playerName);
            builder.append(": [");
            builder.append(States.pvpStates.get(player).damage_taken);
            builder.append("]");
            lines.add(Component.literal(builder.toString()));
        }
        this.addLines(lines.toArray(new Component[0]));
    }
}
