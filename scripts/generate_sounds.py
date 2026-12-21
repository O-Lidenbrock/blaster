import math
import random
import struct
import wave
from pathlib import Path

SAMPLE_RATE = 44100

def save_wav(path: Path, samples: list[float]) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    peak = max((abs(s) for s in samples), default=1.0) or 1.0
    scale = 0.95 / peak
    pcm = bytearray()
    for s in samples:
        val = max(-32768, min(32767, int(s * scale * 32767.0)))
        pcm.extend(struct.pack("<h", val))
    with wave.open(str(path), "wb") as wf:
        wf.setnchannels(1)
        wf.setsampwidth(2)
        wf.setframerate(SAMPLE_RATE)
        wf.writeframes(pcm)

def synth_shot(
    seed: int,
    duration: float,
    crack_tau: float,
    crack_gain: float,
    body_alpha: float,
    body_tau: float,
    body_gain: float,
    tail_alpha: float,
    tail_tau: float,
    tail_gain: float,
    f_start: float,
    f_end: float,
    f_tau: float,
    thump_tau: float,
    thump_gain: float,
    drive: float,
) -> list[float]:
    rng = random.Random(seed)
    n = int(SAMPLE_RATE * duration)
    samples = [0.0] * n
    body_lp = 0.0
    tail_lp = 0.0
    phase = 0.0
    dt = 1.0 / SAMPLE_RATE

    for i in range(n):
        t = i * dt
        noise = rng.gauss(0.0, 1.0)
        body_lp += body_alpha * (noise - body_lp)
        tail_lp += tail_alpha * (noise - tail_lp)

        freq = (f_start - f_end) * math.exp(-t / f_tau) + f_end
        phase += 2.0 * math.pi * freq * dt

        val = (
            noise * math.exp(-t / crack_tau) * crack_gain
            + body_lp * math.exp(-t / body_tau) * body_gain
            + tail_lp * math.exp(-t / tail_tau) * tail_gain
            + math.sin(phase) * math.exp(-t / thump_tau) * thump_gain
        )
        samples[i] = math.tanh(val * drive)
    return samples

def synth_laser(seed: int, duration: float) -> list[float]:
    rng = random.Random(seed)
    n = int(SAMPLE_RATE * duration)
    samples = [0.0] * n
    phase = 0.0
    dt = 1.0 / SAMPLE_RATE

    for i in range(n):
        t = i * dt
        freq = 150.0 + 1050.0 * math.exp(-t / 0.14)
        phase += 2.0 * math.pi * freq * dt
        envelope = math.exp(-t / 0.22)
        attack_noise = rng.uniform(-1.0, 1.0) * math.exp(-t / 0.008)
        tone = math.sin(phase) + 0.28 * math.sin(phase * 2.03)
        samples[i] = math.tanh((tone * envelope + attack_noise * 0.35) * 1.4)

    return samples

def synth_lightsaber(seed: int, duration: float) -> list[float]:
    rng = random.Random(seed)
    n = int(SAMPLE_RATE * duration)
    samples = [0.0] * n
    phase = 0.0
    phase_upper = 0.0
    dt = 1.0 / SAMPLE_RATE

    for i in range(n):
        t = i * dt
        ignition = min(1.0, t / 0.045)
        release = min(1.0, (duration - t) / 0.18)
        envelope = ignition * release
        wobble = 1.0 + 0.025 * math.sin(2.0 * math.pi * 6.0 * t)
        freq = 112.0 * wobble
        phase += 2.0 * math.pi * freq * dt
        phase_upper += 2.0 * math.pi * (freq * 2.37 + 1.8 * math.sin(2.0 * math.pi * 3.2 * t)) * dt

        ignition_crackle = rng.uniform(-1.0, 1.0) * math.exp(-t / 0.018)
        hum = math.sin(phase) + 0.34 * math.sin(phase_upper)
        airy_buzz = 0.06 * rng.uniform(-1.0, 1.0)
        samples[i] = math.tanh((hum + airy_buzz + ignition_crackle * 0.65) * envelope * 1.25)

    return samples

def main() -> None:
    raw_dir = Path("app/src/main/res/raw")
    save_wav(
        raw_dir / "gunshot_pistol.wav",
        synth_shot(42, 0.45, 0.012, 1.4, 0.25, 0.065, 1.1, 0.12, 0.14, 0.35, 238.0, 48.0, 0.025, 0.045, 1.2, 1.6),
    )
    save_wav(
        raw_dir / "gunshot_shotgun.wav",
        synth_shot(43, 0.70, 0.020, 1.2, 0.14, 0.120, 1.6, 0.07, 0.25, 0.55, 172.0, 32.0, 0.045, 0.095, 1.8, 1.9),
    )
    save_wav(
        raw_dir / "gunshot_rifle.wav",
        synth_shot(44, 0.55, 0.008, 1.8, 0.38, 0.045, 1.2, 0.15, 0.18, 0.40, 295.0, 55.0, 0.018, 0.035, 1.0, 1.7),
    )
    save_wav(raw_dir / "gunshot_laser.wav", synth_laser(45, 0.6))
    save_wav(raw_dir / "gunshot_lightsaber.wav", synth_lightsaber(46, 1.1))
    print("Generated pistol, shotgun, rifle, laser, and lightsaber WAV sounds")

if __name__ == "__main__":
    main()
