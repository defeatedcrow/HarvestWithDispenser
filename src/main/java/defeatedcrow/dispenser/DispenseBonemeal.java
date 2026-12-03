package defeatedcrow.dispenser;

import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockSource;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;

public class DispenseBonemeal extends ReplaceDispenseBehavior {

	public DispenseBonemeal(DispenseItemBehavior originalIn) {
		super(originalIn);
	}

	private final DefaultDispenseItemBehavior dispenseBehavior = new DefaultDispenseItemBehavior();

	@Override
	public ItemStack dispense(BlockSource source, ItemStack item) {
		if (!item.isEmpty() && item.is(DispenserHervestDC.BONEMEAL_ITEMS) && applyBonemeal(source)) {
			BlockPos pos = source.getPos().relative(source.getBlockState().getValue(DispenserBlock.FACING));
			if (!source.getLevel().isClientSide)
				source.getLevel().levelEvent(1505, pos, 0);
			item.shrink(1);
			return item;
		} else {
			return super.dispense(source, item);
		}
	}

	private boolean applyBonemeal(BlockSource source) {
		ServerLevel level = source.getLevel();
		Direction face = source.getBlockState().getValue(DispenserBlock.FACING);
		BlockPos pos = source.getPos();
		boolean success = false;

		BlockPos pos2 = pos.relative(face, 3);
		for (int x = pos2.getX() - 2; x <= pos2.getX() + 2; x++) {
			for (int z = pos2.getZ() - 2; z <= pos2.getZ() + 2; z++) {
				BlockPos p = new BlockPos(x, pos2.getY(), z);
				BlockState s = level.getBlockState(p);

				if (s.getBlock() instanceof BonemealableBlock crop) {
					if (crop.isValidBonemealTarget(level, p, s, false) && crop.isBonemealSuccess(level, level.getRandom(), p, s)) {
						crop.performBonemeal(level, level.getRandom(), p, s);
						success = true;
					}
				}
			}
		}
		if (success) {
			return true;
		}
		return false;
	}

}