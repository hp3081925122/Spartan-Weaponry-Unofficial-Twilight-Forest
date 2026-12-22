package com.hp.spartantwilight;

import java.util.Optional;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import org.xiyu.spartanweaponryunofficial.api.IWeaponTraitContainer;
import org.xiyu.spartanweaponryunofficial.api.WeaponMaterial;
import org.xiyu.spartanweaponryunofficial.api.trait.IMeleeTraitCallback;
import org.xiyu.spartanweaponryunofficial.api.trait.IRangedTraitCallback;
import org.xiyu.spartanweaponryunofficial.api.trait.IThrowingTraitCallback;
import org.xiyu.spartanweaponryunofficial.api.trait.WeaponTrait;

final class TwilightTrait extends WeaponTrait implements IMeleeTraitCallback, IRangedTraitCallback, IThrowingTraitCallback {
    private static final String BLAZING_ARROW = "spartantwilight:blazing";
    private static final String ARMORED_ARROW = "spartantwilight:armored_damage_bonus";
    private final boolean blazing;

    TwilightTrait(boolean blazing) {
        super(blazing ? "blazing" : "armored_damage_bonus", Spartantwilight.MOD_ID, TraitQuality.POSITIVE);
        this.blazing = blazing;
        setUniversal();
    }

    @Override public Optional<IMeleeTraitCallback> getMeleeCallback() { return Optional.of(this); }
    @Override public Optional<IRangedTraitCallback> getRangedCallback() { return Optional.of(this); }
    @Override public Optional<IThrowingTraitCallback> getThrowingCallback() { return Optional.of(this); }

    @Override
    public float modifyDamageDealt(WeaponMaterial material, float damage, DamageSource source,
                                   LivingEntity attacker, LivingEntity victim) {
        return blazing ? damage : armoredDamage(victim, damage);
    }

    @Override
    public void onHitEntity(WeaponMaterial material, ItemStack stack, LivingEntity target,
                            LivingEntity attacker, Entity projectile) {
        if (blazing) ignite(target);
    }

    // 本体的投掷武器会直接触发近战回调。仅为弓弩弹射物记录发射时的特性，避免换手或穿透时丢失。
    @Override
    public void onProjectileSpawn(WeaponMaterial material, AbstractArrow projectile) {
        projectile.getPersistentData().putBoolean(blazing ? BLAZING_ARROW : ARMORED_ARROW, true);
    }

    static void onArrowHit(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        if (!(target.level() instanceof ServerLevel)) return;
        Entity direct = event.getSource().getDirectEntity();
        if (direct instanceof AbstractArrow arrow) {
            var flags = arrow.getPersistentData();
            if (flags.getBooleanOr(ARMORED_ARROW, false)) event.setAmount(armoredDamage(target, event.getAmount()));
            if (flags.getBooleanOr(BLAZING_ARROW, false)) ignite(target);
        } else if (direct instanceof LivingEntity attacker && !(attacker instanceof Player)
                && direct == event.getSource().getEntity()
                && attacker.getMainHandItem().getItem() instanceof IWeaponTraitContainer<?> weapon) {
            // 生物普通攻击不会调用玩家武器的命中方法。
            for (WeaponTrait trait : weapon.getAllWeaponTraits()) {
                if (trait instanceof TwilightTrait twilight && twilight.blazing) ignite(target);
            }
        }
    }

    private static float armoredDamage(LivingEntity victim, float base) {
        if (!(victim.level() instanceof ServerLevel world) || victim.getArmorValue() <= 0) return base;
        world.getChunkSource().sendToTrackingPlayersAndSelf(victim, new ClientboundAnimatePacket(victim, 5));
        float cover = victim.getArmorCoverPercentage();
        return base + (cover > 0 ? (int) (2 * cover) : 2);
    }

    private static void ignite(LivingEntity target) {
        if (!(target.level() instanceof ServerLevel world)) return;
        if (!target.fireImmune()) {
            target.igniteForSeconds(15);
            return;
        }
        for (int i = 0; i < 20; i++) {
            double x = target.getX() + world.getRandom().nextFloat() * target.getBbWidth() * 2 - target.getBbWidth();
            double y = target.getY() + world.getRandom().nextFloat() * target.getBbHeight();
            double z = target.getZ() + world.getRandom().nextFloat() * target.getBbWidth() * 2 - target.getBbWidth();
            world.sendParticles(ParticleTypes.FLAME, x, y, z, 0, 0.02, 0.02, 0.02, 1);
        }
    }
}
