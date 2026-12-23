package com.example.randomdrops;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Mod.EventBusSubscriber(modid = RandomDropsMod.MOD_ID)
public class RandomDropHandler {

    private static final Random RANDOM = new Random();
    private static List<Item> allItems;

    private static List<Item> getAllItems() {
        if (allItems == null) {
            allItems = new ArrayList<>();
            for (Item item : ForgeRegistries.ITEMS) {
                if (item != Items.AIR) {
                    allItems.add(item);
                }
            }
        }
        return allItems;
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (event.getPlayer() != null && event.getPlayer().isCreative()) return;

        BlockPos pos = event.getPos();
        event.setCanceled(true);
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);

        List<Item> items = getAllItems();
        if (items.isEmpty()) return;

        int dropCount = 1 + RANDOM.nextInt(3);

        for (int i = 0; i < dropCount; i++) {
            Item randomItem = items.get(RANDOM.nextInt(items.size()));
            int stackSize = 1 + RANDOM.nextInt(Math.min(64, randomItem.getMaxStackSize()));
            ItemStack stack = new ItemStack(randomItem, stackSize);

            ItemEntity itemEntity = new ItemEntity(
                level,
                pos.getX() + 0.5,
                pos.getY() + 0.5,
                pos.getZ() + 0.5,
                stack
            );

            itemEntity.setDeltaMovement(
                (RANDOM.nextDouble() - 0.5) * 0.1,
                RANDOM.nextDouble() * 0.2 + 0.1,
                (RANDOM.nextDouble() - 0.5) * 0.1
            );

            level.addFreshEntity(itemEntity);
        }
    }
}
