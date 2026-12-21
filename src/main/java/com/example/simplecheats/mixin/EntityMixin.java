package com.example.simplecheats.mixin;

import com.example.simplecheats.SimpleCheatsClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** ESP: canlilar ve esyalar duvarlarin arkasindan parlayan cizgiyle gorunur (sadece istemcide). */
@Mixin(Entity.class)
public abstract class EntityMixin {

	@Inject(method = "isGlowing", at = @At("HEAD"), cancellable = true)
	private void simplecheats$esp(CallbackInfoReturnable<Boolean> cir) {
		Entity self = (Entity) (Object) this;
		if (!self.getWorld().isClient || !SimpleCheatsClient.isEspOn()) {
			return;
		}
		if (self == MinecraftClient.getInstance().player) {
			return;
		}
		if (self instanceof LivingEntity || self instanceof ItemEntity) {
			cir.setReturnValue(true);
		}
	}
}
