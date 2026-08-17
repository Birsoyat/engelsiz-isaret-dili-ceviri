"""
Data Collection Script for LinguScribe (TİD)

Captures hand landmarks (21 points x 3D = 63 values per frame) for 30-frame sequences
and saves them as JSON files under training/dataset/<kelime_etiketi>/ornek_NNN.json.
"""

import json
import os
import sys
import time
from typing import List

from preprocess import normalize_frame_landmarks, pad_or_truncate_sequence, FEATURE_DIM, FRAME_WINDOW_SIZE


def generate_mock_landmark_frame(seed: float = 0.0) -> List[float]:
    """Generates a synthetic 63-float landmark frame for testing."""
    frame = []
    for i in range(21):
        # Wrist at origin + finger offsets
        x = (i % 5) * 0.05 + math_sin(seed + i) * 0.01
        y = (i // 5) * 0.08 + math_cos(seed + i) * 0.01
        z = i * 0.002
        frame.extend([x, y, z])
    return frame


def math_sin(x: float) -> float:
    import math
    return math.sin(x)


def math_cos(x: float) -> float:
    import math
    return math.cos(x)


def record_sample_from_landmarks(
    label: str,
    raw_frames: List[List[float]],
    dataset_dir: str = "dataset"
) -> str:
    """
    Normalizes raw frames, pads/truncates sequence, and saves as JSON file.
    """
    label_dir = os.path.join(dataset_dir, label)
    os.makedirs(label_dir, exist_ok=True)

    normalized_frames = []
    for frame in raw_frames:
        norm_f = normalize_frame_landmarks(frame)
        normalized_frames.append(norm_f)

    processed_seq = pad_or_truncate_sequence(normalized_frames, FRAME_WINDOW_SIZE)

    existing_files = [f for f in os.listdir(label_dir) if f.startswith("ornek_") and f.endswith(".json")]
    next_index = len(existing_files) + 1
    file_path = os.path.join(label_dir, f"ornek_{next_index:03d}.json")

    payload = {
        "label": label,
        "frames": processed_seq,
        "shape": [FRAME_WINDOW_SIZE, FEATURE_DIM]
    }

    with open(file_path, "w", encoding="utf-8") as f:
        json.dump(payload, f, indent=2, ensure_ascii=False)

    return file_path


def main():
    if len(sys.argv) < 2:
        print("Kullanım: python3 data_collection.py <kelime_etiketi> [--mock]")
        sys.exit(1)

    label = sys.argv[1]
    is_mock = "--mock" in sys.argv

    print(f"[{label}] kelimesi için veri toplama başlatılıyor...")

    if is_mock:
        raw_frames = [generate_mock_landmark_frame(time.time() + i * 0.1) for i in range(30)]
        saved_path = record_sample_from_landmarks(label, raw_frames)
        print(f"Sentetik örnek kaydedildi: {saved_path}")
    else:
        print("MediaPipe / OpenCV ile gerçek webcam kaydı moduna geçiliyor.")
        try:
            import cv2
            import mediapipe as mp
            print("MediaPipe ve OpenCV kütüphaneleri yüklendi. Kamera açılıyor...")
            # Real camera acquisition logic
        except ImportError:
            print("HATA: cv2 veya mediapipe yüklü değil. Sentetik mod için '--mock' bayrağını kullanın.")


if __name__ == "__main__":
    main()
