package io.github.fix448.serverpvputils;

import io.github.fix448.serverpvputils.command.PVPUtilsCommand;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Serverpvputils implements ModInitializer {

    public static final String MOD_ID = "serverpvputils";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        PVPUtilsCommand.init();
        Events.init();
        new PVPUtilsCommand();
    }
}
