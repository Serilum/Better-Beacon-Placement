package com.serilum.betterbeaconplacement.util;

import com.natamus.collective.functions.BlockFunctions;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import java.util.Iterator;

public class Util {
	public static BlockPos getNextLocation(Level level, BlockPos beaconPos) {
		int x = beaconPos.getX();
		int y = beaconPos.getY();
		int z = beaconPos.getZ();
		
		for (int n = 1; n <= 4; n++) {
			Iterator<BlockPos> layer = BlockPos.betweenClosedStream(x-n, y-n, z-n, x+n, y-n, z+n).iterator();
			BlockPos result = checkIterator(level, layer);
			if (result != null) {
				if (BlockFunctions.isSpecificBlock(Blocks.BEDROCK, level, result)) {
					return null;
				}
				return result;
			}
		}

		return null;
	}

	public static void processAllBaseBlocks(Level level, BlockPos beaconPos, boolean isCreative) {
		int x = beaconPos.getX();
		int y = beaconPos.getY();
		int z = beaconPos.getZ();
		
		for (int n = 1; n <= 4; n++) {
			breakBase(level, beaconPos, BlockPos.betweenClosedStream(x-n, y-n, z-n, x+n, y-n, z+n).iterator(), isCreative);
		}
	}

	public static void breakBase(Level level, BlockPos beaconPos, Iterator<BlockPos> layer, boolean isCreative) {
		while (layer.hasNext()) {
			BlockPos layerPos = layer.next();
			BlockState blockState = level.getBlockState(layerPos);
			if (blockState.is(BlockTags.BEACON_BASE_BLOCKS)) {
				level.setBlockAndUpdate(layerPos, Blocks.AIR.defaultBlockState());
				if (!isCreative) {
					level.addFreshEntity(new ItemEntity(level, beaconPos.getX(), beaconPos.getY()+2, beaconPos.getZ(), new ItemStack(blockState.getBlock(), 1)));
				}
			}
		}
	}

	public static ItemStack getReplacedBlockItem(ServerLevel level, BlockPos pos, Player player) {
		BlockState blockState = level.getBlockState(pos);
		Block block = blockState.getBlock();

		for (ItemStack dropStack : Block.getDrops(blockState, level, pos, level.getBlockEntity(pos), player, ItemStack.EMPTY)) {
			if (dropStack.is(block.asItem())) {
				return dropStack;
			}
		}

		if (dropsWithOtherHalf(blockState)) {
			return ItemStack.EMPTY;
		}

		return new ItemStack(block, 1);
	}

	private static boolean dropsWithOtherHalf(BlockState blockState) {
		if (blockState.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
			return blockState.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF).equals(DoubleBlockHalf.UPPER);
		}

		return blockState.hasProperty(BlockStateProperties.BED_PART) && blockState.getValue(BlockStateProperties.BED_PART).equals(BedPart.FOOT);
	}

	private static BlockPos checkIterator(Level level, Iterator<BlockPos> layer) {
		while (layer.hasNext()) {
			BlockPos layerPos = layer.next();
			BlockState blockState = level.getBlockState(layerPos);
			if (!blockState.is(BlockTags.BEACON_BASE_BLOCKS)) {
				return layerPos.immutable();
			}
		}
		return null;
	}
}
