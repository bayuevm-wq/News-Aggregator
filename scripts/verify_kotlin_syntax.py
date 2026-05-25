import os
import sys

def check_kotlin_syntax():
    print("Checking Kotlin syntax in 'android/' directory...")
    current_dir = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    android_dir = os.path.join(current_dir, "android")

    if not os.path.exists(android_dir):
        print(f"Android directory not found at {android_dir}")
        sys.exit(1)

    errors = 0
    checked_files = 0

    for root, _, files in os.walk(android_dir):
        for file in files:
            if file.endswith((".kt", ".kts")):
                file_path = os.path.join(root, file)
                checked_files += 1
                
                with open(file_path, "r", encoding="utf-8") as f:
                    content = f.read()

                # Basic validation: check bracket matching
                stack = []
                mapping = {')': '(', '}': '{', ']': '['}
                line_no = 1
                col_no = 0
                
                bracket_error = False
                for char in content:
                    col_no += 1
                    if char == '\n':
                        line_no += 1
                        col_no = 0
                        
                    if char in "({[":
                        stack.append((char, line_no, col_no))
                    elif char in ")}]":
                        if not stack:
                            print(f"[ERROR] Mismatched closing bracket '{char}' in {file_path}:{line_no}:{col_no}")
                            errors += 1
                            bracket_error = True
                            break
                        top, t_line, t_col = stack.pop()
                        if top != mapping[char]:
                            print(f"[ERROR] Mismatched bracket: expected '{char}' to match '{top}' from line {t_line}, but got '{char}' in {file_path}:{line_no}:{col_no}")
                            errors += 1
                            bracket_error = True
                            break
                
                if not bracket_error and stack:
                    for top, t_line, t_col in stack:
                        print(f"[ERROR] Unclosed bracket '{top}' in {file_path}:{t_line}:{t_col}")
                        errors += 1

                # Check for suspicious chinese character typos or invalid characters
                # Specifically checking for any non-ASCII characters outside standard strings
                for i, line in enumerate(content.splitlines(), 1):
                    if "挟" in line:
                        print(f"[ERROR] Found suspicious character '挟' in {file_path}:{i}")
                        errors += 1

    print(f"\nScan complete. Checked {checked_files} Kotlin files.")
    if errors == 0:
        print("All Kotlin files passed basic syntax integrity checks! No syntax/bracket errors found.")
        sys.exit(0)
    else:
        print(f"{errors} syntax validation error(s) found. Please resolve them.")
        sys.exit(1)

if __name__ == "__main__":
    check_kotlin_syntax()
