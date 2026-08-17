"""
Comprehensive Unit Tests for LinguScribe Training Pipeline
Executed via: python3 -m unittest discover -s training/tests
"""

import json
import os
import sys
import unittest

# Ensure training package is in path
SYS_PATH_TRAINING = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
if SYS_PATH_TRAINING not in sys.path:
    sys.path.insert(0, SYS_PATH_TRAINING)

from preprocess import (
    normalize_frame_landmarks,
    pad_or_truncate_sequence,
    create_sliding_windows,
    FEATURE_DIM,
    FRAME_WINDOW_SIZE
)
from data_collection import record_sample_from_landmarks
from train_model import VOCAB_50_WORDS, FallbackSimulatedModel, load_dataset
from convert_to_litert import convert_model_to_litert
from evaluate import compute_confusion_matrix, calculate_accuracy, generate_evaluation_report


class TestLandmarkPreprocess(unittest.TestCase):

    def test_normalize_frame_landmarks_wrist_at_origin(self):
        # 21 points x 3 = 63 floats
        # Initialize all points at (10.0, 20.0, 30.0)
        raw_frame = []
        for _ in range(21):
            raw_frame.extend([10.0, 20.0, 30.0])
            
        # Set index tip (point 8) to (15.0, 20.0, 30.0) -> distance = 5.0
        raw_frame[24], raw_frame[25], raw_frame[26] = 15.0, 20.0, 30.0

        normalized = normalize_frame_landmarks(raw_frame)
        self.assertEqual(len(normalized), FEATURE_DIM)
        # Wrist after shift must be (0.0, 0.0, 0.0)
        self.assertAlmostEqual(normalized[0], 0.0)
        self.assertAlmostEqual(normalized[1], 0.0)
        self.assertAlmostEqual(normalized[2], 0.0)
        # Index tip normalized x = (15-10)/5.0 = 1.0
        self.assertAlmostEqual(normalized[24], 1.0)

    def test_pad_or_truncate_sequence(self):
        sample_frame = [0.1] * FEATURE_DIM
        # Test short sequence padding
        short_seq = [sample_frame] * 10
        padded = pad_or_truncate_sequence(short_seq, target_length=FRAME_WINDOW_SIZE)
        self.assertEqual(len(padded), FRAME_WINDOW_SIZE)
        self.assertEqual(padded[0], sample_frame)
        self.assertEqual(padded[-1], sample_frame)

        # Test long sequence truncation
        long_seq = [sample_frame] * 50
        truncated = pad_or_truncate_sequence(long_seq, target_length=FRAME_WINDOW_SIZE)
        self.assertEqual(len(truncated), FRAME_WINDOW_SIZE)

    def test_create_sliding_windows(self):
        sample_frame = [0.1] * FEATURE_DIM
        seq_50 = [sample_frame] * 50
        windows = create_sliding_windows(seq_50, window_size=30, step_size=10)
        # For 50 frames, step 10: starts at 0, 10, 20 -> 3 windows
        self.assertEqual(len(windows), 3)
        self.assertEqual(len(windows[0]), 30)


class TestTrainingPipeline(unittest.TestCase):

    def test_vocab_50_words_count(self):
        self.assertEqual(len(VOCAB_50_WORDS), 50, "Vocab must contain exactly 50 words.")
        self.assertEqual(len(set(VOCAB_50_WORDS)), 50, "Vocab words must be unique.")

    def test_fallback_simulated_model(self):
        sim_model = FallbackSimulatedModel(VOCAB_50_WORDS)
        sample_frames = [[0.1] * FEATURE_DIM] * 30
        label, conf = sim_model.predict(sample_frames)
        self.assertIn(label, VOCAB_50_WORDS)
        self.assertGreaterEqual(conf, 0.80)

    def test_convert_to_litert_fallback(self):
        tmp_tflite = "/tmp/test_sign_model.tflite"
        if os.path.exists(tmp_tflite):
            os.remove(tmp_tflite)
        res_path = convert_model_to_litert("non_existent_model.h5", output_tflite_path=tmp_tflite)
        self.assertTrue(os.path.exists(res_path))
        self.assertGreater(os.path.getsize(res_path), 0)


class TestEvaluationMetrics(unittest.TestCase):

    def test_confusion_matrix_and_accuracy(self):
        y_true = [0, 1, 2, 0, 1]
        y_pred = [0, 1, 2, 1, 1]  # 4 correct out of 5
        acc = calculate_accuracy(y_true, y_pred)
        self.assertEqual(acc, 0.8)

        cm = compute_confusion_matrix(y_true, y_pred, num_classes=3)
        self.assertEqual(cm[0][0], 1)
        self.assertEqual(cm[0][1], 1)  # 1 true 0 misclassified as 1
        self.assertEqual(cm[1][1], 2)
        self.assertEqual(cm[2][2], 1)

    def test_evaluation_report_generation(self):
        y_true = [0, 1]
        y_pred = [0, 1]
        vocab = ["merhaba", "tesekkurler"]
        report = generate_evaluation_report(y_true, y_pred, vocab)
        self.assertEqual(report["accuracy"], 1.0)
        self.assertEqual(report["num_classes"], 2)


if __name__ == "__main__":
    unittest.main()
