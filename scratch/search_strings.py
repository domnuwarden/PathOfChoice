import xml.etree.ElementTree as ET

strings_path = r"c:\Users\callm\AndroidStudioProjects\PathOfChoice\app\src\main\res\values\strings.xml"

try:
    tree = ET.parse(strings_path)
    root = tree.getroot()
    for child in root:
        name = child.attrib.get("name", "")
        if any(k in name for k in ["lock", "level_required", "req"]):
            print(f"Key: {name} | Value: {child.text}")
except Exception as e:
    print("Error reading strings.xml", e)
