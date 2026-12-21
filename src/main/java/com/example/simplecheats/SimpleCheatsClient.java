package com.example.simplecheats;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * Simple Cheats - tek oyunculu + anarchy modu.
 *
 * Komutlu ozellikler (God Mode, Hiz, Ucma...) komut/op gerektirir: tek oyunculuda veya kendi sunucunda.
 * "Istemci" ozellikleri (ESP, Fullbright, Fly, Hiz) op gerektirmez.
 * Auralar ve istemci ozellikleri, tek oyunculuda veya "Anarchy Modu" acikken calisir.
 * Sunucu anti-cheat'ini atlatan hicbir sey YOKTUR: bazi sunucularda hareket geri cekilir ya da atilirsin.
 */
public class SimpleCheatsClient implements ClientModInitializer {

	public static final List<Feature> FEATURES = new ArrayList<>();
	private static Feature killAuraFeature;
	private static Feature crystalAuraFeature;
	private static Feature anchorAuraFeature;
	private static Feature espFeature;
	private static Feature fullbrightFeature;
	private static Feature flyFeature;
	private static Feature speedFeature;
	private static Feature anarchyFeature;
	private static KeyBinding menuKey;
	private static boolean fullbrightApplied = false;

	public static class Feature {
		public final String name;
		public final KeyBinding key;
		public final String[] onCommands;
		public final String[] offCommands;
		/** true ise sadece tek oyunculuda VEYA Anarchy Modu aciksa calisir */
		public final boolean restricted;
		public boolean enabled = false;

		Feature(String name, int glfwKey, boolean restricted, String[] on, String[] off) {
			this.name = name;
			this.key = KeyBindingHelper.registerKeyBinding(
					new KeyBinding("Hile: " + name, InputUtil.Type.KEYSYM, glfwKey, "key.categories.misc"));
			this.onCommands = on;
			this.offCommands = off;
			this.restricted = restricted;
		}
	}

	public static boolean isAnarchy() {
		return anarchyFeature != null && anarchyFeature.enabled;
	}

	public static boolean isEspOn() {
		return espFeature != null && espFeature.enabled;
	}

	private static boolean allowed(MinecraftClient client) {
		return client.isInSingleplayer() || isAnarchy();
	}

	public static void toggle(Feature f) {
		MinecraftClient client = MinecraftClient.getInstance();
		ClientPlayerEntity player = client.player;
		if (player == null) {
			return;
		}
		if (f.restricted && !allowed(client)) {
			player.sendMessage(Text.literal(f.name + ": sadece tek oyunculuda veya Anarchy Modu aciksa"), true);
			return;
		}
		f.enabled = !f.enabled;
		for (String cmd : (f.enabled ? f.onCommands : f.offCommands)) {
			player.networkHandler.sendChatCommand(cmd);
		}
		player.sendMessage(Text.literal(f.name + ": " + (f.enabled ? "ACIK" : "KAPALI")), true);
	}

	@Override
	public void onInitializeClient() {
		// --- Komutlu ozellikler (op / hileler acik dunya gerekir) ---
		FEATURES.add(new Feature("God Mode", GLFW.GLFW_KEY_Z, false,
				new String[]{
						"effect give @s minecraft:resistance infinite 4 true",
						"effect give @s minecraft:regeneration infinite 4 true",
						"effect give @s minecraft:saturation infinite 0 true",
						"effect give @s minecraft:fire_resistance infinite 0 true",
						"effect give @s minecraft:water_breathing infinite 0 true"},
				new String[]{
						"effect clear @s minecraft:resistance",
						"effect clear @s minecraft:regeneration",
						"effect clear @s minecraft:saturation",
						"effect clear @s minecraft:fire_resistance",
						"effect clear @s minecraft:water_breathing"}));

		FEATURES.add(new Feature("Super Hiz (komut)", GLFW.GLFW_KEY_X, false,
				new String[]{"effect give @s minecraft:speed infinite 5 true"},
				new String[]{"effect clear @s minecraft:speed"}));

		FEATURES.add(new Feature("Gece Gorusu (komut)", GLFW.GLFW_KEY_C, false,
				new String[]{"effect give @s minecraft:night_vision infinite 0 true"},
				new String[]{"effect clear @s minecraft:night_vision"}));

		FEATURES.add(new Feature("Super Ziplama", GLFW.GLFW_KEY_V, false,
				new String[]{"effect give @s minecraft:jump_boost infinite 5 true"},
				new String[]{"effect clear @s minecraft:jump_boost"}));

		FEATURES.add(new Feature("Ucma (komut)", GLFW.GLFW_KEY_B, false,
				new String[]{"gamemode creative"},
				new String[]{"gamemode survival"}));

		FEATURES.add(new Feature("Hizli Kazma", GLFW.GLFW_KEY_N, false,
				new String[]{"effect give @s minecraft:haste infinite 5 true"},
				new String[]{"effect clear @s minecraft:haste"}));

		// --- Istemci ozellikleri (op gerekmez) ---
		anarchyFeature = new Feature("Anarchy Modu", GLFW.GLFW_KEY_RIGHT_CONTROL, false, new String[0], new String[0]);
		FEATURES.add(anarchyFeature);

		espFeature = new Feature("ESP", GLFW.GLFW_KEY_G, true, new String[0], new String[0]);
		FEATURES.add(espFeature);

		fullbrightFeature = new Feature("Fullbright", GLFW.GLFW_KEY_Y, true, new String[0], new String[0]);
		FEATURES.add(fullbrightFeature);

		flyFeature = new Feature("Fly (istemci)", GLFW.GLFW_KEY_R, true, new String[0], new String[0]);
		FEATURES.add(flyFeature);

		speedFeature = new Feature("Hiz (istemci)", GLFW.GLFW_KEY_H, true, new String[0], new String[0]);
		FEATURES.add(speedFeature);

		killAuraFeature = new Feature("Kill Aura", GLFW.GLFW_KEY_M, true, new String[0], new String[0]);
		FEATURES.add(killAuraFeature);

		crystalAuraFeature = new Feature("Crystal Aura", GLFW.GLFW_KEY_K, true, new String[0], new String[0]);
		FEATURES.add(crystalAuraFeature);

		anchorAuraFeature = new Feature("Anchor Aura", GLFW.GLFW_KEY_U, true, new String[0], new String[0]);
		FEATURES.add(anchorAuraFeature);

		menuKey = KeyBindingHelper.registerKeyBinding(
				new KeyBinding("Hile: Mod Menusu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "key.categories.misc"));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			ClientPlayerEntity player = client.player;
			if (player == null || client.world == null) {
				return;
			}

			while (menuKey.wasPressed()) {
				client.setScreen(new CheatMenuScreen());
			}
			for (Feature f : FEATURES) {
				while (f.key.wasPressed()) {
					toggle(f);
				}
			}

			// Sunucuya girince kisitli ozellikler (Anarchy Modu kapaliysa) kapanir
			if (!allowed(client)) {
				for (Feature f : FEATURES) {
					if (f.restricted) {
						f.enabled = false;
					}
				}
			}

			applyFullbright(player);

			if (flyFeature.enabled) {
				runFly(client, player);
			} else if (speedFeature.enabled) {
				runSpeed(client, player);
			}
			if (killAuraFeature.enabled) {
				runKillAura(client, player);
			}
			if (crystalAuraFeature.enabled) {
				AuraLogic.crystalAura(client, player);
			}
			if (anchorAuraFeature.enabled) {
				AuraLogic.anchorAura(client, player);
			}
		});
	}

	private static void applyFullbright(ClientPlayerEntity player) {
		if (fullbrightFeature.enabled) {
			if (!player.hasStatusEffect(StatusEffects.NIGHT_VISION)) {
				player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, -1, 0, false, false));
			}
			fullbrightApplied = true;
		} else if (fullbrightApplied) {
			player.removeStatusEffect(StatusEffects.NIGHT_VISION);
			fullbrightApplied = false;
		}
	}

	/** Basili tuslara gore yatay hareket yonu (x, z); tus yoksa (0,0). */
	private static double[] moveDirection(GameOptions o, ClientPlayerEntity player) {
		double yaw = Math.toRadians(player.getYaw());
		double fx = -Math.sin(yaw);
		double fz = Math.cos(yaw);
		double rx = -Math.cos(yaw);
		double rz = -Math.sin(yaw);
		double x = 0;
		double z = 0;
		if (o.forwardKey.isPressed()) { x += fx; z += fz; }
		if (o.backKey.isPressed()) { x -= fx; z -= fz; }
		if (o.rightKey.isPressed()) { x += rx; z += rz; }
		if (o.leftKey.isPressed()) { x -= rx; z -= rz; }
		double len = Math.sqrt(x * x + z * z);
		if (len > 0) {
			x /= len;
			z /= len;
		}
		return new double[]{x, z};
	}

	private void runFly(MinecraftClient client, ClientPlayerEntity player) {
		GameOptions o = client.options;
		double speed = 0.6;
		double[] d = moveDirection(o, player);
		double y = 0;
		if (o.jumpKey.isPressed()) { y += speed; }
		if (o.sneakKey.isPressed()) { y -= speed; }
		player.setVelocity(d[0] * speed, y, d[1] * speed);
	}

	private void runSpeed(MinecraftClient client, ClientPlayerEntity player) {
		double[] d = moveDirection(client.options, player);
		if (d[0] == 0 && d[1] == 0) {
			return;
		}
		double speed = 0.45;
		player.setVelocity(d[0] * speed, player.getVelocity().y, d[1] * speed);
	}

	private void runKillAura(MinecraftClient client, ClientPlayerEntity player) {
		if (client.interactionManager == null) {
			return;
		}
		if (player.getAttackCooldownProgress(0.5f) < 1.0f) {
			return;
		}
		LivingEntity target = AuraLogic.findTarget(client, player, 4.0);
		if (target != null && player.squaredDistanceTo(target) <= 9.0) {
			client.interactionManager.attackEntity(player, target);
			player.swingHand(Hand.MAIN_HAND);
		}
	}
}
