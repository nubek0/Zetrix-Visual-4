package zetrix.visual;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.text.Text;

public class Extras {
    private static boolean wasGround = true, wasDead, chunks;
    private static Double oldTilt;
    private static Integer oldFov;
    private static Boolean oldSmooth;
    private static int ticks;

    private static void ring(MinecraftClient mc, ParticleEffect type, double x, double y, double z, double r) {
        for (int i = 0; i < 24; i++) {
            double a = i * Math.PI / 12;
            mc.world.addParticle(type, x + Math.cos(a) * r, y, z + Math.sin(a) * r, 0, 0, 0);
        }
    }

    private static LivingEntity victim;
    private static long hitAt;
    private static int combo;

    public static void attack(net.minecraft.entity.Entity e) {
        var p = MinecraftClient.getInstance().player;
        if (!(e instanceof LivingEntity t) || p == null) return;
        if (System.currentTimeMillis() - hitAt > 3000) combo = 0;
        victim = t;
        hitAt = System.currentTimeMillis();
        combo++;
        if (Config.on("hitsound")) Styles.sound();
        if (Config.on("combo")) p.sendMessage(Text.literal("§dКомбо x" + combo), true);
    }

    public static void tick(MinecraftClient mc) {
        var p = mc.player;
        var o = mc.options;
        ticks++;
        if (p.hurtTime > 0) combo = 0;
        if (victim != null && victim.isDead()) {
            if (Config.on("killfx") && System.currentTimeMillis() - hitAt < 5000)
                Styles.kill(victim);
            victim = null;
        }

        boolean ground = p.isOnGround();
        if (Config.on("jump") && wasGround && !ground && p.getVelocity().y > 0)
            ring(mc, ParticleTypes.END_ROD, p.getX(), p.prevY + 0.1, p.getZ(), 0.8);
        wasGround = ground;

        if (mc.targetedEntity instanceof LivingEntity t) {
            if (Config.on("circle") && ticks % 4 == 0)
                ring(mc, ParticleTypes.WAX_OFF, t.getX(), t.getY() + 0.1, t.getZ(), t.getWidth());
            if (Config.on("range"))
                p.sendMessage(Text.literal(String.format("Дистанция: %.1f", p.distanceTo(t))), true);
        }

        if (Config.on("death") && p.isDead() && !wasDead)
            p.sendMessage(Text.literal("§d[Zetrix] §fСмерть: " + p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ()
                    + " (" + mc.world.getRegistryKey().getValue().getPath() + ")"), false);
        wasDead = p.isDead();

        if (Config.on("durawarn") && ticks % 40 == 0) {
            ItemStack s = p.getMainHandStack();
            for (ItemStack a : p.getArmorItems()) if (low(a)) s = a;
            if (low(s)) p.sendMessage(Text.literal("§cПочти сломано: " + s.getName().getString()), true);
        }

        if (Config.on("arrows"))
            for (var e : mc.world.getEntities())
                if (e instanceof PersistentProjectileEntity && e.getVelocity().lengthSquared() > 0.1)
                    mc.world.addParticle(ParticleTypes.END_ROD, e.getX(), e.getY(), e.getZ(), 0, 0, 0);

        if (Config.on("norain")) {
            mc.world.setRainGradient(0);
            mc.world.setThunderGradient(0);
        }

        if (Config.on("nohurt")) {
            if (oldTilt == null) oldTilt = o.getDamageTiltStrength().getValue();
            o.getDamageTiltStrength().setValue(0.0);
        } else if (oldTilt != null) {
            o.getDamageTiltStrength().setValue(oldTilt);
            oldTilt = null;
        }

        if (Config.on("smooth")) {
            if (oldSmooth == null) oldSmooth = o.smoothCameraEnabled;
            o.smoothCameraEnabled = true;
        } else if (oldSmooth != null) {
            o.smoothCameraEnabled = oldSmooth;
            oldSmooth = null;
        }

        if (Config.on("fov") && oldFov == null) {
            oldFov = o.getFov().getValue();
            o.getFov().setValue(100);
        } else if (!Config.on("fov") && oldFov != null) {
            o.getFov().setValue(oldFov);
            oldFov = null;
        }

        if (Config.on("chunks") != chunks) chunks = mc.debugRenderer.toggleShowChunkBorder();
    }

    private static boolean low(ItemStack s) {
        return s.isDamageable() && s.getMaxDamage() - s.getDamage() < s.getMaxDamage() / 10;
    }
}
