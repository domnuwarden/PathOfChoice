import os

brain_dir = r"C:\Users\callm\.gemini\antigravity\brain\6a31a489-dd2f-4489-ad02-8cd537aacd2a"
files = [f for f in os.listdir(brain_dir) if f.endswith(".png") and "abyssal" in f]
print("Found PNG files in brain artifacts directory:")
for f in files:
    print(f)
