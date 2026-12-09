#!/usr/bin/env python3
"""Builds the bundled offline exercise library from the public-domain
free-exercise-db dataset. Images are downloaded, resized and converted to
WebP so the app works completely offline."""
import json, os, re, sys, urllib.request, concurrent.futures
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(ROOT, "exercises.json")
ASSETS = os.path.join(ROOT, "app", "src", "main", "assets")
IMG_DIR = os.path.join(ASSETS, "exercises")
SEED_JSON = os.path.join(ASSETS, "seed", "exercises.json")

# (dataset id, Turkish name, muscle group, equipment, movement pattern)
ITEMS = [
    # ---------------- CHEST ----------------
    ("Barbell_Bench_Press_-_Medium_Grip", "Barbell Göğüs Press", "CHEST", "BARBELL", "push"),
    ("Dumbbell_Bench_Press", "Dumbbell Göğüs Press", "CHEST", "DUMBBELL", "push"),
    ("Incline_Dumbbell_Press", "Eğimli Dumbbell Press", "CHEST", "DUMBBELL", "push"),
    ("Decline_Barbell_Bench_Press", "Ters Eğimli Barbell Press", "CHEST", "BARBELL", "push"),
    ("Dumbbell_Flyes", "Dumbbell Fly", "CHEST", "DUMBBELL", "fly"),
    ("Cable_Crossover", "Cable Crossover", "CHEST", "CABLE", "fly"),
    ("Pushups", "Şınav", "CHEST", "BODYWEIGHT", "push"),
    ("Incline_Push-Up", "Eğimli Şınav", "CHEST", "BODYWEIGHT", "push"),
    ("Decline_Push-Up", "Ters Eğimli Şınav", "CHEST", "BODYWEIGHT", "push"),
    ("Butterfly", "Kelebek Makinesi", "CHEST", "MACHINE", "fly"),
    ("Machine_Bench_Press", "Makine Göğüs Press", "CHEST", "MACHINE", "push"),
    ("Dips_-_Chest_Version", "Göğüs Dips", "CHEST", "BODYWEIGHT", "push"),
    # ---------------- BACK ----------------
    ("Bent_Over_Barbell_Row", "Barbell Öne Eğilerek Row", "BACK", "BARBELL", "pull"),
    ("One-Arm_Dumbbell_Row", "Tek Kol Dumbbell Row", "BACK", "DUMBBELL", "pull"),
    ("Seated_Cable_Rows", "Oturarak Cable Row", "BACK", "CABLE", "pull"),
    ("Wide-Grip_Lat_Pulldown", "Geniş Tutuş Lat Pulldown", "BACK", "CABLE", "pull"),
    ("Pullups", "Barfiks", "BACK", "BODYWEIGHT", "pull"),
    ("Chin-Up", "Ters Tutuş Barfiks", "BACK", "BODYWEIGHT", "pull"),
    ("Inverted_Row", "Ters Row", "BACK", "BODYWEIGHT", "pull"),
    ("T-Bar_Row_with_Handle", "T-Bar Row", "BACK", "BARBELL", "pull"),
    ("Straight-Arm_Pulldown", "Düz Kol Pulldown", "BACK", "CABLE", "pull"),
    ("Dumbbell_Shrug", "Dumbbell Shrug", "BACK", "DUMBBELL", "shrug"),
    ("Barbell_Shrug", "Barbell Shrug", "BACK", "BARBELL", "shrug"),
    ("Leverage_Iso_Row", "Makine Row", "BACK", "MACHINE", "pull"),
    ("Hyperextensions_Back_Extensions", "Sırt Ekstansiyonu", "BACK", "BODYWEIGHT", "hinge"),
    # ---------------- SHOULDERS ----------------
    ("Face_Pull", "Face Pull", "SHOULDERS", "CABLE", "pull"),
    ("Barbell_Shoulder_Press", "Barbell Omuz Press", "SHOULDERS", "BARBELL", "push"),
    ("Dumbbell_Shoulder_Press", "Dumbbell Omuz Press", "SHOULDERS", "DUMBBELL", "push"),
    ("Arnold_Dumbbell_Press", "Arnold Press", "SHOULDERS", "DUMBBELL", "push"),
    ("Front_Dumbbell_Raise", "Ön Omuz Raise", "SHOULDERS", "DUMBBELL", "raise"),
    ("Lateral_Raise_-_With_Bands", "Direnç Bandı Yana Açış", "SHOULDERS", "RESISTANCE_BAND", "raise"),
    ("Bent_Over_Dumbbell_Rear_Delt_Raise_With_Head_On_Bench", "Eğilerek Arka Omuz Raise", "SHOULDERS", "DUMBBELL", "raise"),
    ("Cable_Seated_Lateral_Raise", "Oturarak Cable Yana Açış", "SHOULDERS", "CABLE", "raise"),
    ("Machine_Shoulder_Military_Press", "Makine Omuz Press", "SHOULDERS", "MACHINE", "push"),
    ("Band_Pull_Apart", "Direnç Bandı ile Omuz Açma", "SHOULDERS", "RESISTANCE_BAND", "pull"),
    ("External_Rotation_with_Band", "Direnç Bandı Dış Rotasyon", "SHOULDERS", "RESISTANCE_BAND", "rotate"),
    ("Kettlebell_Arnold_Press", "Kettlebell Arnold Press", "SHOULDERS", "KETTLEBELL", "push"),
    ("Upright_Row_-_With_Bands", "Direnç Bandı Upright Row", "SHOULDERS", "RESISTANCE_BAND", "pull"),
    # ---------------- BICEPS ----------------
    ("Barbell_Curl", "Barbell Biceps Curl", "BICEPS", "BARBELL", "curl"),
    ("Dumbbell_Bicep_Curl", "Dumbbell Biceps Curl", "BICEPS", "DUMBBELL", "curl"),
    ("Hammer_Curls", "Hammer Curl", "BICEPS", "DUMBBELL", "curl"),
    ("Preacher_Curl", "Preacher Curl", "BICEPS", "BARBELL", "curl"),
    ("Incline_Dumbbell_Curl", "Eğimli Sehpada Dumbbell Curl", "BICEPS", "DUMBBELL", "curl"),
    ("Concentration_Curls", "Konsantrasyon Curl", "BICEPS", "DUMBBELL", "curl"),
    ("Cable_Hammer_Curls_-_Rope_Attachment", "Halatlı Cable Hammer Curl", "BICEPS", "CABLE", "curl"),
    ("Machine_Bicep_Curl", "Makine Biceps Curl", "BICEPS", "MACHINE", "curl"),
    ("Zottman_Curl", "Zottman Curl", "BICEPS", "DUMBBELL", "curl"),
    ("EZ-Bar_Curl", "EZ-Bar Curl", "BICEPS", "BARBELL", "curl"),
    # ---------------- TRICEPS ----------------
    ("Close-Grip_Barbell_Bench_Press", "Yakın Tutuş Barbell Bench Press", "TRICEPS", "BARBELL", "push"),
    ("Triceps_Pushdown", "Triceps Pushdown", "TRICEPS", "CABLE", "extension"),
    ("Triceps_Pushdown_-_Rope_Attachment", "Halatlı Triceps Pushdown", "TRICEPS", "CABLE", "extension"),
    ("Cable_Rope_Overhead_Triceps_Extension", "Halatlı Üstten Triceps Ekstansiyon", "TRICEPS", "CABLE", "extension"),
    ("Bench_Dips", "Bench Dips", "TRICEPS", "BODYWEIGHT", "push"),
    ("Dips_-_Triceps_Version", "Triceps Dips", "TRICEPS", "BODYWEIGHT", "push"),
    ("EZ-Bar_Skullcrusher", "EZ-Bar Skullcrusher", "TRICEPS", "BARBELL", "extension"),
    ("Dumbbell_One-Arm_Triceps_Extension", "Tek Kol Dumbbell Triceps Ekstansiyon", "TRICEPS", "DUMBBELL", "extension"),
    ("Machine_Triceps_Extension", "Makine Triceps Ekstansiyon", "TRICEPS", "MACHINE", "extension"),
    ("Tricep_Dumbbell_Kickback", "Dumbbell Triceps Kickback", "TRICEPS", "DUMBBELL", "extension"),
    # ---------------- FOREARMS ----------------
    ("Palms-Up_Barbell_Wrist_Curl_Over_A_Bench", "Barbell Bilek Curl", "FOREARMS", "BARBELL", "curl"),
    ("Seated_Dumbbell_Palms-Up_Wrist_Curl", "Oturarak Dumbbell Bilek Curl", "FOREARMS", "DUMBBELL", "curl"),
    ("Cable_Wrist_Curl", "Cable Bilek Curl", "FOREARMS", "CABLE", "curl"),
    ("Reverse_Barbell_Curl", "Ters Barbell Curl", "FOREARMS", "BARBELL", "curl"),
    ("Wrist_Roller", "Bilek Rulosu", "FOREARMS", "NONE", "rotate"),
    ("Standing_Palms-Up_Barbell_Behind_The_Back_Wrist_Curl", "Arkadan Barbell Bilek Curl", "FOREARMS", "BARBELL", "curl"),
    # ---------------- QUADRICEPS ----------------
    ("Barbell_Squat", "Barbell Squat", "QUADRICEPS", "BARBELL", "squat"),
    ("Front_Barbell_Squat", "Ön Barbell Squat", "QUADRICEPS", "BARBELL", "squat"),
    ("Goblet_Squat", "Goblet Squat", "QUADRICEPS", "KETTLEBELL", "squat"),
    ("Dumbbell_Squat", "Dumbbell Squat", "QUADRICEPS", "DUMBBELL", "squat"),
    ("Bodyweight_Squat", "Vücut Ağırlığı Squat", "QUADRICEPS", "BODYWEIGHT", "squat"),
    ("Leg_Press", "Bacak Press", "QUADRICEPS", "MACHINE", "squat"),
    ("Leg_Extensions", "Bacak Ekstansiyon", "QUADRICEPS", "MACHINE", "extension"),
    ("Barbell_Lunge", "Barbell Lunge", "QUADRICEPS", "BARBELL", "lunge"),
    ("Dumbbell_Lunges", "Dumbbell Lunge", "QUADRICEPS", "DUMBBELL", "lunge"),
    ("Bodyweight_Walking_Lunge", "Vücut Ağırlığı Yürüyüş Lunge", "QUADRICEPS", "BODYWEIGHT", "lunge"),
    ("Barbell_Step_Ups", "Barbell Step Up", "QUADRICEPS", "BARBELL", "lunge"),
    ("Hack_Squat", "Hack Squat", "QUADRICEPS", "MACHINE", "squat"),
    ("Smith_Machine_Squat", "Smith Machine Squat", "QUADRICEPS", "MACHINE", "squat"),
    ("Split_Squat_with_Dumbbells", "Dumbbell Split Squat", "QUADRICEPS", "DUMBBELL", "lunge"),
    # ---------------- HAMSTRINGS ----------------
    ("Romanian_Deadlift", "Romen Deadlift", "HAMSTRINGS", "BARBELL", "hinge"),
    ("Stiff-Legged_Barbell_Deadlift", "Düz Bacak Barbell Deadlift", "HAMSTRINGS", "BARBELL", "hinge"),
    ("Lying_Leg_Curls", "Yatarak Bacak Curl", "HAMSTRINGS", "MACHINE", "curl"),
    ("Seated_Leg_Curl", "Oturarak Bacak Curl", "HAMSTRINGS", "MACHINE", "curl"),
    ("Good_Morning", "Good Morning", "HAMSTRINGS", "BARBELL", "hinge"),
    ("Kettlebell_One-Legged_Deadlift", "Tek Bacak Kettlebell Deadlift", "HAMSTRINGS", "KETTLEBELL", "hinge"),
    ("One-Arm_Kettlebell_Swings", "Tek Kol Kettlebell Swing", "HAMSTRINGS", "KETTLEBELL", "hinge"),
    ("Ball_Leg_Curl", "Pilates Topuyla Bacak Curl", "HAMSTRINGS", "BODYWEIGHT", "curl"),
    ("Natural_Glute_Ham_Raise", "Glute Ham Raise", "HAMSTRINGS", "BODYWEIGHT", "hinge"),
    ("Sumo_Deadlift", "Sumo Deadlift", "HAMSTRINGS", "BARBELL", "hinge"),
    # ---------------- CALVES ----------------
    ("Standing_Calf_Raises", "Ayakta Kalf Raise", "CALVES", "MACHINE", "extension"),
    ("Seated_Calf_Raise", "Oturarak Kalf Raise", "CALVES", "MACHINE", "extension"),
    ("Standing_Dumbbell_Calf_Raise", "Dumbbell Kalf Raise", "CALVES", "DUMBBELL", "extension"),
    ("Calf_Press_On_The_Leg_Press_Machine", "Bacak Press Kalf", "CALVES", "MACHINE", "extension"),
    ("Barbell_Seated_Calf_Raise", "Barbell Oturarak Kalf Raise", "CALVES", "BARBELL", "extension"),
    ("Calf_Raises_-_With_Bands", "Direnç Bandı Kalf Raise", "CALVES", "RESISTANCE_BAND", "extension"),
    ("Donkey_Calf_Raises", "Donkey Kalf Raise", "CALVES", "MACHINE", "extension"),
    # ---------------- GLUTES ----------------
    ("Barbell_Hip_Thrust", "Barbell Hip Thrust", "GLUTES", "BARBELL", "hinge"),
    ("Barbell_Glute_Bridge", "Barbell Glute Bridge", "GLUTES", "BARBELL", "hinge"),
    ("Butt_Lift_Bridge", "Kalça Köprüsü", "GLUTES", "BODYWEIGHT", "hinge"),
    ("Glute_Kickback", "Kalça Tekme", "GLUTES", "BODYWEIGHT", "hinge"),
    ("One-Legged_Cable_Kickback", "Tek Bacak Cable Kickback", "GLUTES", "CABLE", "hinge"),
    ("Hip_Extension_with_Bands", "Direnç Bandı Kalça Ekstansiyon", "GLUTES", "RESISTANCE_BAND", "hinge"),
    ("Single_Leg_Glute_Bridge", "Tek Bacak Kalça Köprüsü", "GLUTES", "BODYWEIGHT", "hinge"),
    ("Step-up_with_Knee_Raise", "Diz Kaldırmalı Step Up", "GLUTES", "BODYWEIGHT", "lunge"),
    ("Pull_Through", "Cable Pull Through", "GLUTES", "CABLE", "hinge"),
    # ---------------- ABS ----------------
    ("Crunches", "Mekik", "ABS", "BODYWEIGHT", "core"),
    ("Plank", "Plank", "ABS", "BODYWEIGHT", "core"),
    ("Hanging_Leg_Raise", "Asılarak Bacak Kaldırma", "ABS", "BODYWEIGHT", "core"),
    ("Reverse_Crunch", "Ters Mekik", "ABS", "BODYWEIGHT", "core"),
    ("Air_Bike", "Air Bike", "ABS", "BODYWEIGHT", "core"),
    ("Dead_Bug", "Dead Bug", "ABS", "BODYWEIGHT", "core"),
    ("Cable_Crunch", "Cable Mekik", "ABS", "CABLE", "core"),
    ("Ab_Roller", "Ab Roller", "ABS", "NONE", "core"),
    ("Cable_Russian_Twists", "Cable Rus Twist", "ABS", "CABLE", "core"),
    ("Leg_Pull-In", "Bacak Çekme", "ABS", "BODYWEIGHT", "core"),
    ("Decline_Crunch", "Ters Eğimli Mekik", "ABS", "BODYWEIGHT", "core"),
    ("Oblique_Crunches", "Yan Mekik", "ABS", "BODYWEIGHT", "core"),
    ("Pallof_Press", "Pallof Press", "ABS", "CABLE", "core"),
    ("Flutter_Kicks", "Flutter Kicks", "ABS", "BODYWEIGHT", "core"),
    ("Plate_Twist", "Plate Twist", "ABS", "NONE", "core"),
    ("Toe_Touchers", "Ayak Parmağı Dokunma", "ABS", "BODYWEIGHT", "core"),
    # ---------------- CARDIO ----------------
    ("Walking_Treadmill", "Yürüyüş Bandı", "CARDIO", "MACHINE", "cardio"),
    ("Jogging_Treadmill", "Koşu Bandı", "CARDIO", "MACHINE", "cardio"),
    ("Running_Treadmill", "Hızlı Koşu Bandı", "CARDIO", "MACHINE", "cardio"),
    ("Bicycling_Stationary", "Sabit Bisiklet", "CARDIO", "MACHINE", "cardio"),
    ("Recumbent_Bike", "Yatarak Bisiklet", "CARDIO", "MACHINE", "cardio"),
    ("Elliptical_Trainer", "Eliptik", "CARDIO", "MACHINE", "cardio"),
    ("Rowing_Stationary", "Kürek Makinesi", "CARDIO", "MACHINE", "cardio"),
    ("Rope_Jumping", "İp Atlama", "CARDIO", "NONE", "cardio"),
    ("Stairmaster", "Stairmaster", "CARDIO", "MACHINE", "cardio"),
    ("Skating", "Paten / Kayma", "CARDIO", "NONE", "cardio"),
    ("Trail_Running_Walking", "Doğa Yürüyüşü / Koşu", "CARDIO", "NONE", "cardio"),
    ("Prowler_Sprint", "Prowler Sprint", "CARDIO", "MACHINE", "cardio"),
    # ---------------- STRETCHING ----------------
    ("Hamstring_Stretch", "Hamstring Esnetme", "STRETCHING", "NONE", "stretch"),
    ("Quad_Stretch", "Quadriceps Esnetme", "STRETCHING", "NONE", "stretch"),
    ("Calf_Stretch_Hands_Against_Wall", "Duvar Destekli Kalf Esnetme", "STRETCHING", "NONE", "stretch"),
    ("Chest_And_Front_Of_Shoulder_Stretch", "Göğüs ve Ön Omuz Esnetme", "STRETCHING", "NONE", "stretch"),
    ("Childs_Pose", "Çocuk Pozu", "STRETCHING", "NONE", "stretch"),
    ("Cat_Stretch", "Kedi Esnetme", "STRETCHING", "NONE", "stretch"),
    ("Overhead_Triceps", "Üstten Triceps Esnetme", "STRETCHING", "NONE", "stretch"),
    ("Standing_Biceps_Stretch", "Ayakta Biceps Esnetme", "STRETCHING", "NONE", "stretch"),
    ("Seated_Glute", "Oturarak Kalça Esnetme", "STRETCHING", "NONE", "stretch"),
    ("Kneeling_Hip_Flexor", "Diz Çökerek Kalça Fleksör Esnetme", "STRETCHING", "NONE", "stretch"),
    ("Worlds_Greatest_Stretch", "Dünyanın En İyi Esnetmesi", "STRETCHING", "NONE", "stretch"),
    ("Shoulder_Stretch", "Omuz Esnetme", "STRETCHING", "NONE", "stretch"),
    ("Side_Neck_Stretch", "Yan Boyun Esnetme", "STRETCHING", "NONE", "stretch"),
    ("Ankle_Circles", "Ayak Bileği Çevirme", "STRETCHING", "NONE", "stretch"),
    ("Wrist_Circles", "Bilek Çevirme", "STRETCHING", "NONE", "stretch"),
    ("90_90_Hamstring", "90/90 Hamstring Esnetme", "STRETCHING", "NONE", "stretch"),
    # ---------------- FULL BODY ----------------
    ("Barbell_Deadlift", "Barbell Deadlift", "FULL_BODY", "BARBELL", "hinge"),
    ("Kettlebell_Thruster", "Kettlebell Thruster", "FULL_BODY", "KETTLEBELL", "squat"),
    ("Clean_and_Press", "Clean and Press", "FULL_BODY", "BARBELL", "push"),
    ("Kettlebell_Turkish_Get-Up_Squat_style", "Kettlebell Turkish Get-Up", "FULL_BODY", "KETTLEBELL", "core"),
    ("Burpees", "Burpee", "FULL_BODY", "BODYWEIGHT", "cardio"),
    ("Mountain_Climbers", "Dağcı", "FULL_BODY", "BODYWEIGHT", "cardio"),
]

MUSCLE_MAP = {
    "chest": "CHEST", "lats": "BACK", "middle back": "BACK", "lower back": "BACK",
    "traps": "BACK", "shoulders": "SHOULDERS", "biceps": "BICEPS", "triceps": "TRICEPS",
    "forearms": "FOREARMS", "quadriceps": "QUADRICEPS", "hamstrings": "HAMSTRINGS",
    "calves": "CALVES", "glutes": "GLUTES", "abdominals": "ABS",
    "adductors": "GLUTES", "abductors": "GLUTES", "neck": "SHOULDERS",
}

DIFF_MAP = {"beginner": "BEGINNER", "intermediate": "INTERMEDIATE", "expert": "ADVANCED"}

PATTERN_TR = {
    "push": [
        "Başlangıç pozisyonunda omuzlarınızı geriye ve aşağıya yerleştirin.",
        "Direnci kontrollü biçimde iterek hareketi başlatın.",
        "Zorlanma noktasında dirsekleri tamamen kilitlemeden durun.",
        "Ağırlığı aynı kontrollü tempoda başlangıç pozisyonuna indirin.",
    ],
    "pull": [
        "Başlangıç pozisyonunda gövdenizi nötr ve sabit tutun.",
        "Direnci dirseklerle geriye doğru çekin, kürek kemiklerini birleştirin.",
        "Tepe noktasında bir an durun; omuzlarınızı kulağınıza doğru çekmeyin.",
        "Ağırlığı yavaşça ve kontrol ederek geri bırakın.",
    ],
    "fly": [
        "Başlangıç pozisyonunda dirseklerde hafif bir bükülme bırakın.",
        "Kolları geniş bir yay çizerek kontrollüce birleştirin.",
        "Göğüs kaslarının sıkıştığını hissedin, omuzları öne çıkarmayın.",
        "Ağırlığı aynı yay üzerinden yavaşça açın.",
    ],
    "squat": [
        "Ayaklarınızı omuz genişliğinde açın ve gövdenizi dik tutun.",
        "Kalçanızı geriye vererek dizlerinizi ayak yönünde bükün.",
        "Uyluklar yere paralel olana kadar kontrollüce çömelin.",
        "Topuklarınızdan güç alarak başlangıç pozisyonuna dönün.",
    ],
    "hinge": [
        "Ayaklarınızı kalça genişliğinde açın, dizler hafif bükülü olsun.",
        "Kalçanızı geriye iterek gövdenizi öne eğin; sırtınız nötr kalsın.",
        "Ağırlığı bacaklarınıza yakın tutun ve hamstringlerde gerginlik hissedin.",
        "Kalça ve karın kaslarınızı sıkarak gövdenizi dikleştirin.",
    ],
    "lunge": [
        "Dik durun; adım atacağınız yönde dengenizi koruyun.",
        "Bir bacakla öne veya geriye kontrollü bir adım alın.",
        "Ön diz yaklaşık 90 derece bükülene kadar inin; öne doğru aşırı eğilmeyin.",
        "Ön bacağınızdan güç alarak başlangıç pozisyonuna dönün.",
    ],
    "curl": [
        "Dirseklerinizi gövdenize yakın ve sabit tutun.",
        "Ağırlığı dirsekten bükerek kontrollüce kaldırın.",
        "Tepe noktasında kası bir an sıkın; momentum kullanmayın.",
        "Ağırlığı yavaşça başlangıç pozisyonuna indirin.",
    ],
    "extension": [
        "Başlangıç pozisyonunda eklem açınızı ve duruşunuzu koruyun.",
        "Direnci yalnızca hedef eklemden hareket ettirerek uzatın.",
        "Tepe noktasında kısa bir duraklama yapın.",
        "Ağırlığı kontrol ederek başlangıç açısına geri getirin.",
    ],
    "raise": [
        "Gövdenizi sabit tutun, kolları hafif bükülü konumlandırın.",
        "Ağırlığı omuz hizasına doğru kontrollüce kaldırın.",
        "Boyun ve omuzları sıkıştırmadan hareketin sınırında durun.",
        "Ağırlığı yavaşça ve kontrollü biçimde indirin.",
    ],
    "shrug": [
        "Kollarınızı düz tutun ve omuzlarınızı aşağıda başlatın.",
        "Omuzlarınızı kulaklarınıza doğru yukarı çekin; boynunuzu öne itmeyin.",
        "Tepe noktasında trapez kaslarını bir an sıkın.",
        "Omuzları kontrollüce başlangıç pozisyonuna indirin.",
    ],
    "rotate": [
        "Duruşunuzu sabitleyin ve hareket eden eklemi hizalayın.",
        "Dönüşü yalnızca hedef eklemden ve kontrollü hızda yapın.",
        "Hareket açıklığının sonunda zorlamayın.",
        "Başlangıç pozisyonuna yavaşça dönün.",
    ],
    "core": [
        "Gövdenizi nötr pozisyonda hizalayın ve karın kaslarınızı sıkın.",
        "Nefesinizi tutmadan hareketi kontrollüce başlatın.",
        "Belinizin aşırı çukurlaşmasını önleyerek hareketi tamamlayın.",
        "Kas kontrolünü kaybetmeden başlangıç pozisyonuna dönün.",
    ],
    "cardio": [
        "Rahat bir tempoda başlayın ve duruşunuzu koruyun.",
        "Nefesinizi ritmik tutarak tempoyu kademeli artırın.",
        "Konuşabileceğiniz bir yoğunlukta kalın; aşırı zorlanmayın.",
        "Soğuma için tempoyu yavaşça düşürerek bitirin.",
    ],
    "stretch": [
        "Hareketi yavaşça alın ve rahat bir gerginlik noktasında durun.",
        "Nefesinizi tutmayın; derin ve sakin nefes alın.",
        "Gerginliği 20-30 saniye koruyun; ağrı hissederseniz bırakın.",
        "Hareketi sarsmadan yavaşça sonlandırın.",
    ],
}

PATTERN_EN = {
    "push": ["Set your shoulders back and down.", "Press the resistance with control.", "Stop just before locking the elbows.", "Lower back to the start slowly."],
    "pull": ["Keep your torso neutral and stable.", "Pull with your elbows and squeeze the shoulder blades.", "Pause briefly without shrugging.", "Return the weight under control."],
    "fly": ["Keep a soft bend in the elbows.", "Bring the arms together in a controlled arc.", "Squeeze the chest without rolling the shoulders forward.", "Open the arms slowly along the same arc."],
    "squat": ["Stand with feet shoulder-width apart.", "Sit the hips back and bend the knees in line with the toes.", "Descend until the thighs are about parallel.", "Drive through the heels to stand tall."],
    "hinge": ["Stand with feet hip-width apart and knees soft.", "Push the hips back and hinge forward with a neutral spine.", "Keep the weight close and feel the hamstrings lengthen.", "Squeeze the glutes to return to standing."],
    "lunge": ["Stand tall and keep your balance.", "Step forward or back with control.", "Lower until the front knee is about 90 degrees.", "Drive through the front leg to return."],
    "curl": ["Keep the elbows close to the body.", "Curl the weight with control.", "Squeeze briefly at the top without swinging.", "Lower slowly to the start."],
    "extension": ["Set your joint angle and posture.", "Extend only through the target joint.", "Pause briefly at the end range.", "Return under control."],
    "raise": ["Keep the torso still and elbows soft.", "Raise the weight to shoulder height.", "Stop before shrugging or pinching the neck.", "Lower slowly and with control."],
    "shrug": ["Start with the arms straight and shoulders down.", "Shrug the shoulders toward the ears without pushing the neck forward.", "Squeeze the traps briefly.", "Lower with control."],
    "rotate": ["Stabilise your posture and align the joint.", "Rotate slowly through the target joint only.", "Do not force the end range.", "Return slowly to the start."],
    "core": ["Brace your core and keep the spine neutral.", "Start the movement without holding your breath.", "Avoid arching the lower back.", "Return while keeping tension."],
    "cardio": ["Start at an easy pace with good posture.", "Keep breathing rhythmically and build gradually.", "Stay at a conversational intensity.", "Cool down by slowing the pace."],
    "stretch": ["Ease into the stretch and stop at mild tension.", "Breathe deeply and do not hold your breath.", "Hold for 20-30 seconds and release if it hurts.", "Come out of the stretch slowly."],
}

MISTAKES_TR = {
    "push": ["Aşırı ağırlık seçip omuzları öne çıkarmak", "Dirsekleri tamamen kilitlemek", "Hareketi hızlı ve sarsıntılı yapmak"],
    "pull": ["Gövdeyi sallayarak momentum kullanmak", "Omuzları kulaklara doğru çekmek", "Ağırlığı kontrolsüz bırakmak"],
    "fly": ["Dirsekleri aşırı bükmek", "Omuzları öne yuvarlamak", "Çok geniş açıyla zorlamak"],
    "squat": ["Dizlerin içe doğru çökmesi", "Topukların yerden kalkması", "Belin aşırı çukurlaşması"],
    "hinge": ["Sırtı yuvarlamak", "Ağırlığı vücuttan uzak tutmak", "Dizleri aşırı bükmek"],
    "lunge": ["Ön dizin ayak parmaklarını aşması", "Gövdenin aşırı öne eğilmesi", "Adımın çok kısa olması"],
    "curl": ["Dirsekleri öne taşımak", "Gövdeyi sallamak", "Ağırlığı çok hızlı indirmek"],
    "extension": ["Eklem dışından momentum almak", "Aşırı ağırlıkla eklemi zorlamak", "Hareket açıklığını kısa tutmak"],
    "raise": ["Omuzları yukarı kaldırmak", "Ağırlığı savurmak", "Boynu sıkıştırmak"],
    "shrug": ["Boynu öne itmek", "Kolları bükmek", "Hareketi çok hızlı yapmak"],
    "rotate": ["Gövdeyi döndürmek", "Eklem açıklığını zorlamak", "Ağırlıkla hız kazanmak"],
    "core": ["Nefesi tutmak", "Beli aşırı çukurlaştırmak", "Boyundan çekmek"],
    "cardio": ["Ani tempo artışı", "Nefesi tutmak", "Duruşun bozulması"],
    "stretch": ["Sarsıntılı esnetme", "Ağrı noktasına kadar zorlamak", "Nefesi tutmak"],
}

MISTAKES_EN = {
    "push": ["Using too much weight and rolling the shoulders forward", "Locking the elbows completely", "Moving fast and jerky"],
    "pull": ["Swinging the torso for momentum", "Shrugging the shoulders to the ears", "Dropping the weight"],
    "fly": ["Over-bending the elbows", "Rolling the shoulders forward", "Forcing a very wide range"],
    "squat": ["Knees collapsing inward", "Heels lifting off the floor", "Excessive lower-back arch"],
    "hinge": ["Rounding the back", "Holding the weight away from the body", "Over-bending the knees"],
    "lunge": ["Front knee travelling too far past the toes", "Leaning the torso too far forward", "Taking a very short step"],
    "curl": ["Letting the elbows drift forward", "Swinging the torso", "Lowering too fast"],
    "extension": ["Using momentum", "Forcing the joint with too much weight", "Using a very short range"],
    "raise": ["Shrugging the shoulders", "Swinging the weight", "Pinching the neck"],
    "shrug": ["Pushing the neck forward", "Bending the arms", "Moving too fast"],
    "rotate": ["Rotating the torso instead", "Forcing the end range", "Using speed with weight"],
    "core": ["Holding your breath", "Arching the lower back", "Pulling with the neck"],
    "cardio": ["Sudden pace increases", "Holding your breath", "Breaking posture"],
    "stretch": ["Bouncing", "Forcing into pain", "Holding your breath"],
}

BREATH_TR = {
    "stretch": "Rahat ve derin nefes alın; gerginlik sırasında nefesinizi tutmayın.",
    "cardio": "Ritmik nefes alın; tempo arttıkça nefesinizi düzenli tutun.",
    "core": "Zorlanma fazında nefes verin; bel ve karın bölgesindeki gerginliği koruyun.",
}
BREATH_TR_DEFAULT = "Zorlanma fazında nefes verin, başlangıç pozisyonuna dönerken nefes alın. Nefesinizi tutmayın."
BREATH_EN = {
    "stretch": "Breathe slowly and deeply; never hold your breath while stretching.",
    "cardio": "Breathe rhythmically and keep your breathing controlled as the pace rises.",
    "core": "Exhale during effort and keep your core braced.",
}
BREATH_EN_DEFAULT = "Exhale during the effort and inhale on the return. Do not hold your breath."


def esc(s):
    return s.replace("\\", "\\\\").replace('"', '\\"').replace("\n", " ")

def main():
    data = {e["id"]: e for e in json.load(open(SRC, encoding="utf-8"))}
    os.makedirs(os.path.join(ASSETS, "seed"), exist_ok=True)
    os.makedirs(IMG_DIR, exist_ok=True)

    selected = []
    missing = []
    for ds_id, tr_name, muscle, equipment, pattern in ITEMS:
        if ds_id not in data:
            missing.append(ds_id)
            continue
        e = data[ds_id]
        if not e.get("images") or len(e["images"]) < 2:
            missing.append(ds_id + " (images)")
            continue
        selected.append((ds_id, tr_name, muscle, equipment, pattern, e))

    if missing:
        print("MISSING:", missing)
    print("Selected:", len(selected))

    # Alternatives: same muscle, compatible equipment, closest difficulty.
    out = []
    for idx, (ds_id, tr_name, muscle, equipment, pattern, e) in enumerate(selected):
        alts = []
        for other in selected:
            oid, _, om, oe, _, _ = other
            if oid == ds_id:
                continue
            if om == muscle and (oe == equipment or oe in ("BODYWEIGHT", "NONE")):
                alts.append(oid)
        alts = alts[:3]
        secondary = []
        for m in e.get("secondaryMuscles", []):
            mapped = MUSCLE_MAP.get(m)
            if mapped and mapped != muscle and mapped not in secondary:
                secondary.append(mapped)

        slug = ds_id
        out.append({
            "id": slug,
            "nameTr": tr_name,
            "nameEn": e["name"],
            "muscle": muscle,
            "secondary": secondary,
            "equipment": equipment,
            "difficulty": DIFF_MAP.get(e.get("level", "beginner"), "BEGINNER"),
            "descriptionTr": f"{tr_name}, {muscle.lower()} bölgesini hedefleyen bir {pattern} hareketidir. "
                             f"{equipment.title()} ekipmanı ile kontrollü tempoda uygulanır.",
            "descriptionEn": f"{e['name']} is a {pattern} movement that targets the {muscle.lower()} region. "
                             f"Perform it with controlled tempo using {equipment.lower()} equipment.",
            "instructionsTr": PATTERN_TR[pattern],
            "instructionsEn": e.get("instructions", []) or PATTERN_EN[pattern],
            "breathingTr": BREATH_TR.get(pattern, BREATH_TR_DEFAULT),
            "breathingEn": BREATH_EN.get(pattern, BREATH_EN_DEFAULT),
            "mistakesTr": MISTAKES_TR[pattern],
            "mistakesEn": MISTAKES_EN[pattern],
            "safetyTr": [
                "Isınma setleriyle başlayın ve hareket açıklığınızı kademeli artırın.",
                "Keskin ağrı, baş dönmesi veya nefes darlığı olursa hemen durun.",
                "Mevcut bir sakatlığınız varsa egzersizi sağlık uzmanınıza danışmadan zorlamayın.",
            ],
            "safetyEn": [
                "Start with warm-up sets and increase range gradually.",
                "Stop immediately if you feel sharp pain, dizziness or breathlessness.",
                "If you have an injury, do not push this exercise without advice from a health professional.",
            ],
            "startImage": f"exercises/{slug}/0.webp",
            "endImage": f"exercises/{slug}/1.webp",
            "startImageRemote": "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/" + e["images"][0],
            "endImageRemote": "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/" + e["images"][1],
            "alternatives": alts,
        })

    with open(SEED_JSON, "w", encoding="utf-8") as f:
        json.dump(out, f, ensure_ascii=False, indent=1)
    print("Wrote", SEED_JSON)

    # Download and convert images.
    def fetch(item):
        slug = item["id"]
        dest_dir = os.path.join(IMG_DIR, slug)
        os.makedirs(dest_dir, exist_ok=True)
        for i, key in enumerate(("startImageRemote", "endImageRemote")):
            url = item[key]
            local = os.path.join(dest_dir, f"{i}.webp")
            if os.path.exists(local) and os.path.getsize(local) > 500:
                continue
            for attempt in range(4):
                try:
                    req = urllib.request.Request(url, headers={"User-Agent": "GymFlow-Build/1.0"})
                    with urllib.request.urlopen(req, timeout=45) as r:
                        raw = r.read()
                    tmp = os.path.join(dest_dir, f"tmp{i}.jpg")
                    with open(tmp, "wb") as f:
                        f.write(raw)
                    img = Image.open(tmp).convert("RGB")
                    img.thumbnail((640, 640), Image.LANCZOS)
                    # pad to square with the dataset's black background
                    side = max(img.size)
                    canvas = Image.new("RGB", (side, side), (11, 13, 12))
                    canvas.paste(img, ((side - img.width)//2, (side - img.height)//2))
                    canvas.save(local, "WEBP", quality=80, method=6)
                    os.remove(tmp)
                    return slug, i, True
                except Exception as ex:
                    if attempt == 3:
                        return slug, i, str(ex)
        return slug, -1, True

    with concurrent.futures.ThreadPoolExecutor(max_workers=8) as pool:
        results = list(pool.map(fetch, out))
    failures = [r for r in results if r[2] is not True]
    print("Images failures:", failures)
    print("Done")


if __name__ == "__main__":
    main()
