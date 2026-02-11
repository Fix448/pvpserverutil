package io.github.fix448.serverpvputils.mixin;

import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Inject;

@Mixin(ServerPlayer.class)
public class PlayerHurtMixin {
    @Inject(
            method = "indicateDamage"
    )
}
