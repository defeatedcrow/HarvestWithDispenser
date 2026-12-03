package defeatedcrow.dispenser;

import java.util.ArrayList;
import java.util.List;

import com.google.common.collect.Lists;

import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockSource;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.MelonBlock;
import net.minecraft.world.level.block.PumpkinBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;

public class DispenseShears extends ReplaceDispenseBehavior {

	public DispenseShears(DispenseItemBehavior originalIn) {
		super(originalIn);
	}

	private final DefaultDispenseItemBehavior dispenseBehavior = new DefaultDispenseItemBehavior();

	@Override
	public ItemStack dispense(BlockSource source, ItemStack item) {
		int round = getShearsTier(item);
		if (round > 0 && harvestCrop(source, item, round)) {
			BlockPos pos = source.getPos().relative(source.getBlockState().getValue(DispenserBlock.FACING));
			if (!source.getLevel().isClientSide)
				source.getLevel().gameEvent((Entity) null, GameEvent.SHEAR, pos);
		}
		return original instanceof DefaultDispenseItemBehavior && !(original instanceof OptionalDispenseItemBehavior) ? item : super.dispense(source, item);
	}

	private int getShearsTier(ItemStack stack) {
		if (stack.isEmpty())
			return 0;
		if (stack.is(DispenserHervestDC.HARVEST_T1))
			return 1;
		else if (stack.is(DispenserHervestDC.HARVEST_T2))
			return 2;
		else if (stack.is(DispenserHervestDC.HARVEST_T3))
			return 3;
		else if (stack.is(DispenserHervestDC.HARVEST_T4))
			return 4;
		else if (stack.is(Tags.Items.SHEARS))
			return 2;
		else
			return 0;
	}

	private boolean harvestCrop(BlockSource source, ItemStack stack, int r) {
		ServerLevel level = source.getLevel();
		Direction face = source.getBlockState().getValue(DispenserBlock.FACING);
		BlockPos pos = source.getPos();
		int range = r;
		ItemStack tool = stack.copy();
		int fortune = EnchantmentHelper.getTagEnchantmentLevel(Enchantments.BLOCK_FORTUNE, stack);

		boolean success = false;
		IItemHandler inv = null;
		for (Direction f : Direction.values()) {
			if (level.getBlockEntity(pos.relative(f)) != null && !(level.getBlockEntity(pos.relative(f)) instanceof DispenserBlockEntity)) {
				inv = level.getBlockEntity(pos.relative(f)).getCapability(ForgeCapabilities.ITEM_HANDLER, f.getOpposite()).map(handler -> handler).orElse(null);
				break;
			}
		}

		BlockPos pos2 = pos.relative(face, range + 1);
		for (int x = pos2.getX() - range; x <= pos2.getX() + range; x++) {
			for (int z = pos2.getZ() - range; z <= pos2.getZ() + range; z++) {
				for (int y = pos2.getY() + 2; y >= pos2.getY() - 2; y--) {
					BlockPos p2 = new BlockPos(x, y, z);
					BlockState s2 = level.getBlockState(p2);

					List<ItemStack> list = new ArrayList<>();

					if (DispenserHervestDC.loadedHaC && HaCPlugin.isHarvestableCrop(s2)) {
						//DispenserHervestDC.LOGGER.info("hac_plugin");
						List<ItemStack> ret = HaCPlugin.getHarvest(s2, fortune);
						if (!ret.isEmpty()) {
							list.addAll(ret);
							level.setBlock(p2, HaCPlugin.setGroundState(s2), 2);
						}
					} else if (DispenserHervestDC.loadedAgri && AgriPlugin.isHarvestableCrop(level, p2)) {
						//DispenserHervestDC.LOGGER.info("agricraft_plugin");
						List<ItemStack> ret = Lists.newArrayList();
						if (AgriPlugin.getHarvest(level, p2, ret) && !ret.isEmpty()) {
							list.addAll(ret);
						}
					} else if (canHarvestVanilla(s2, level, p2)) {
						if (s2.getBlock() instanceof CropBlock crop) {
							list.addAll(getHarvestCrops(s2, level, p2, tool));
							level.setBlock(p2, getInitState(s2, level, p2), 3);
						} else if (s2.getBlock() instanceof CactusBlock || s2.getBlock() instanceof SugarCaneBlock || s2.getBlock() instanceof BambooStalkBlock) {
							NonNullList<BlockPos> l = getTopAndBottom(level, p2, s2.getBlock());
							list.addAll(getHarvestReeds(s2, level, p2, tool, l, s2.getBlock()));
						} else if (s2.getBlock() instanceof PumpkinBlock || s2.getBlock() instanceof MelonBlock) {
							list.addAll(getHarvestCrops(s2, level, p2, tool));
							level.setBlock(p2, Blocks.AIR.defaultBlockState(), 3);
						} else if (!s2.is(BlockTags.DIRT) && !(s2.getBlock() instanceof StemBlock) && s2.getBlock() instanceof BonemealableBlock crop) {
							list.addAll(getHarvestCrops(s2, level, p2, tool));
							level.setBlock(p2, getInitState(s2, level, p2), 3);
						}
					} else if (s2.getBlock() instanceof SweetBerryBushBlock crop && s2.getValue(BlockStateProperties.AGE_3) == 3) {
						list.addAll(getHarvestCrops(s2, level, p2, tool));
						level.setBlock(p2, s2.setValue(BlockStateProperties.AGE_3, 0), 3);
					}

					if (!list.isEmpty()) {
						success = true;
						for (ItemStack c1 : list) {
							ItemStack ret = ItemStack.EMPTY;
							if (inv != null) {
								int slot = 0;
								while (slot < inv.getSlots()) {
									ret = inv.insertItem(slot, c1, false);
									if (ret.isEmpty()) {
										break;
									} else {
										slot++;
									}
								}
							} else {
								ret = c1;
							}
							if (!ret.isEmpty()) {
								ItemEntity drop = new ItemEntity(level, pos.relative(face).getX() + 0.5D, pos.relative(face).getY() + 0.5D, pos.relative(face).getZ() + 0.5D, ret);
								level.addFreshEntity(drop);
							}
						}
					}
				}
			}
		}

		if (success) {
			if (stack.hurt(1, level.getRandom(), null)) {
				stack.setCount(0);
			}
			return true;
		}

		return false;

	}

	public boolean canHarvestVanilla(BlockState state, ServerLevel world, BlockPos pos) {
		if (state.getBlock() instanceof CropBlock crop) {
			return crop.isMaxAge(state);
		} else if (state.getBlock() instanceof CactusBlock || state.getBlock() instanceof SugarCaneBlock || state.getBlock() instanceof BambooStalkBlock || state.getBlock() instanceof PumpkinBlock
		    || state.getBlock() instanceof MelonBlock) {
			return true;
		} else if (!state.is(BlockTags.DIRT) && !(state.getBlock() instanceof StemBlock) && state.getBlock() instanceof BonemealableBlock crop) {
			return isMaxAge(state, world, pos);
		}
		return false;
	}

	public List<ItemStack> getHarvestCrops(BlockState state, ServerLevel world, BlockPos pos, ItemStack tool) {
		List<ItemStack> list = new ArrayList<>(Block.getDrops(state, world, pos, world.getBlockEntity(pos), null, tool.copy()));
		return list;
	}

	public List<ItemStack> getHarvestReeds(BlockState state, ServerLevel world, BlockPos pos, ItemStack tool, NonNullList<BlockPos> l, Block target) {
		List<ItemStack> list = new ArrayList<>();
		int h = l.get(1).getY() - l.get(0).getY();
		if (h > 0) {
			for (int i = 0; i < h; i++) {
				BlockPos p2 = l.get(1).below(i);
				if (world.getBlockState(p2).is(target)) {
					list.addAll(Block.getDrops(state, world, p2, world.getBlockEntity(p2), null, tool.copy()));
					world.setBlock(p2, Blocks.AIR.defaultBlockState(), 2);
				}
			}
		}
		return list;
	}

	private boolean isMaxAge(BlockState state, ServerLevel world, BlockPos pos) {
		if (state.hasProperty(BlockStateProperties.AGE_1)) {
			return state.getValue(BlockStateProperties.AGE_1) == 1;
		} else if (state.hasProperty(BlockStateProperties.AGE_2)) {
			return state.getValue(BlockStateProperties.AGE_2) == 2;
		} else if (state.hasProperty(BlockStateProperties.AGE_3)) {
			return state.getValue(BlockStateProperties.AGE_3) == 3;
		} else if (state.hasProperty(BlockStateProperties.AGE_4)) {
			return state.getValue(BlockStateProperties.AGE_4) == 4;
		} else if (state.hasProperty(BlockStateProperties.AGE_5)) {
			return state.getValue(BlockStateProperties.AGE_5) == 5;
		} else if (state.hasProperty(BlockStateProperties.AGE_7)) {
			return state.getValue(BlockStateProperties.AGE_7) == 7;
		} else if (state.hasProperty(BlockStateProperties.AGE_15)) {
			return state.getValue(BlockStateProperties.AGE_15) == 15;
		} else if (state.hasProperty(BlockStateProperties.AGE_25)) {
			return state.getValue(BlockStateProperties.AGE_25) == 25;
		} else if (state.getBlock() instanceof BonemealableBlock crop) {
			return !crop.isValidBonemealTarget(world, pos, state, false);
		} else {
			return false;
		}
	}

	public BlockState getInitState(BlockState state, ServerLevel world, BlockPos pos) {
		List<ItemStack> list = new ArrayList<>();
		if (state.hasProperty(BlockStateProperties.AGE_1)) {
			return state.setValue(BlockStateProperties.AGE_1, 0);
		} else if (state.hasProperty(BlockStateProperties.AGE_2)) {
			return state.setValue(BlockStateProperties.AGE_2, 0);
		} else if (state.hasProperty(BlockStateProperties.AGE_3)) {
			return state.setValue(BlockStateProperties.AGE_3, 0);
		} else if (state.hasProperty(BlockStateProperties.AGE_4)) {
			return state.setValue(BlockStateProperties.AGE_4, 0);
		} else if (state.hasProperty(BlockStateProperties.AGE_5)) {
			return state.setValue(BlockStateProperties.AGE_5, 0);
		} else if (state.hasProperty(BlockStateProperties.AGE_7)) {
			return state.setValue(BlockStateProperties.AGE_7, 0);
		} else if (state.hasProperty(BlockStateProperties.AGE_15)) {
			return state.setValue(BlockStateProperties.AGE_15, 0);
		} else if (state.hasProperty(BlockStateProperties.AGE_25)) {
			return state.setValue(BlockStateProperties.AGE_25, 0);
		} else if (state.getBlock() instanceof CactusBlock || state.getBlock() instanceof SugarCaneBlock || state.getBlock() instanceof BambooStalkBlock) {
			NonNullList<BlockPos> l = getTopAndBottom(world, pos, state.getBlock());
			int h = l.get(1).getY() - l.get(0).getY();
			if (h > 0) {
				BlockPos top = l.get(1);
				for (int i = 0; i < h; i++) {
					world.setBlock(top.below(i), Blocks.AIR.defaultBlockState(), 2);
				}
			}
			if (pos.getY() == l.get(0).getY()) {
				return state;
			} else {
				return Blocks.AIR.defaultBlockState();
			}
		} else if (!(state.getBlock() instanceof StemBlock) && state.getBlock() instanceof BonemealableBlock) {
			return state.getBlock().defaultBlockState();
		}
		return state.getBlock().defaultBlockState();
	}

	public static NonNullList<BlockPos> getTopAndBottom(ServerLevel world, BlockPos pos, Block target) {
		NonNullList<BlockPos> ret = NonNullList.withSize(2, pos);
		// 頂点の検索
		BlockPos p2 = pos;
		int y1 = 0;
		for (int i = 0; pos.getY() + i < 254; i++) {
			BlockState ud = world.getBlockState(p2.above(i));
			BlockState up = world.getBlockState(p2.above(i + 1));
			if (ud.getBlock() == target && up.getBlock() == target) {
				y1 = i + 1;
			} else {
				break;
			}
		}
		int y2 = 0;
		for (int i = 0; pos.getY() - i > 1; i++) {
			BlockState ud = world.getBlockState(p2.below(i + 1));
			BlockState up = world.getBlockState(p2.below(i));
			if (ud.getBlock() == target && up.getBlock() == target) {
				y2 = i + 1;
			} else {
				break;
			}
		}
		ret.set(0, pos.below(y2));
		ret.set(1, pos.above(y1));
		return ret;
	}

}
