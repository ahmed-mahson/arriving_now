import os, glob
roots = [r'E:\arriving_now\android\app\src\main\java', r'E:\arriving_now\android\app\src\main\res']
bad = []
for root in roots:
    for dirpath, _, files in os.walk(root):
        for f in files:
            if f.endswith(('.kt', '.xml', '.kts')):
                p = os.path.join(dirpath, f)
                try:
                    s = open(p, encoding='utf-8', errors='replace').read()
                except Exception:
                    continue
                for i, line in enumerate(s.splitlines(), 1):
                    if '\ufffd' in line:
                        bad.append((p, i, line.strip()[:120]))
for p, i, line in bad:
    print(f'{p}:{i}: {line}')
print('total', len(bad))
