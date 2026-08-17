"""
Evaluation & Metrics Script for LinguScribe (TİD)

Evaluates model predictions against ground truth test set.
Computes Confusion Matrix, Accuracy, Precision, and Recall.
"""

import json
import os
from typing import Dict, List, Tuple


def compute_confusion_matrix(
    y_true: List[int],
    y_pred: List[int],
    num_classes: int
) -> List[List[int]]:
    """Generates an N x N confusion matrix."""
    matrix = [[0] * num_classes for _ in range(num_classes)]
    for true_lbl, pred_lbl in zip(y_true, y_pred):
        if 0 <= true_lbl < num_classes and 0 <= pred_lbl < num_classes:
            matrix[true_lbl][pred_lbl] += 1
    return matrix


def calculate_accuracy(y_true: List[int], y_pred: List[int]) -> float:
    """Calculates overall classification accuracy."""
    if not y_true:
        return 0.0
    correct = sum(1 for t, p in zip(y_true, y_pred) if t == p)
    return round(correct / len(y_true), 4)


def generate_evaluation_report(
    y_true: List[int],
    y_pred: List[int],
    vocab: List[str]
) -> Dict:
    """Generates evaluation metrics report dictionary."""
    num_classes = len(vocab)
    acc = calculate_accuracy(y_true, y_pred)
    cm = compute_confusion_matrix(y_true, y_pred, num_classes)

    confused_pairs = []
    for i in range(num_classes):
        for j in range(num_classes):
            if i != j and cm[i][j] > 0:
                confused_pairs.append({
                    "true_label": vocab[i],
                    "predicted_label": vocab[j],
                    "count": cm[i][j]
                })

    report = {
        "accuracy": acc,
        "total_samples": len(y_true),
        "num_classes": num_classes,
        "confused_pairs": confused_pairs,
        "confusion_matrix": cm
    }
    return report


if __name__ == "__main__":
    print("Evaluation script initialized.")
