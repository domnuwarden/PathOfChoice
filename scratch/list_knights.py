import os

drawable_dir = r"c:\Users\callm\AndroidStudioProjects\PathOfChoice\app\src\main\res\drawable"
files = [f for f in os.listdir(drawable_dir) if "abyssal" in f or "knight" in f]
print("Found drawable files:")
for f in files:
    print(f)
