package com.breadmoirai.vanillatrees;

import com.breadmoirai.vanillatrees.config.VanillaTreeConfig;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public class VanillaTrees implements ModInitializer {

   public static final VanillaTreeConfig CONFIG =
      VanillaTreeConfig.load(FabricLoader.getInstance().getConfigDir().resolve("vanilla-trees.json"));

   @Override
   public void onInitialize() {
   }
}
