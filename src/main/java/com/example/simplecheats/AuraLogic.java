package com.example.simplecheats;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/**
 * Crystal Aura ve Anchor Aura. Tek oyunculuda dusman moblara; Anarchy Modu aciksa oyunculara da.
 * Patlamalar seni de vurur: God Mode'u (Z) ac. Crystal Aura icin hotbar'da obsidyen yerlestirilmis
 * zemin + End Crystal, Anchor Aura icin Respawn Anchor + Glowstone gerekir.
 */
public final class AuraLogic {
	private static int cooldown = 0;

	private AuraLogic() {}

	/** En yakin hedef: dusman moblar; Anarchy Modu aciksa diger oyuncular da. */
	public static LivingEntity findTarget(MinecraftClient c, ClientPlayerEntity p, double range) {
		boolean players = SimpleCheatsClient.isAnarchy();
		LivingEntity best = null;
		double bestDist = Double.MAX_VALUE;
		for (LivingEntity m : c.world.getEntitiesByClass(
				LivingEntity.class, p.getBoundingBox().expand(range),
				e -> e != p && e.isAlive() && (e instanceof HostileEntity || (players && e instanceof PlayerEntity)))) {
			double d = p.squaredDistanceTo(m);
			if (d < bestDist) {
				bestDist = d;
				best = m;
			}
		}
		return best;
	}

	private static int findHotbarSlot(ClientPlayerEntity p, Item item) {
		for (int i = 0; i < 9; i++) {
			if (p.getInventory().getStack(i).isOf(item)) {
				return i;
			}
		}
		return -1;
	}

	/** Glowstone veya Anchor olmayan ilk hotbar yuvasi (anchor'u patlatmak icin). */
	private static int findNeutralSlot(ClientPlayerEntity p) {
		for (int i = 0; i < 9; i++) {
			ItemStack s = p.getInventory().getStack(i);
			if (!s.isOf(Items.GLOWSTONE) && !s.isOf(Items.RESPAWN_ANCHOR)) {
				return i;
			}
		}
		return -1;
	}

	private static void useBlock(MinecraftClient c, ClientPlayerEntity p, int slot, BlockPos pos) {
		p.getInventory().selectedSlot = slot;
		BlockHitResult hit = new BlockHitResult(Vec3d.ofCenter(pos).add(0, 0.5, 0), Direction.UP, pos, false);
		c.interactionManager.interactBlock(p, Hand.MAIN_HAND, hit);
		p.swingHand(Hand.MAIN_HAND);
	}

	public static void crystalAura(MinecraftClient c, ClientPlayerEntity p) {
		if (c.interactionManager == null || cooldown-- > 0) {
			return;
		}
		LivingEntity target = findTarget(c, p, 8.0);
		if (target == null) {
			return;
		}

		// 1) Hedefin yakinindaki crystal'i patlat
		for (EndCrystalEntity crystal : c.world.getEntitiesByClass(
				EndCrystalEntity.class, p.getBoundingBox().expand(4.0), e -> e.isAlive())) {
			if (p.squaredDistanceTo(crystal) <= 12.25 && crystal.squaredDistanceTo(target) <= 36.0) {
				c.interactionManager.attackEntity(p, crystal);
				p.swingHand(Hand.MAIN_HAND);
				cooldown = 2;
				return;
			}
		}

		// 2) Yoksa hedefin yakinindaki obsidyen/bedrock uzerine crystal koy
		int slot = findHotbarSlot(p, Items.END_CRYSTAL);
		if (slot < 0) {
			return;
		}
		BlockPos base = target.getBlockPos();
		BlockPos best = null;
		double bestDist = Double.MAX_VALUE;
		for (int dx = -3; dx <= 3; dx++) {
			for (int dy = -2; dy <= 1; dy++) {
				for (int dz = -3; dz <= 3; dz++) {
					BlockPos pos = base.add(dx, dy, dz);
					BlockState state = c.world.getBlockState(pos);
					if (!state.isOf(Blocks.OBSIDIAN) && !state.isOf(Blocks.BEDROCK)) {
						continue;
					}
					if (!c.world.getBlockState(pos.up()).isAir() || !c.world.getBlockState(pos.up(2)).isAir()) {
						continue;
					}
					if (p.squaredDistanceTo(Vec3d.ofCenter(pos)) > 12.25) {
						continue;
					}
					double d = pos.getSquaredDistance(base);
					if (d < bestDist) {
						bestDist = d;
						best = pos;
					}
				}
			}
		}
		if (best != null) {
			useBlock(c, p, slot, best);
			cooldown = 3;
		}
	}

	public static void anchorAura(MinecraftClient c, ClientPlayerEntity p) {
		if (c.interactionManager == null || cooldown-- > 0) {
			return;
		}
		LivingEntity target = findTarget(c, p, 8.0);
		if (target == null) {
			return;
		}
		BlockPos pp = p.getBlockPos();
		BlockPos tp = target.getBlockPos();

		// 1) Yakinda anchor varsa: sarj et, doluysa patlat
		for (int dx = -4; dx <= 4; dx++) {
			for (int dy = -3; dy <= 3; dy++) {
				for (int dz = -4; dz <= 4; dz++) {
					BlockPos pos = pp.add(dx, dy, dz);
					BlockState state = c.world.getBlockState(pos);
					if (!state.isOf(Blocks.RESPAWN_ANCHOR)) {
						continue;
					}
					if (p.squaredDistanceTo(Vec3d.ofCenter(pos)) > 20.25 || pos.getSquaredDistance(tp) > 25.0) {
						continue;
					}
					int charges = state.get(RespawnAnchorBlock.CHARGES);
					int slot = (charges == 0) ? findHotbarSlot(p, Items.GLOWSTONE) : findNeutralSlot(p);
					if (slot < 0) {
						return;
					}
					useBlock(c, p, slot, pos);
					cooldown = 3;
					return;
				}
			}
		}

		// 2) Yoksa hedefin yakinina anchor koy
		int anchorSlot = findHotbarSlot(p, Items.RESPAWN_ANCHOR);
		if (anchorSlot < 0) {
			return;
		}
		BlockPos best = null;
		double bestDist = Double.MAX_VALUE;
		for (int dx = -3; dx <= 3; dx++) {
			for (int dy = -2; dy <= 1; dy++) {
				for (int dz = -3; dz <= 3; dz++) {
					BlockPos pos = tp.add(dx, dy, dz);
					BlockState state = c.world.getBlockState(pos);
					if (!state.isSolidBlock(c.world, pos) || !c.world.getBlockState(pos.up()).isAir()) {
						continue;
					}
					if (p.squaredDistanceTo(Vec3d.ofCenter(pos)) > 12.25) {
						continue;
					}
					double d = pos.getSquaredDistance(tp);
					if (d < bestDist) {
						bestDist = d;
						best = pos;
					}
				}
			}
		}
		if (best != null) {
			useBlock(c, p, anchorSlot, best);
			cooldown = 3;
		}
	}
}
