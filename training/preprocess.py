"""
Landmark Preprocessing Module for LinguScribe (Türk İşaret Dili Çeviri Uygulaması)

Provides wrist-centered normalization, scaling, padding, and sliding-window segmentation
for MediaPipe Hand Landmarker outputs (21 points x 3 (x, y, z) = 63 floats per frame).
"""

import math
from typing import List, Tuple, Union

FRAME_WINDOW_SIZE = 30
NUM_LANDMARKS = 21
COORDS_PER_LANDMARK = 3
FEATURE_DIM = NUM_LANDMARKS * COORDS_PER_LANDMARK  # 63


def normalize_frame_landmarks(landmarks: List[float]) -> List[float]:
    """
    Normalizes 21 landmark points (63 floats) for a single frame:
    1. Wrist point (landmarks[0..2]) is shifted to origin (0, 0, 0).
    2. All coordinates are divided by the maximum Euclidean distance from wrist.
    
    Returns normalized list of 63 floats.
    """
    if len(landmarks) != FEATURE_DIM:
        raise ValueError(f"Expected {FEATURE_DIM} floats, got {len(landmarks)}")

    wrist_x, wrist_y, wrist_z = landmarks[0], landmarks[1], landmarks[2]

    # Shift wrist to (0,0,0)
    shifted = []
    max_dist = 0.0

    for i in range(NUM_LANDMARKS):
        idx = i * COORDS_PER_LANDMARK
        x = landmarks[idx] - wrist_x
        y = landmarks[idx + 1] - wrist_y
        z = landmarks[idx + 2] - wrist_z
        shifted.extend([x, y, z])

        dist = math.sqrt(x * x + y * y + z * z)
        if dist > max_dist:
            max_dist = dist

    # Prevent division by zero if hand is a single point
    scale = max_dist if max_dist > 1e-6 else 1.0

    normalized = [val / scale for val in shifted]
    return normalized


def pad_or_truncate_sequence(
    sequence: List[List[float]],
    target_length: int = FRAME_WINDOW_SIZE
) -> List[List[float]]:
    """
    Ensures sequence has exactly target_length frames:
    - If shorter: Pads with the last frame (or zero frame if empty).
    - If longer: Truncates to target_length frames.
    """
    if not sequence:
        zero_frame = [0.0] * FEATURE_DIM
        return [zero_frame] * target_length

    if len(sequence) >= target_length:
        return sequence[:target_length]

    # Repeat last frame to pad
    last_frame = sequence[-1]
    padded = list(sequence)
    while len(padded) < target_length:
        padded.append(list(last_frame))

    return padded


def create_sliding_windows(
    sequence: List[List[float]],
    window_size: int = FRAME_WINDOW_SIZE,
    step_size: int = 10
) -> List[List[List[float]]]:
    """
    Generates sliding windows of size window_size with step_size stride.
    Returns list of windowed sequences.
    """
    if len(sequence) < window_size:
        return [pad_or_truncate_sequence(sequence, window_size)]

    windows = []
    for start in range(0, len(sequence) - window_size + 1, step_size):
        windows.append(sequence[start:start + window_size])

    return windows
