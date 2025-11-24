import sys
import json
import cv2
import mediapipe as mp
import math

mp_face_mesh = mp.solutions.face_mesh

LEFT_EYE = [33, 160, 158, 133, 153, 144]
RIGHT_EYE = [362, 385, 387, 263, 373, 380]

def dist(p1, p2):
    return math.dist(p1, p2)

def ear_ratio(eye):
    p1, p2, p3, p4, p5, p6 = eye
    v1 = dist(p2, p6)
    v2 = dist(p3, p5)
    h = dist(p1, p4)
    return (v1 + v2) / (2 * h)

def detect_blink_in_image(image_path, threshold):
    """
    Detecta o EAR em uma imagem única
    """
    # Lê a imagem
    frame = cv2.imread(image_path)
    if frame is None:
        return {
            "error": "Não foi possível ler a imagem",
            "face_detected": False,
            "ear": 0.0
        }

    h, w, _ = frame.shape
    rgb = cv2.cvtColor(frame, cv2.COLOR_BGR2RGB)

    # Processa com MediaPipe
    with mp_face_mesh.FaceMesh(
        max_num_faces=1,
        refine_landmarks=True,
        min_detection_confidence=0.5,
        min_tracking_confidence=0.5
    ) as face:
        result = face.process(rgb)

        if not result.multi_face_landmarks:
            return {
                "face_detected": False,
                "ear": 0.0
            }

        # Pega os landmarks
        lm = result.multi_face_landmarks[0].landmark

        # Extrai pontos dos olhos
        left = [(int(lm[p].x * w), int(lm[p].y * h)) for p in LEFT_EYE]
        right = [(int(lm[p].x * w), int(lm[p].y * h)) for p in RIGHT_EYE]

        # Calcula EAR médio
        ear = (ear_ratio(left) + ear_ratio(right)) / 2

        return {
            "face_detected": True,
            "ear": round(ear, 4)
        }

if __name__ == "__main__":
    if len(sys.argv) < 3:
        print(json.dumps({
            "error": "Argumentos insuficientes",
            "face_detected": False,
            "ear": 0.0
        }))
        sys.exit(1)

    image_path = sys.argv[1]
    threshold = float(sys.argv[2])

    result = detect_blink_in_image(image_path, threshold)
    
    # Retorna JSON para o Java parsear
    print(json.dumps(result))
