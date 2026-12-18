package com.breadmoirai.vanillatrees;

import net.minecraft.resources.Identifier;

/**
 * Identifiers in this mod's namespace. {@code ResourceLocation} was renamed {@code Identifier} in 1.21.11.
 *
 * @since 1.21.11
 */
public final class Ids {
   private Ids() {
   }

   public static Identifier of(String path) {
      return Identifier.fromNamespaceAndPath("vanilla-trees", path);
   }
}
