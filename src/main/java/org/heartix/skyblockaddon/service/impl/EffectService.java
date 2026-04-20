package org.heartix.skyblockaddon.service.impl;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.heartix.skyblockaddon.config.ConfigManager;

public final class EffectService {

    private final ConfigManager configManager;

    public EffectService(final ConfigManager configManager) {
        this.configManager = configManager;
    }

    public void playSound(final Player player, final Sound sound) {
        if (sound == null) {
            return;
        }
        player.playSound(player.getLocation(), sound, 0.8F, 1.0F);
    }

    public void playConfiguredSound(final Player player, final String path) {
        this.configManager.sound(path).ifPresent(sound -> player.playSound(player.getLocation(), sound, 0.8F, 1.0F));
    }

    public void spawnConfiguredParticle(final Player player, final String path) {
        this.configManager.particle(path).ifPresent(particle -> this.spawnParticle(player, particle));
    }

    public void openMenu(final Player player) {
        this.playConfiguredSound(player, "sounds.menu-open");
    }

    public void click(final Player player, final Sound sound) {
        if (sound != null) {
            this.playSound(player, sound);
            return;
        }
        this.playConfiguredSound(player, "sounds.click");
    }

    public void success(final Player player) {
        this.playConfiguredSound(player, "sounds.success");
        this.spawnConfiguredParticle(player, "particles.success");
    }

    public void failure(final Player player) {
        this.playConfiguredSound(player, "sounds.failure");
        this.spawnConfiguredParticle(player, "particles.failure");
    }

    private void spawnParticle(final Player player, final Particle particle) {
        final Location location = player.getLocation().clone().add(0.0D, 1.1D, 0.0D);
        player.getWorld().spawnParticle(particle, location, 24, 0.35D, 0.45D, 0.35D, 0.02D);
    }
}
