package com.allthearmies;

import com.allthearmies.command.ArmyCommands;
import com.allthearmies.item.ModItems;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AllTheArmies implements ModInitializer {
    public static final String MOD_ID = "all_the_armies";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModItems.initialize();
        ArmyCommands.register();
        LOGGER.info("All The Armies V3.62 Java port is starting.");
    }
}
