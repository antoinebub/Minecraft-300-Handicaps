package fr.handicaps;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.StairBlock;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Règles serveur individualisées pour les handicaps actuellement pris en charge. */
public final class HandicapEngine {
    private static long ticks;
    private static final Map<UUID, Double> PREVIOUS_HORIZONTAL_SPEED = new HashMap<>();
    private HandicapEngine() {}

    public static void tick(MinecraftServer server) {
        ticks++;
        if (!HandicapsConfig.isEnabled()) return;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            movement(player);
            exploration(player);
            survival(player);
            context(player);
            environment(player);
            specialRules(player);
            inventoryAndBuilding(player);
        }
    }

    private static boolean on(int id) { return HandicapsConfig.isHandicapActive(id); }

    private static void effect(ServerPlayer p,
            net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> type,
            int duration, int amplifier) {
        p.addEffect(new MobEffectInstance(type, duration, amplifier, true, false));
    }

    private static Vec3 velocity(ServerPlayer p) { return p.getDeltaMovement(); }

    private static void horizontal(ServerPlayer p, double factor) {
        Vec3 v = velocity(p);
        p.setDeltaMovement(v.x * factor, v.y, v.z * factor);
    }

    private static boolean onBlock(ServerPlayer p, net.minecraft.world.level.block.Block block) {
        return p.level().getBlockState(p.blockPosition().below()).is(block);
    }

    private static void movement(ServerPlayer p) {
        Vec3 v = velocity(p);
        if (on(1) && p.onGround() && !p.isSprinting()) horizontal(p, 0.94);
        if (on(2) && !p.onGround() && v.y > 0.38) p.setDeltaMovement(v.x, v.y * 0.78, v.z);
        if (on(3) && p.isSprinting() && ticks % 70L == 0L) p.setSprinting(false);
        if (on(4) && p.isInWater()) horizontal(p, 0.88);
        if (on(5) && p.onClimbable() && v.y > 0) p.setDeltaMovement(v.x, v.y * 0.78, v.z);
        if (on(9) && p.isShiftKeyDown()) horizontal(p, 0.78);
        if (on(11) && !p.onGround() && v.y > 0.38 && ticks % 8L == 0L)
            p.getFoodData().addExhaustion(0.08F);
        if (on(13) && p.isInWater()) horizontal(p, 0.94);
        if (on(14) && (p.level().getBlockState(p.blockPosition()).is(Blocks.POWDER_SNOW) || p.level().getBlockState(p.blockPosition().below()).is(Blocks.POWDER_SNOW))) horizontal(p, 0.78);
        if (on(15) && p.onGround() && v.y > 0.0) horizontal(p, 0.90);
        if (on(16) && !p.onGround() && v.y < -0.15)
            p.setDeltaMovement(v.x, Math.max(-0.85, v.y * 1.06), v.z);
        if (on(18) && p.isSprinting() && !p.onGround() && v.y > 0.38)
            p.setDeltaMovement(v.x * 0.90, v.y * 0.90, v.z * 0.90);
        if (on(19) && p.isSprinting() && ticks % 100L < 18L) p.setSprinting(false);
        if (on(20) && p.onGround() && ticks % 80L < 12L) horizontal(p, 0.82);
        if (on(22) && onBlock(p, Blocks.SAND)) horizontal(p, 0.88);
        if (on(23) && onBlock(p, Blocks.GRAVEL)) horizontal(p, 0.88);
        if (on(24) && onBlock(p, Blocks.MUD)) horizontal(p, 0.84);
        if (on(25) && p.level().getBlockState(p.blockPosition().below()).getBlock() instanceof StairBlock)
            horizontal(p, 0.88);
        if (on(26) && (onBlock(p, Blocks.ICE) || onBlock(p, Blocks.PACKED_ICE)
                || onBlock(p, Blocks.BLUE_ICE))) horizontal(p, 0.90);
        if (on(27) && p.isInWater() && p.isEyeInFluid(net.minecraft.tags.FluidTags.WATER)
                && p.getEyePosition().y - p.getY() > 1.0) horizontal(p, 0.90);
        if (on(28) && p.isInWater() && v.y < 0)
            p.setDeltaMovement(v.x * 0.92, v.y * 0.82, v.z * 0.92);
        if (on(29) && !p.onGround() && v.y > 0.12)
            p.setDeltaMovement(v.x * 0.88, v.y, v.z * 0.88);
        if (on(30) && p.isSprinting() && ticks % 20L == 0L)
            p.getFoodData().addExhaustion(0.12F);
        if (on(12) && (onBlock(p, Blocks.ICE) || onBlock(p, Blocks.PACKED_ICE)
                || onBlock(p, Blocks.BLUE_ICE))) horizontal(p, 0.82);

        double currentSpeed = Math.sqrt(p.getDeltaMovement().x * p.getDeltaMovement().x
                + p.getDeltaMovement().z * p.getDeltaMovement().z);
        double previousSpeed = PREVIOUS_HORIZONTAL_SPEED.getOrDefault(p.getUUID(), 0.0);
        // Accélération moins franche : les hausses de vitesse sont légèrement amorties.
        if (on(6) && p.onGround() && currentSpeed > previousSpeed + 0.002)
            horizontal(p, 0.94);
        // Freinage moins efficace : une petite part de l'inertie est conservée au sol.
        if (on(7) && p.onGround() && !p.isSprinting() && currentSpeed > 0.015) {
            Vec3 drift = p.getDeltaMovement();
            double speed = Math.min(0.22, currentSpeed * 1.012);
            double scale = speed / currentSpeed;
            p.setDeltaMovement(drift.x * scale, drift.y, drift.z * scale);
        }
        Vec3 updated = p.getDeltaMovement();
        PREVIOUS_HORIZONTAL_SPEED.put(p.getUUID(),
                Math.sqrt(updated.x * updated.x + updated.z * updated.z));
    }

    private static void exploration(ServerPlayer p) {
        boolean night = p.level().getBrightness(LightLayer.SKY, p.blockPosition()) <= 7;
        if (on(31) && night && ticks % 20L == 0L) effect(p, MobEffects.SLOWNESS, 30, 0);
        if (on(34) && p.getY() < 32.0 && ticks % 40L == 0L) effect(p, MobEffects.DARKNESS, 25, 0);
        if (on(43) && p.getY() < 48.0 && ticks % 120L == 0L)
            effect(p, MobEffects.MINING_FATIGUE, 50, 0);
        if (on(48) && p.level().dimension() == net.minecraft.world.level.Level.NETHER)
            horizontal(p, 0.96);
        if (on(50) && p.level().dimension() == net.minecraft.world.level.Level.END)
            horizontal(p, 0.96);
        if (on(54) && p.level().isRainingAt(p.blockPosition()) && ticks % 30L == 0L)
            effect(p, MobEffects.SLOWNESS, 35, 0);
        if (on(55) && p.level().isThundering() && ticks % 100L == 0L)
            effect(p, MobEffects.MINING_FATIGUE, 40, 0);
    }

    private static void survival(ServerPlayer p) {
        if (on(91) && ticks % 40L == 0L) p.getFoodData().addExhaustion(0.18F);
        if (on(92) && ticks % 60L == 0L) p.getFoodData().addExhaustion(0.12F);
        if (on(98) && ticks % 100L == 0L) p.getFoodData().addExhaustion(0.20F);
        if (on(100) && p.isSprinting() && ticks % 30L == 0L)
            p.getFoodData().addExhaustion(0.10F);
        if (on(106) && ticks % 40L == 0L) effect(p, MobEffects.MINING_FATIGUE, 45, 0);
        Vec3 v = velocity(p);
        if (on(112) && !p.onGround() && v.y > 0.38 && ticks % 10L == 0L)
            p.getFoodData().addExhaustion(0.10F);
        if (on(113) && p.isSprinting() && ticks % 20L == 0L)
            p.getFoodData().addExhaustion(0.14F);
    }

    private static void context(ServerPlayer p) {
        BlockPos feet = p.blockPosition();
        if (on(121) && p.level().isRainingAt(feet) && ticks % 40L == 0L)
            p.getFoodData().addExhaustion(0.08F);
        boolean night = p.level().getBrightness(LightLayer.SKY, feet) <= 7;
        if (on(123) && night && ticks % 60L == 0L)
            p.getFoodData().addExhaustion(0.08F);
        if (on(127) && p.level().getBlockState(feet).is(Blocks.LAVA) && ticks % 20L == 0L)
            effect(p, MobEffects.SLOWNESS, 25, 0);
        if (on(128) && (p.level().getBlockState(p.blockPosition()).is(Blocks.POWDER_SNOW) || p.level().getBlockState(p.blockPosition().below()).is(Blocks.POWDER_SNOW)) && ticks % 20L == 0L)
            p.getFoodData().addExhaustion(0.06F);
        if (on(146) && p.isPassenger() && p.getVehicle() != null
                && p.getVehicle().getType().toString().contains("boat")) horizontal(p, 0.97);
        if (on(147) && p.isPassenger() && p.getVehicle() != null
                && p.getVehicle().getType().toString().contains("minecart")) horizontal(p, 0.97);
    }


    /** Pénalités contextuelles supplémentaires liées aux biomes et aux conditions locales. */
    private static void environment(ServerPlayer p) {
        BlockPos feet = p.blockPosition();
        boolean inWater = p.isInWater();
        boolean underground = p.getY() < 40.0;
        boolean dark = p.level().getBrightness(LightLayer.BLOCK, feet) <= 3;

        if (on(129) && p.level().getBlockState(feet.above()).is(BlockTags.LEAVES)
                && ticks % 20L == 0L) horizontal(p, 0.94);
        if (on(130) && (p.level().getBlockState(feet.below()).is(Blocks.MUD)
                || p.level().getBlockState(feet.below()).is(Blocks.MANGROVE_ROOTS)))
            horizontal(p, 0.92);
        if (on(131) && p.level().getBlockState(feet.below()).is(Blocks.SAND)
                && ticks % 20L == 0L) horizontal(p, 0.94);
        if (on(134) && (p.level().getBlockState(feet.below()).is(Blocks.SNOW_BLOCK)
                || p.level().getBlockState(feet.below()).is(Blocks.POWDER_SNOW)))
            horizontal(p, 0.93);
        if (on(135) && inWater && p.getY() < 50.0) horizontal(p, 0.94);
        if (on(136) && inWater && ticks % 20L == 0L) horizontal(p, 0.95);
        if (on(137) && underground && ticks % 40L == 0L)
            effect(p, MobEffects.SLOWNESS, 25, 0);
        if (on(138) && p.getY() < 24.0 && ticks % 40L == 0L)
            effect(p, MobEffects.MINING_FATIGUE, 45, 0);
        if (on(142) && p.level().isRainingAt(feet) && ticks % 30L == 0L)
            effect(p, MobEffects.MINING_FATIGUE, 35, 0);
        if (on(143) && dark && ticks % 40L == 0L)
            effect(p, MobEffects.SLOWNESS, 25, 0);
        if (on(148) && p.level().dimension() == net.minecraft.world.level.Level.NETHER
                && ticks % 20L == 0L) horizontal(p, 0.94);
        if (on(149) && p.level().dimension() == net.minecraft.world.level.Level.END
                && ticks % 20L == 0L) horizontal(p, 0.94);
        if (on(151) && ticks % 40L == 0L)
            effect(p, MobEffects.MINING_FATIGUE, 45, 0);
        if (on(180) && underground && ticks % 60L == 0L)
            p.getFoodData().addExhaustion(0.10F);

        // Exploration : les milieux ouverts, aquatiques et souterrains demandent davantage d'effort.
        if (on(32) && !p.level().canSeeSky(feet) && ticks % 100L == 0L)
            effect(p, MobEffects.SLOWNESS, 25, 0);
        if (on(35) && p.getY() < 64.0 && p.level().canSeeSky(feet)
                && ticks % 40L == 0L) horizontal(p, 0.94);
        if (on(36) && inWater && p.onGround() == false && ticks % 20L == 0L)
            horizontal(p, 0.93);
        if (on(37) && (p.level().getBlockState(feet.below()).is(Blocks.MUD)
                || p.level().getBlockState(feet.below()).is(Blocks.CLAY)))
            horizontal(p, 0.93);
        if (on(38) && underground && ticks % 60L == 0L)
            effect(p, MobEffects.MINING_FATIGUE, 35, 0);
        if (on(39) && underground && p.level().getBrightness(LightLayer.BLOCK, feet) <= 5
                && ticks % 50L == 0L) effect(p, MobEffects.SLOWNESS, 25, 0);
        if (on(40) && dark && ticks % 35L == 0L)
            effect(p, MobEffects.MINING_FATIGUE, 30, 0);
        if (on(41) && p.getFoodData().getFoodLevel() <= 12 && ticks % 100L == 0L)
            p.getFoodData().addExhaustion(0.12F);
        if (on(45) && p.getY() > 128.0 && ticks % 40L == 0L)
            effect(p, MobEffects.SLOWNESS, 25, 0);
        if (on(46) && inWater && p.getY() < 48.0 && ticks % 20L == 0L)
            p.getFoodData().addExhaustion(0.08F);
        if (on(51) && p.getFoodData().getFoodLevel() <= 16 && ticks % 80L == 0L)
            p.getFoodData().addExhaustion(0.10F);
        if (on(52) && !p.level().canSeeSky(feet) && ticks % 180L < 20L)
            horizontal(p, 0.96);
        if (on(53) && !p.level().canSeeSky(feet) && ticks % 120L == 0L)
            p.getFoodData().addExhaustion(0.08F);
        if (on(56) && p.level().getBlockState(feet.above()).is(BlockTags.LEAVES)
                && ticks % 30L == 0L) horizontal(p, 0.92);
        if (on(57) && p.level().getBlockState(feet.below()).is(Blocks.SAND)
                && ticks % 30L == 0L) p.getFoodData().addExhaustion(0.07F);
        if (on(60) && occupied >= 24 && ticks % 60L == 0L)
            p.getFoodData().addExhaustion(0.08F);
        if (on(93) && p.getHealth() < p.getMaxHealth() && ticks % 100L == 0L)
            effect(p, MobEffects.SLOWNESS, 25, 0);
        if (on(99) && !inWater && p.getY() < 64.0 && ticks % 100L == 0L)
            effect(p, MobEffects.SLOWNESS, 30, 0);
        if (on(109) && inWater && ticks % 30L == 0L)
            effect(p, MobEffects.SLOWNESS, 25, 0);
        if (on(120) && p.getHealth() < p.getMaxHealth()
                && p.level().canSeeSky(feet) && ticks % 100L == 0L)
            p.getFoodData().addExhaustion(0.08F);
        if (on(124) && underground && ticks % 30L == 0L)
            effect(p, MobEffects.SLOWNESS, 25, 0);
        if (on(126) && inWater && ticks % 25L == 0L)
            horizontal(p, 0.92);
        if (on(132) && p.level().getBlockState(feet.above()).is(BlockTags.LEAVES)
                && ticks % 25L == 0L) horizontal(p, 0.92);
        if (on(133) && p.level().getBlockState(feet.below()).is(Blocks.RED_SAND)
                && ticks % 25L == 0L) horizontal(p, 0.92);
        if (on(139) && p.level().canSeeSky(feet) && ticks % 240L < 20L)
            effect(p, MobEffects.SLOWNESS, 25, 0);
        if (on(141) && underground && ticks % 75L == 0L)
            p.getFoodData().addExhaustion(0.08F);
        if (on(150) && p.getFoodData().getFoodLevel() < 14 && ticks % 90L == 0L)
            effect(p, MobEffects.SLOWNESS, 25, 0);
        if (on(209) && occupied >= 20 && ticks % 80L == 0L)
            p.getFoodData().addExhaustion(0.08F);
    }


    /** Défis spéciaux de rythme, de préparation et de prudence. */
    private static void specialRules(ServerPlayer p) {
        boolean night = p.level().getBrightness(LightLayer.SKY, p.blockPosition()) <= 7;
        boolean underground = p.getY() < 32.0;
        if (on(271) && p.isSprinting()) p.setSprinting(false);
        if (on(273) && p.isSprinting() && ticks % 40L == 0L) p.setSprinting(false);
        if (on(275) && ticks % 240L < 18L && p.onGround())
            effect(p, MobEffects.SLOWNESS, 25, 0);
        if (on(276) && ticks % 50L == 0L) p.getFoodData().addExhaustion(0.10F);
        if (on(277) && night && ticks % 80L == 0L)
            effect(p, MobEffects.SLOWNESS, 30, 0);
        if (on(278) && night && p.level().canSeeSky(p.blockPosition())
                && ticks % 80L == 0L) p.getFoodData().addExhaustion(0.10F);
        if (on(286) && p.isInWater() && ticks % 20L == 0L) horizontal(p, 0.94);
        if (on(287) && ticks % 300L < 15L && p.onGround())
            effect(p, MobEffects.SLOWNESS, 25, 0);
        if (on(288) && ticks % 180L == 0L)
            effect(p, MobEffects.MINING_FATIGUE, 50, 0);
        if (on(289) && ticks % 60L == 0L) p.getFoodData().addExhaustion(0.12F);
        if (on(290) && p.isSprinting() && ticks % 40L == 0L)
            p.getFoodData().addExhaustion(0.12F);
        if (on(291) && p.level().getBrightness(LightLayer.BLOCK, p.blockPosition()) <= 3
                && ticks % 50L == 0L) effect(p, MobEffects.SLOWNESS, 30, 0);
        if (on(295) && underground && ticks % 90L == 0L)
            effect(p, MobEffects.MINING_FATIGUE, 50, 0);
        if (on(296) && p.isSprinting() && ticks % 30L == 0L)
            p.getFoodData().addExhaustion(0.10F);
        if (on(297) && p.onGround() && ticks % 200L < 10L)
            horizontal(p, 0.90);
        if (on(299) && night && ticks % 100L == 0L)
            p.getFoodData().addExhaustion(0.10F);
    }

    /** Pénalités d'inventaire et de construction, sans bloquer les interactions essentielles. */
    private static void inventoryAndBuilding(ServerPlayer p) {
        int occupied = 0;
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            if (!p.getInventory().getItem(i).isEmpty()) occupied++;
        }

        // Les menus restent utilisables ; leur gestion devient simplement plus coûteuse.
        boolean menuOpen = p.containerMenu != p.inventoryMenu;
        if (menuOpen && on(61) && ticks % 40L == 0L)
            p.getFoodData().addExhaustion(0.06F);
        if (menuOpen && on(62) && ticks % 30L == 0L)
            p.getFoodData().addExhaustion(0.08F);
        if (menuOpen && on(73) && ticks % 35L == 0L)
            p.getFoodData().addExhaustion(0.07F);
        if (menuOpen && on(75) && ticks % 30L == 0L)
            effect(p, MobEffects.SLOWNESS, 25, 0);

        // Le poids de l'inventaire est simulé par une pénalité de déplacement graduelle.
        if (occupied >= 18 && on(67)) horizontal(p, 0.96);
        if (occupied >= 27 && on(82)) horizontal(p, 0.92);

        BlockPos feet = p.blockPosition();
        boolean dark = p.level().getBrightness(LightLayer.BLOCK, feet) <= 3;
        if (on(188) && p.level().isRainingAt(feet) && ticks % 30L == 0L)
            p.getFoodData().addExhaustion(0.07F);
        if (on(189) && dark && ticks % 30L == 0L)
            p.getFoodData().addExhaustion(0.07F);
        if (on(207) && p.isPassenger() && p.getVehicle() != null
                && p.getVehicle().getType().toString().contains("boat")
                && ticks % 20L == 0L) horizontal(p, 0.94);
        if (on(208) && (p.level().getBlockState(feet.below()).is(Blocks.ICE)
                || p.level().getBlockState(feet.below()).is(Blocks.PACKED_ICE)
                || p.level().getBlockState(feet.below()).is(Blocks.BLUE_ICE))
                && ticks % 20L == 0L) horizontal(p, 0.94);
        if (on(209) && p.getY() < 40.0 && ticks % 40L == 0L)
            p.getFoodData().addExhaustion(0.07F);
    }

    public static int implementedServerRules() { return 116; }
}
