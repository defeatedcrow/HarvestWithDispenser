package defeatedcrow.dispenser;

import java.util.ArrayList;
import java.util.List;

import defeatedcrow.hac.api.crop.IClimateCrop;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class HaCPlugin {

	/* crop */

	public static boolean isHaCCrop(BlockState state) {
		if (DispenserHervestDC.loadedHaC && state.getBlock() instanceof IClimateCrop crop) {
			return true;
		}
		return false;
	}

	public static boolean isHarvestableCrop(BlockState state) {
		if (DispenserHervestDC.loadedHaC && state.getBlock() instanceof IClimateCrop crop) {
			return crop.canHarvest(state);
		}
		return false;
	}

	public static List<ItemStack> getHarvest(BlockState state, int fortune) {
		List<ItemStack> ret = new ArrayList<>();
		if (DispenserHervestDC.loadedHaC && state.getBlock() instanceof IClimateCrop crop) {
			ret.addAll(crop.getCropItems(state, fortune));
		}
		return ret;
	}

	public static BlockState setGroundState(BlockState state) {
		if (DispenserHervestDC.loadedHaC && state.getBlock() instanceof IClimateCrop crop) {
			return crop.getHarvestedState(state);
		}
		return state;
	}
}
