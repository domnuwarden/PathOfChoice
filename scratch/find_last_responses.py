import json
import os

transcript_path = r"C:\Users\callm\.gemini\antigravity\brain\6a31a489-dd2f-4489-ad02-8cd537aacd2a\.system_generated\logs\transcript.jsonl"
output_path = r"C:\Users\callm\AndroidStudioProjects\PathOfChoice\scratch\step_2828.txt"

if os.path.exists(transcript_path):
    with open(transcript_path, 'r', encoding='utf-8') as f:
        lines = f.readlines()
    
    for line in lines:
        try:
            step = json.loads(line)
            if step.get("step_index") == 2828:
                with open(output_path, 'w', encoding='utf-8') as out_f:
                    out_f.write(step["content"])
                print("Written to file successfully.")
                break
        except Exception as e:
            print("Error parsing line", e)
else:
    print("Transcript not found")
