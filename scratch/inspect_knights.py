import os
from PIL import Image

drawable_dir = r"c:\Users\callm\AndroidStudioProjects\PathOfChoice\app\src\main\res\drawable"
brain_dir = r"C:\Users\callm\.gemini\antigravity\brain\6a31a489-dd2f-4489-ad02-8cd537aacd2a"

orig_backup_path = os.path.join(brain_dir, "enemy_abyssal_knight_1779276212269.png")
elite_path = os.path.join(drawable_dir, "enemy_abyssal_knight_elite.png")
current_path = os.path.join(drawable_dir, "enemy_abyssal_knight.png")

print(f"Checking backup file exists: {os.path.exists(orig_backup_path)}")
print(f"Checking elite file exists: {os.path.exists(elite_path)}")
print(f"Checking current file exists: {os.path.exists(current_path)}")

if os.path.exists(orig_backup_path):
    img_backup = Image.open(orig_backup_path)
    print(f"Backup dimensions: {img_backup.size}")

if os.path.exists(elite_path):
    img_elite = Image.open(elite_path)
    print(f"Elite dimensions: {img_elite.size}")

if os.path.exists(current_path):
    img_current = Image.open(current_path)
    print(f"Current dimensions: {img_current.size}")
