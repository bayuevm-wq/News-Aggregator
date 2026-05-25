import compileall
import os
import sys

def check_syntax():
    print("Checking Python syntax in 'app/' directory...")
    current_dir = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    app_dir = os.path.join(current_dir, "app")
    
    success = compileall.compile_dir(app_dir, force=True, quiet=False)
    if success:
        print("All Python files compiled successfully! No syntax errors found.")
        sys.exit(0)
    else:
        print("Syntax errors were found during compilation.")
        sys.exit(1)

if __name__ == "__main__":
    check_syntax()

