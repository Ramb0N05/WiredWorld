package com.wiredworld.client;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

/**
 * Seamless positional fan loop of a powered computer (REQ-SND-04): the sound
 * instance loops without an audible pause and follows the block position.
 */
public class ComputerFanSound extends AbstractTickableSoundInstance {

    public ComputerFanSound(SoundEvent event, BlockPos pos) {
        super(event, SoundSource.BLOCKS, RandomSource.create());
        this.looping = true;
        this.delay = 0;
        this.volume = 0.8f;
        this.x = pos.getX() + 0.5;
        this.y = pos.getY() + 0.5;
        this.z = pos.getZ() + 0.5;
        this.attenuation = SoundInstance.Attenuation.LINEAR;
    }

    @Override
    public void tick() {
        // Loop keeps running; the handler stops it when the computer is no
        // longer powered or leaves range.
    }

    /** Public stop wrapper: SoundInstance.stop() is protected on some versions. */
    public void stopLoop() {
        stop();
    }
}
