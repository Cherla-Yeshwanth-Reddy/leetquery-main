import os
from datetime import datetime

# ===== CONFIG =====
PROJECT_ROOT = r"C:\Users\Yeshwanth Reddy\Desktop\leetquery-mobile"
OUTPUT_FILE = "project_dump.txt"

# File extensions to include
INCLUDE_EXTENSIONS = {
    ".kt", ".java", ".xml", ".gradle", ".kts",
    ".json", ".properties", ".sql", ".md",
    ".txt", ".yml", ".yaml"
}

# Folders to ignore
IGNORE_FOLDERS = {
    ".git",
    "build",
    ".gradle",
    ".idea",
    "node_modules",
    "dist",
    "out",
    ".next"
}

# ===== FUNCTION =====

def should_include_file(file):
    _, ext = os.path.splitext(file)
    return ext.lower() in INCLUDE_EXTENSIONS


def write_folder_structure(root, output):
    output.write("===== FOLDER STRUCTURE =====\n\n")
    for dirpath, dirnames, filenames in os.walk(root):
        # remove ignored folders
        dirnames[:] = [d for d in dirnames if d not in IGNORE_FOLDERS]

        level = dirpath.replace(root, "").count(os.sep)
        indent = "    " * level
        output.write(f"{indent}{os.path.basename(dirpath)}/\n")

        subindent = "    " * (level + 1)
        for f in filenames:
            if should_include_file(f):
                output.write(f"{subindent}{f}\n")

    output.write("\n\n")


def write_file_contents(root, output):
    output.write("===== FILE CONTENTS =====\n\n")

    for dirpath, dirnames, filenames in os.walk(root):
        dirnames[:] = [d for d in dirnames if d not in IGNORE_FOLDERS]

        for filename in filenames:
            if not should_include_file(filename):
                continue

            filepath = os.path.join(dirpath, filename)

            try:
                with open(filepath, "r", encoding="utf-8", errors="ignore") as f:
                    content = f.read()

                relative_path = os.path.relpath(filepath, root)

                output.write("\n")
                output.write("=" * 80 + "\n")
                output.write(f"FILE: {relative_path}\n")
                output.write("=" * 80 + "\n\n")
                output.write(content)
                output.write("\n\n")

            except Exception as e:
                output.write(f"ERROR reading {filepath}: {str(e)}\n")


# ===== MAIN =====

with open(OUTPUT_FILE, "w", encoding="utf-8") as output:
    output.write(f"PROJECT DUMP\n")
    output.write(f"Generated: {datetime.now()}\n")
    output.write(f"Root: {PROJECT_ROOT}\n\n")

    write_folder_structure(PROJECT_ROOT, output)
    write_file_contents(PROJECT_ROOT, output)

print(f"\nDone. Output saved to: {OUTPUT_FILE}")
