"""
Synthetic Data Generator Fixture for LinguScribe (TİD)

Generates 10 synthetic landmark sample files (30 frames x 63 floats)
for each of the 50 vocabulary words in training/dataset/.
"""

import math
import os
import sys

# Add parent directory to sys.path to import data_collection and train_model
sys.path.insert(0, os.path.abspath(os.path.join(os.path.dirname(__file__), "../..")))

from data_collection import record_sample_from_landmarks
from train_model import VOCAB_50_WORDS


def generate_synthetic_landmarks_for_word(word_idx: int, sample_idx: int) -> list:
    """Generates 30 frames of synthetic landmarks for a specific word."""
    raw_frames = []
    for frame_idx in range(30):
        frame = []
        for point_idx in range(21):
            # Deterministic distinct movement pattern for each word
            t = frame_idx / 30.0
            base = word_idx * 0.1
            x = point_idx * 0.04 + math.sin(t * math.pi + base) * 0.05
            y = (point_idx // 5) * 0.07 + math.cos(t * math.pi + base) * 0.05
            z = point_idx * 0.005 + (sample_idx * 0.001)
            frame.extend([x, y, z])
        raw_frames.append(frame)
    return raw_frames


def generate_all_synthetic_data(dataset_dir: str = "dataset", samples_per_word: int = 5):
    """Generates synthetic dataset for all 50 vocabulary words."""
    os.makedirs(dataset_dir, exist_ok=True)
    generated_count = 0

    for word_idx, word in enumerate(VOCAB_50_WORDS):
        for sample_idx in range(samples_per_word):
            frames = generate_synthetic_landmarks_for_word(word_idx, sample_idx)
            record_sample_from_landmarks(word, frames, dataset_dir=dataset_dir)
            generated_count += 1

    print(f"Sentetik veri seti başarıyla oluşturuldu: {generated_count} örnek ({len(VOCAB_50_WORDS)} kelime).")
    return generated_count


if __name__ == "__main__":
    base_dataset_dir = os.path.abspath(os.path.join(os.path.dirname(__file__), "../../dataset"))
    generate_all_synthetic_data(base_dataset_dir)
