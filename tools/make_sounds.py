#!/usr/bin/env python3
"""Makes every Brollies sound from plain sine waves and a bit of noise. No recordings are used.

Run from anywhere:  python3 make_sounds.py     (needs: pip install numpy, and ffmpeg with libvorbis)
"""
import json
import subprocess
from pathlib import Path

import numpy as np

OUT = Path(__file__).resolve().parent.parent / "common/src/main/resources/assets/brollies"
RATE = 44100
# Chimes and drum are both in F, so they never clash. The game plays the other notes by changing the pitch.
CHIME = 698.46
DRUM = 349.23


def seconds(n):
    return np.arange(int(RATE * n)) / RATE


def ring(t, parts, attack):
    """parts: (frequency, loudness, seconds until it has faded to a third)"""
    return sum(a * np.sin(2 * np.pi * f * t + i) * np.exp(-t / d) for i, (f, a, d) in enumerate(parts)) * np.minimum(1, t / attack)


def soft_noise(rnd, n, width):
    """Noise without its sharp edge: a moving average over `width` samples."""
    return np.convolve(rnd.normal(size=n + width), np.ones(width) / width, "same")[:n] * np.sqrt(width)


def chime(rnd):
    """A thin metal tube, hung at its two quiet points. Its overtones are not whole multiples, which is what makes it a bell."""
    t = seconds(2.6)
    f = CHIME * (1 + rnd.uniform(-0.0008, 0.0008))
    out = ring(t, [(f, 1, 0.75), (f * 1.0025, 0.35, 0.9), (f * 2.756, 0.28 * rnd.uniform(0.7, 1.2), 0.28), (f * 5.404, 0.10 * rnd.uniform(0.5, 1.2), 0.09)], 0.002)
    tap = soft_noise(rnd, len(t), 6) * np.exp(-t / 0.004) * 0.05  # the wooden clapper
    return out + tap


def drum(rnd):
    """A steel tongue. It is tuned so that its overtones are an octave and a twelfth, and a drop hits it softly."""
    t = seconds(2.2)
    f = DRUM * (1 + rnd.uniform(-0.0006, 0.0006))
    out = ring(t, [(f, 1, 0.55), (f * 1.003, 0.25, 0.7), (f * 2, 0.30 * rnd.uniform(0.8, 1.2), 0.30), (f * 3, 0.12 * rnd.uniform(0.6, 1.2), 0.14)], 0.006)
    drop = soft_noise(rnd, len(t), 14) * np.exp(-t / 0.007) * 0.06
    return out + drop


def bounce(rnd):
    """A thick mushroom cap giving way and coming back: a dull thud that slides up, and a puff of air."""
    t = seconds(0.42)
    pitch = 95 + 75 * np.clip(t / 0.22, 0, 1) ** 1.5 + rnd.uniform(-4, 4)
    body = np.sin(2 * np.pi * np.cumsum(pitch) / RATE) * np.exp(-t / 0.10) * np.minimum(1, t / 0.008)
    puff = soft_noise(rnd, len(t), 60) * np.exp(-((t - 0.05) / 0.05) ** 2) * 0.10
    return body + puff


def save(name, wave):
    fade = int(RATE * 0.03)
    wave = wave.copy()
    wave[-fade:] *= np.linspace(1, 0, fade)
    wave = wave / np.abs(wave).max() * 0.85
    file = OUT / f"sounds/{name}.ogg"
    file.parent.mkdir(parents=True, exist_ok=True)
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-f", "f32le", "-ar", str(RATE), "-ac", "1", "-i", "-", "-map_metadata", "-1",
                    "-fflags", "+bitexact", "-flags:a", "+bitexact", "-c:a", "libvorbis", "-q:a", "4", str(file)], input=wave.astype("<f4").tobytes(), check=True)


SOUNDS = {"block.wind_chimes.ring": ("wind_chimes", chime, 3), "block.rain_drum.note": ("rain_drum", drum, 3),
          "block.mushroom_parasol.bounce": ("mushroom_bounce", bounce, 2)}

if __name__ == "__main__":
    events = {}
    for event, (name, make, count) in SOUNDS.items():
        for i in range(1, count + 1):
            save(f"{name}{i}", make(np.random.default_rng(i)))
        events[event] = {"subtitle": f"subtitles.brollies.{event}", "sounds": [f"brollies:{name}{i}" for i in range(1, count + 1)]}
    (OUT / "sounds.json").write_text(json.dumps(events, indent=2) + "\n")
