package com.breadmoirai.vanillatrees.testmod.bonemeal;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.AzaleaBlock;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.state.BlockState;

/**
 * {@code AzaleaBlock.performBonemeal} gained a {@code BonemealSource} parameter in 26.3.
 *
 * @since 26.3
 */
public final class AzaleaBonemeal {
   private AzaleaBonemeal() {
   }

   public static void performBonemeal(AzaleaBlock azalea, ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
      azalea.performBonemeal(level, random, pos, state, BonemealSource.INTERACTION);
   }
}
