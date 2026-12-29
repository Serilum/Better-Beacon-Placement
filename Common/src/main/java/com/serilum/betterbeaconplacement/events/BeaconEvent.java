package com.serilum.betterbeaconplacement.events;

import com.serilum.betterbeaconplacement.config.ConfigHandler;
import com.serilum.betterbeaconplacement.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class BeaconEvent {
	public static boolean onBeaconClick(Level level, Player player, InteractionHand hand, BlockPos beaconPos, BlockHitResult hitResult) {
		if (level.isClientSide()) {
			return true;
		}

		if (!level.getBlockState(beaconPos).getBlock().equals(Blocks.BEACON)) {
			return true;
		}

		ItemStack handStack = player.getItemInHand(hand);
		if (!Block.byItem(handStack.getItem()).defaultBlockState().is(BlockTags.BEACON_BASE_BLOCKS)) {
			return true;
		}

		boolean set = false;
		while (handStack.getCount() > 0) {
			BlockPos nextPos = Util.getNextLocation(level, beaconPos);
			if (nextPos == null) {
				return !set;
			}

			Block block = level.getBlockState(nextPos).getBlock();
			if (ConfigHandler.dropReplacedBlockTopBeacon) {
				if (!block.equals(Blocks.AIR) && !player.isCreative()) {
					ItemStack replacedStack = Util.getReplacedBlockItem((ServerLevel)level, nextPos, player);
					if (!replacedStack.isEmpty()) {
						level.addFreshEntity(new ItemEntity(level, beaconPos.getX(), beaconPos.getY()+2, beaconPos.getZ(), replacedStack));
					}
				}
			}

			level.setBlockAndUpdate(nextPos, Block.byItem(handStack.getItem()).defaultBlockState());

			if (!player.isCreative()) {
				handStack.shrink(1);
			}

			set = true;
			if (!player.isCrouching()) {
				break;
			}
		}

		return false;
	}

	public static void onBlockBreak(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity) {
		if (level.isClientSide()) {
			return;
		}

		if (!ConfigHandler.breakBeaconBaseBlocks) {
			return;
		}

		if (!state.getBlock().equals(Blocks.BEACON)) {
			return;
		}

		Util.processAllBaseBlocks(level, pos, player.isCreative());
	}
}
