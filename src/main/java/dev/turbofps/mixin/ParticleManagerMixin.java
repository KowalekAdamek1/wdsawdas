package dev.turbofps.mixin;

import dev.turbofps.Config;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.registry.Registries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.ThreadLocalRandom;

@Mixin(ParticleManager.class)
public class ParticleManagerMixin {
    @Inject(method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;",
            at = @At("HEAD"), cancellable = true)
    private void turbofps$filter(ParticleEffect effect, double x, double y, double z,
                                 double vx, double vy, double vz, CallbackInfoReturnable<Particle> cir) {
        Config c = Config.get();
        if (c.particlePercent < 100 && ThreadLocalRandom.current().nextInt(100) >= c.particlePercent) {
            cir.setReturnValue(null);
            return;
        }
        if (!c.noExplosions && !c.noSmoke) return;
        var id = Registries.PARTICLE_TYPE.getId(effect.getType());
        if (id == null) return;
        String name = id.getPath();
        if ((c.noExplosions && name.contains("explosion")) || (c.noSmoke && name.contains("smoke"))) {
            cir.setReturnValue(null);
        }
    }
}
