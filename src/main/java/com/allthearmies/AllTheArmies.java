package com.allthearmies;
import com.allthearmies.command.ArmyCommands;
import com.allthearmies.entity.ModEntities;
import com.allthearmies.item.ModItems;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
public final class AllTheArmies implements ModInitializer {
 public static final String MOD_ID = "unstableunits";
 public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
 @Override public void onInitialize() {
  ModEntities.initialize(); ModItems.initialize(); ArmyCommands.register();
  LOGGER.info("Unstableunits is starting.");
 }
}