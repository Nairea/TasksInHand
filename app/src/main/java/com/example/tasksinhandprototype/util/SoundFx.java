package com.example.tasksinhandprototype.util;

import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Handler;
import android.os.Looper;

//short two beeps to signal task completion.
public final class SoundFx {

    private SoundFx() {}
    public static void playComplete(int streak) {
        try {
            final ToneGenerator tg = new ToneGenerator(AudioManager.STREAM_MUSIC, 90);
            //5+ streaks get a slightly different note. progression!
            int second = streak >= 5
                    ? ToneGenerator.TONE_CDMA_MED_SS
                    : ToneGenerator.TONE_CDMA_HIGH_SS;

            tg.startTone(ToneGenerator.TONE_CDMA_LOW_SS, 120);
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                tg.startTone(second, 150);
                //releases resources so we dont have a memory leak.
                new Handler(Looper.getMainLooper()).postDelayed(tg::release, 300);
            }, 130);
        } catch (RuntimeException ignored) {
            //todo: some kind of logging for weird failed sound issues? It can happen but its so rare i wont fix it right now.
        }
    }
}