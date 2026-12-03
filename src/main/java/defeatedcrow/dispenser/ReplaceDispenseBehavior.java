package defeatedcrow.dispenser;

import net.minecraft.core.BlockSource;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.world.item.ItemStack;

public class ReplaceDispenseBehavior implements DispenseItemBehavior {

	protected final DispenseItemBehavior original;

	public ReplaceDispenseBehavior(DispenseItemBehavior originalIn) {
		original = originalIn;
	}

	public DispenseItemBehavior getOrigin() {
		return original;
	}

	@Override
	public ItemStack dispense(BlockSource source, ItemStack item) {
		return original.dispense(source, item);
	}

}
