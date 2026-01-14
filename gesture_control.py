import cv2
import mediapipe as mp
import pyautogui
import time
import numpy as np

# MediaPipe Tasks API
BaseOptions = mp.tasks.BaseOptions
HandLandmarker = mp.tasks.vision.HandLandmarker
HandLandmarkerOptions = mp.tasks.vision.HandLandmarkerOptions
VisionRunningMode = mp.tasks.vision.RunningMode

# Initialize Camera
cap = cv2.VideoCapture(0)
width = 640
height = 480
cap.set(3, width)
cap.set(4, height)

# Create Landmarker
options = HandLandmarkerOptions(
    base_options=BaseOptions(model_asset_path='hand_landmarker.task'),
    running_mode=VisionRunningMode.VIDEO,
    num_hands=1
)

print("Gesture Control Started. Use your Index Finger to control the snake.")
print("Center: Neutral | Move: Up/Down/Left/Right")
print("Press 'q' to quit.")

with HandLandmarker.create_from_options(options) as landmarker:
    start_time = time.time()
    
    while True:
        success, img = cap.read()
        if not success:
            continue

        # Flip image for mirror effect
        img = cv2.flip(img, 1)
        
        # Convert BGR to RGB for MediaPipe
        imgRGB = cv2.cvtColor(img, cv2.COLOR_BGR2RGB)
        
        # Create MediaPipe Image
        mp_image = mp.Image(image_format=mp.ImageFormat.SRGB, data=imgRGB)
        
        # Time in ms
        timestamp_ms = int((time.time() - start_time) * 1000)
        
        # Detect
        result = landmarker.detect_for_video(mp_image, timestamp_ms)

        # Process results
        if result.hand_landmarks:
            for hand_landmarks in result.hand_landmarks:
                # hand_landmarks is a list of NormalizedLandmark
                
                # Get Index Finger Tip (Index 8)
                index_finger_tip = hand_landmarks[8]
                
                cx, cy = int(index_finger_tip.x * width), int(index_finger_tip.y * height)
                
                # Draw circle on finger tip
                cv2.circle(img, (cx, cy), 15, (255, 0, 255), cv2.FILLED)
                
                # Define Navigation Zones (Central Area)
                dead_zone = 100
                center_x = width // 2
                center_y = height // 2
                
                if cy < center_y - dead_zone:
                    pyautogui.press('up')
                    cv2.putText(img, "UP", (10, 70), cv2.FONT_HERSHEY_PLAIN, 3, (0, 255, 0), 3)
                elif cy > center_y + dead_zone:
                    pyautogui.press('down')
                    cv2.putText(img, "DOWN", (10, 70), cv2.FONT_HERSHEY_PLAIN, 3, (0, 255, 0), 3)
                elif cx < center_x - dead_zone:
                    pyautogui.press('left')
                    cv2.putText(img, "LEFT", (10, 70), cv2.FONT_HERSHEY_PLAIN, 3, (0, 255, 0), 3)
                elif cx > center_x + dead_zone:
                    pyautogui.press('right')
                    cv2.putText(img, "RIGHT", (10, 70), cv2.FONT_HERSHEY_PLAIN, 3, (0, 255, 0), 3)
                else:
                     cv2.putText(img, "NEUTRAL", (10, 70), cv2.FONT_HERSHEY_PLAIN, 3, (255, 255, 0), 3)

                # Draw dead zone
                cv2.rectangle(img, (center_x - dead_zone, center_y - dead_zone), 
                              (center_x + dead_zone, center_y + dead_zone), (255, 255, 255), 2)

        cv2.imshow("Gesture Control", img)
        
        if cv2.waitKey(1) & 0xFF == ord('q'):
            break

cap.release()
cv2.destroyAllWindows()
