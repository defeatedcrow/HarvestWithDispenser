package defeatedcrow.dispenser;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public class AgriPlugin {

	public static boolean isHarvestableCrop(Level level, BlockPos pos) {
		BlockEntity tile = level.getBlockEntity(pos);
		if (tile instanceof com.agricraft.agricraft.api.crop.AgriCrop crop) {
			return crop.hasPlant() && crop.canBeHarvested();
		}
		return false;
	}

	public static boolean getHarvest(Level level, BlockPos pos, List<ItemStack> list) {
		BlockEntity tile = level.getBlockEntity(pos);
		if (tile instanceof com.agricraft.agricraft.api.crop.AgriCrop crop) {
			return crop.harvest(list::add, null);
		}
		return false;
	}

}
