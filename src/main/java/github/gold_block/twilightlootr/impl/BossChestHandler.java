package github.gold_block.twilightlootr.impl;

import github.gold_block.Config;
import github.gold_block.compat.LootrCompat;
import github.gold_block.registry.ModItems;
import github.gold_block.twilightlootr.block.entity.TFLootrBossChestBlockEntity;
import github.gold_block.twilightlootr.init.TLBlocks;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;
import twilightforest.TFConfig;
import twilightforest.block.TFChestBlock;
import twilightforest.entity.boss.IBossLootBuffer;
import twilightforest.init.TFBlocks;
import twilightforest.init.TFItems;
import twilightforest.loot.TFLootTables;

import java.util.ArrayList;
import java.util.List;

public final class BossChestHandler {

    private static final float BURST_SCEPTER_CHANCE = 0.2F;

    private BossChestHandler() {
    }

    public static void placeBossChest(ServerLevel serverLevel, BlockPos pos, LivingEntity boss, DamageSource cause) {
        ObjectArrayList<ItemStack> stacks = rollBossLoot(serverLevel, boss, cause);
        stacks.removeIf(ItemStack::isEmpty);
        boolean lootr = LootrCompat.isLoaded() && TLBlocks.BOSS_CHEST.isPresent() && Config.twilightLootrEnabled();
        BlockState chest = lootr
                ? TLBlocks.BOSS_CHEST.get().defaultBlockState()
                : TFBlocks.TWILIGHT_OAK_CHEST.get().defaultBlockState();
        if (!serverLevel.setBlock(pos, chest, Block.UPDATE_ALL)) {
            for (ItemStack stack : stacks) {
                Block.popResource(serverLevel, pos.above(), stack);
            }
            return;
        }
        int slots = 27;
        if (serverLevel.getBlockEntity(pos) instanceof Container container) {
            slots = container.getContainerSize();
        }
        List<ItemStack> spread = splitStacksRandomly(stacks, serverLevel.getRandom());
        if (spread.size() > slots) {
            spread.subList(slots, spread.size()).clear();
        }
        if (lootr) {
            if (serverLevel.getBlockEntity(pos) instanceof TFLootrBossChestBlockEntity bossChest) {
                bossChest.setBossItems(NonNullList.of(ItemStack.EMPTY, spread.toArray(new ItemStack[0])));
                return;
            }
        } else if (serverLevel.getBlockEntity(pos) instanceof Container container) {
            for (int i = 0; i < spread.size() && i < container.getContainerSize(); i++) {
                container.setItem(i, spread.get(i));
            }
            container.setChanged();
            return;
        }
        for (ItemStack stack : spread) {
            Block.popResource(serverLevel, pos.above(), stack);
        }
    }

    private static ObjectArrayList<ItemStack> rollBossLoot(ServerLevel serverLevel, LivingEntity boss, DamageSource cause) {
        LootTable table = serverLevel.getServer().getLootData().getLootTable(boss.getLootTable());
        LootParams params = TFLootTables.createLootParams(boss, true, cause).create(LootContextParamSets.ENTITY);
        ObjectArrayList<ItemStack> stacks = table.getRandomItems(params);
        if (ModList.get().isLoaded("goety")) {
            Item scroll = ForgeRegistries.ITEMS.getValue(new ResourceLocation("goety", "floral_scroll"));
            if (scroll != null) {
                stacks.removeIf(stack -> stack.is(scroll));
                stacks.add(new ItemStack(scroll));
            }
        }
        return stacks;
    }

    private static List<ItemStack> splitStacksRandomly(List<ItemStack> stacks, RandomSource random) {
        List<ItemStack> out = new ArrayList<>();
        for (ItemStack stack : stacks) {
            int count = stack.getCount();
            if (count <= 1) {
                out.add(stack.copy());
                continue;
            }
            int pieces = 2 + random.nextInt(Math.min(4, count - 1));
            int remaining = count;
            for (int i = 0; i < pieces; i++) {
                int left = pieces - i - 1;
                int take = (left == 0 || remaining == left) ? 1 : 1 + random.nextInt(remaining - left);
                ItemStack part = stack.copy();
                part.setCount(take);
                out.add(part);
                remaining -= take;
            }
        }
        return out;
    }

    public static boolean convertExistingChest(ServerLevel serverLevel, BlockPos pos, BlockState before,
                                               @Nullable ResourceLocation lootTable, long seed, boolean lichChest) {
        boolean convert = LootrCompat.isLoaded() && TLBlocks.BOSS_CHEST.isPresent()
                && Config.twilightLootrEnabled() && TFConfig.COMMON_CONFIG.bossDropChests.get();
        if (!convert) {
            return !lichChest || replaceScepterInChest(serverLevel, pos, before);
        }
        if (!serverLevel.isLoaded(pos)) {
            return false;
        }

        BlockState current = serverLevel.getBlockState(pos);
        if (current.equals(before)) {
            return false;
        }
        if (!(current.getBlock() instanceof TFChestBlock)
                || !(serverLevel.getBlockEntity(pos) instanceof Container container)) {
            return true;
        }

        NonNullList<ItemStack> backup = NonNullList.create();
        for (int i = 0; i < container.getContainerSize() && i < IBossLootBuffer.CONTAINER_SIZE; i++) {
            ItemStack stack = container.getItem(i);
            if (!stack.isEmpty()) {
                backup.add(stack.copy());
            }
            container.setItem(i, ItemStack.EMPTY);
        }

        if (lichChest) {
            replaceScepter(backup, serverLevel.getRandom());
        }

        BlockState chest = TLBlocks.BOSS_CHEST.get().defaultBlockState()
                .setValue(ChestBlock.FACING, current.getValue(ChestBlock.FACING));
        if (serverLevel.setBlock(pos, chest, Block.UPDATE_ALL)
                && serverLevel.getBlockEntity(pos) instanceof TFLootrBossChestBlockEntity bossChest) {
            bossChest.setBossItems(lootTable == null ? backup : NonNullList.create());
            if (lootTable != null) {
                bossChest.setLootTable(lootTable, seed);
            }
        } else {
            for (ItemStack stack : backup) {
                Block.popResource(serverLevel, pos, stack);
            }
        }
        return true;
    }

    private static boolean replaceScepterInChest(ServerLevel serverLevel, BlockPos pos, BlockState before) {
        if (!serverLevel.isLoaded(pos) || serverLevel.getBlockState(pos).equals(before)) {
            return false;
        }
        if (!(serverLevel.getBlockEntity(pos) instanceof Container container)) {
            return true;
        }

        NonNullList<ItemStack> items = NonNullList.withSize(container.getContainerSize(), ItemStack.EMPTY);
        for (int i = 0; i < items.size(); i++) {
            items.set(i, container.getItem(i));
        }
        replaceScepter(items, serverLevel.getRandom());
        for (int i = 0; i < items.size(); i++) {
            container.setItem(i, items.get(i));
        }
        container.setChanged();
        return true;
    }

    private static void replaceScepter(NonNullList<ItemStack> items, RandomSource random) {
        for (int i = 0; i < items.size(); i++) {
            if (isScepter(items.get(i))) {
                if (random.nextFloat() < BURST_SCEPTER_CHANCE) {
                    items.set(i, new ItemStack(ModItems.BURST_SCEPTER.get()));
                }
                return;
            }
        }
    }

    private static boolean isScepter(ItemStack stack) {
        return stack.is(TFItems.TWILIGHT_SCEPTER.get())
                || stack.is(TFItems.LIFEDRAIN_SCEPTER.get())
                || stack.is(TFItems.ZOMBIE_SCEPTER.get())
                || stack.is(TFItems.FORTIFICATION_SCEPTER.get());
    }
}
