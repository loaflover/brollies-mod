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


def dull_chime(rnd):
    """The same tube with a first coat of green: a little lower, the bright overtones mostly gone, and it does not ring as long."""
    t = seconds(1.9)
    f = CHIME * 2 ** (-0.6 / 12) * (1 + rnd.uniform(-0.0012, 0.0012))
    out = ring(t, [(f, 1, 0.42), (f * 1.003, 0.30, 0.46), (f * 2.74, 0.13 * rnd.uniform(0.7, 1.2), 0.12), (f * 5.38, 0.02, 0.04)], 0.003)
    tap = soft_noise(rnd, len(t), 16) * np.exp(-t / 0.006) * 0.07
    return out + tap


def muffled_chime(rnd):
    """A thick crust: more of a knock than a ring. Every tube is a few hundredths of a tone off, and its two halves no longer agree."""
    t = seconds(0.9)
    f = CHIME * 2 ** ((-1.1 + rnd.uniform(-0.14, 0.14)) / 12)
    out = ring(t, [(f, 1, 0.13), (f * 1.013, 0.40, 0.15), (f * 2.66, 0.05, 0.04)], 0.004)
    knock = soft_noise(rnd, len(t), 34) * np.exp(-t / 0.012) * 0.16
    return out + knock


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


def snow_slide(rnd):
    """A load of snow that slips off cloth and lands: a short hiss, and then a soft, dull "fwump" with no ring to it."""
    t = seconds(0.95)
    n = len(t)
    slip = soft_noise(rnd, n, 14) * np.interp(t, [0, 0.05, 0.22, 0.34, 1], [0, 0.10, 0.17, 0, 0])
    land = 0.27 + rnd.uniform(-0.02, 0.02)
    after = np.clip(t - land, 0, None)
    hit = np.minimum(1, after / 0.012) * (t > land)
    pitch = 62 + 45 * np.exp(-after / 0.05)
    body = np.sin(2 * np.pi * np.cumsum(pitch * (t > land)) / RATE) * np.exp(-after / 0.085) * hit * 0.9
    puff = soft_noise(rnd, n, 90) * np.exp(-after / 0.12) * hit * 0.55
    crumbs = soft_noise(rnd, n, 22) * np.exp(-after / 0.22) * hit * 0.09 * (0.6 + 0.4 * np.repeat(rnd.uniform(0, 1, n // 900 + 1), 900)[:n])
    return slip + body + puff + crumbs


def lantern(rnd):
    """A match on a wick and warm air in a paper bag: a short scratch, a soft low "fwoof", and the paper rustling as it fills."""
    t = seconds(1.3)
    n = len(t)
    scratch = soft_noise(rnd, n, 5) * np.exp(-((t - 0.05) / 0.028) ** 2) * 0.16
    air = np.clip(t - 0.1, 0, None)
    fwoof = soft_noise(rnd, n, 75) * np.minimum(1, air / 0.05) * np.exp(-air / 0.23) * 0.8
    hum = np.sin(2 * np.pi * np.cumsum(88 + 34 * np.exp(-air / 0.09)) / RATE) * np.minimum(1, air / 0.03) * np.exp(-air / 0.13) * 0.4
    flutter = 0.5 + 0.5 * np.sin(2 * np.pi * np.cumsum(15 - 6 * t) / RATE + rnd.uniform(0, 6))
    paper = soft_noise(rnd, n, 9) * flutter ** 3 * np.interp(t, [0, 0.25, 0.45, 0.9, 1.3], [0, 0, 0.13, 0.05, 0])
    return scratch + fwoof + hum + paper


def creak(rnd):
    """A dry copper bearing that starts to turn: three short squeaks, each a buzz whose pitch goes up a little, with a faint ring."""
    t = seconds(1.2)
    n = len(t)
    out = np.zeros(n)
    at = 0.03
    for i in range(3):
        long = rnd.uniform(0.16, 0.24)
        since = np.clip((t - at) / long, 0, 1)
        shape = np.sin(np.pi * since) ** 0.7
        pitch = rnd.uniform(520, 600) * (1 + 0.16 * i) * (1 + 0.22 * since) * (1 + 0.012 * soft_noise(rnd, n, 160))
        phase = 2 * np.pi * np.cumsum(pitch) / RATE
        out += shape * (0.5 * np.sin(phase) + 0.28 * np.sin(2.01 * phase) + 0.16 * np.sin(3.98 * phase)) * (0.65 + 0.35 * np.sin(2 * np.pi * 34 * t)) * 0.45
        out += np.sin(2 * np.pi * 2470 * t) * np.exp(-np.clip(t - at, 0, None) / 0.09) * (t > at) * 0.06
        at += long + rnd.uniform(0.05, 0.1)
    return out


def save(name, wave):
    fade = int(RATE * 0.03)
    wave = wave.copy()
    wave[-fade:] *= np.linspace(1, 0, fade)
    wave = wave / np.abs(wave).max() * 0.85
    file = OUT / f"sounds/{name}.ogg"
    file.parent.mkdir(parents=True, exist_ok=True)
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-f", "f32le", "-ar", str(RATE), "-ac", "1", "-i", "-", "-map_metadata", "-1",
                    "-fflags", "+bitexact", "-flags:a", "+bitexact", "-c:a", "libvorbis", "-q:a", "4", str(file)], input=wave.astype("<f4").tobytes(), check=True)


SOUNDS = {"block.wind_chimes.ring": ("wind_chimes", chime, 3), "block.wind_chimes.ring_exposed": ("wind_chimes_exposed", dull_chime, 3), "block.wind_chimes.ring_weathered": ("wind_chimes_weathered", muffled_chime, 3),
          "block.rain_drum.note": ("rain_drum", drum, 3),
          "block.mushroom_parasol.bounce": ("mushroom_bounce", bounce, 2), "block.canopy.snow": ("snow_slide", snow_slide, 3),
          "entity.sky_lantern.release": ("sky_lantern", lantern, 3),
          "block.weather_vane.creak": ("weather_vane", creak, 3)}

if __name__ == "__main__":
    events = {}
    for event, (name, make, count) in SOUNDS.items():
        for i in range(1, count + 1):
            save(f"{name}{i}", make(np.random.default_rng(i)))
        events[event] = {"subtitle": f"subtitles.brollies.{event}", "sounds": [f"brollies:{name}{i}" for i in range(1, count + 1)]}
    # The boots use the splash of the game itself, smaller and lighter.
    splash = {"name": "minecraft:entity.fishing_bobber.splash", "type": "event", "volume": 0.3, "pitch": 1.25}
    events["item.rubber_boots.splash"] = {"subtitle": "subtitles.brollies.item.rubber_boots.splash", "sounds": [splash]}
    # Umbrellas rustle like leather armor.
    for what, pitch in (("open", 1.2), ("close", 0.95)):
        rustle = {"name": "minecraft:item.armor.equip_leather", "type": "event", "volume": 0.6, "pitch": pitch}
        events[f"item.umbrella.{what}"] = {"subtitle": f"subtitles.brollies.item.umbrella.{what}", "sounds": [rustle]}
    (OUT / "sounds.json").write_text(json.dumps(events, indent=2) + "\n")
