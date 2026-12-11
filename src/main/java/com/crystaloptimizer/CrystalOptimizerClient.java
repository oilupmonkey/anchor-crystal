package com.crystaloptimizer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.Items;

public class CrystalOptimizerClient implements ClientModInitializer {
	private boolean shouldSwitchToCrystal = false;
	private int crystalSlot = -1;

	@Override
	public void onInitializeClient() {
		ClientTickEvents.START_CLIENT_TICK.register(client -> {
			if (shouldSwitchToCrystal && crystalSlot != -1 && client.player != null) {
				client.player.getInventory().setSelectedSlot(crystalSlot);
				shouldSwitchToCrystal = false;
				crystalSlot = -1;
			}
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			LocalPlayer player = client.player;
			if (player == null) return;

			if (player.getMainHandItem().getItem() == Items.OBSIDIAN) {
				int slot = findEndCrystalInHotbar(player);
				if (slot != -1 && player.swinging) {
					crystalSlot = slot;
					shouldSwitchToCrystal = true;
				}
			}
		});
	}

	private int findEndCrystalInHotbar(LocalPlayer player) {
		for (int i = 0; i < 9; i++) {
			if (player.getInventory().getItem(i).getItem() == Items.END_CRYSTAL) {
				return i;
			}
		}
		return -1;
	}
}
