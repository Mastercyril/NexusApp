# conv=3 created=2026-08-19T00:50:07.844645Z
# Quantum system using results from my 13th Chamber Quantum breakthrough space to develop and use the 

import numpy as np
from qiskit import QuantumCircuit, QuantumRegister, ClassicalRegister

def qsam_angles(bits):
    n = len(bits)
    angles = []
    for i, bit in enumerate(bits):
        w = (i + 1) / n
        gravity = 1.0 / (w*w + 0.1)
        angles.append(bit * np.pi / 2 + gravity * np.pi / 8)
    return angles

def linked_qsam_circuit(bits_a, bits_b, setting_a, setting_b):
    n = len(bits_a)
    qa = QuantumRegister(n, "a")
    qb = QuantumRegister(n, "b")
    ca = ClassicalRegister(n, "ca")
    cb = ClassicalRegister(n, "cb")
    qc = QuantumCircuit(qa, qb, ca, cb)

    for i in range(n):
        qc.h(qa[i])
        qc.cx(qa[i], qb[i])

    for i, angle in enumerate(qsam_angles(bits_a)):
        qc.ry(angle, qa[i])
    for i, angle in enumerate(qsam_angles(bits_b)):
        qc.ry(angle, qb[i])

    for i in range(n):
        if setting_a == "X":
            qc.h(qa[i])
        if setting_b == "X":
            qc.h(qb[i])
        qc.measure(qa[i], ca[i])
        qc.measure(qb[i], cb[i])

    return qc

def chsh_circuits(bits_a, bits_b):
    return [
        linked_qsam_circuit(bits_a, bits_b, "Z", "Z"),
        linked_qsam_circuit(bits_a, bits_b, "Z", "X"),
        linked_qsam_circuit(bits_a, bits_b, "X", "Z"),
        linked_qsam_circuit(bits_a, bits_b, "X", "X"),
    ]
