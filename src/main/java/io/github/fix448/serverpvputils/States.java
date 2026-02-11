package io.github.fix448.serverpvputils;

import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;

public class States {
    public static Map<ServerPlayer, PVPPlayerState> pvpStates = new HashMap<>();
    public static PVPSidebar sidebar = new PVPSidebar();
}
