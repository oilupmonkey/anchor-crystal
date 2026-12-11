package hero.bane.herosanchoroptimizer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;

public class HerosAnchorOptimizer implements ClientModInitializer {
	private static Block fakeAnchor;

	@Override
	public void onInitializeClient() {
		registerFakeAnchor();

		// Anchor: show a ghost anchor as soon as you set it off
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			if (!level.isClientSide()) return InteractionResult.PASS;

			BlockPos pos = hit.getBlockPos();
			BlockState state = level.getBlockState(pos);
			if (!state.is(Blocks.RESPAWN_ANCHOR)) return InteractionResult.PASS;

			Minecraft client = Minecraft.getInstance();
			boolean holdingGlowstone = player.getItemInHand(hand).is(Items.GLOWSTONE)
					|| player.getOffhandItem().is(Items.GLOWSTONE);

			if (ping(client) <= 25
					|| player.isShiftKeyDown()
					|| holdingGlowstone
					|| client.hasSingleplayerServer()
					|| state.getValue(RespawnAnchorBlock.CHARGE) == 0
					|| level.dimension() == Level.NETHER) {
				return InteractionResult.PASS;
			}

			level.setBlock(pos, fakeAnchor.defaultBlockState(), 3);
			return InteractionResult.SUCCESS;
		});

		// Crystal: remove it on your screen as soon as you hit it
		AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
			if (level.isClientSide()
					&& entity instanceof EndCrystal
					&& !player.isSpectator()
					&& !player.hasEffect(MobEffects.WEAKNESS)
					&& !Minecraft.getInstance().hasSingleplayerServer()) {
				entity.discard();
			}
			// PASS so the game still sends your hit to the server
			return InteractionResult.PASS;
		});
	}

	private static int ping(Minecraft client) {
		if (client.getConnection() == null || client.player == null) return 26;
		PlayerInfo info = client.getConnection().getPlayerInfo(client.player.getUUID());
		return info != null && info.getLatency() > 0 ? info.getLatency() : 26;
	}

	private static void registerFakeAnchor() {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK,
				Identifier.fromNamespaceAndPath("herosanchoroptimizer", "fake_anchor"));
		BlockBehaviour.Properties properties = BlockBehaviour.Properties.of()
				.setId(key)
				.mapColor(MapColor.NONE)
				.noOcclusion()
				.strength(-1.0F)
				.noLootTable()
				.replaceable()
				.sound(SoundType.POWDER_SNOW);
		fakeAnchor = Registry.register(BuiltInRegistries.BLOCK, key, new Block(properties));
	}
}
