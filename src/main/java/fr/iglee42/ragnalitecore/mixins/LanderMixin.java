package fr.iglee42.ragnalitecore.mixins;

import earth.terrarium.adastra.client.utils.SoundUtils;
import earth.terrarium.adastra.common.entities.vehicles.Lander;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Lander.class, remap = false)
public abstract class LanderMixin extends Entity {

    @Shadow
    private float speed;

    @Shadow
    public abstract void spawnLanderParticles();

    public LanderMixin(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Inject(method = "flightTick", at = @At("HEAD"), cancellable = true)
    private void rlc$autoLand(CallbackInfo ci){
        Lander lander = (Lander) (Object) this;
        int y = (int) lander.getY();
        Level level = lander.level();
        int ground = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, lander.blockPosition()).getY();
        int distance = Math.max(0, y - ground);
        float thrust = 0.029f;
        int distanceOffset = 1;
        float G = -0.01F;
        float timeToImpact = (-this.speed + (float) Math.sqrt((this.speed * this.speed + 2.0F * G * (distance - distanceOffset)))) / G;
        float requiredDeceleration = (this.speed - 0.5F) / timeToImpact;
        float requiredThrust = requiredDeceleration + G;
        boolean counteract = (requiredThrust <= thrust && requiredThrust > 0.0F && this.speed < 0.0F);
        if (counteract && distance > 0) {
            SoundUtils.playLanderSound(lander);
            this.speed += thrust;
            this.fallDistance *= 0.9F;
            spawnLanderParticles();
            if (level.isClientSide() && !lander.startedRocketSound){
                lander.startedRocketSound = true;
                SoundUtils.playLanderSound(lander);
            }
        }
    }
}
