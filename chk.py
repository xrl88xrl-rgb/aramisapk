import pathlib, re
root=pathlib.Path(r"D:\mama\android")
# Fix by replacing any remaining U+FFFD (replacement char) sequences contextually? 
# But scan said 0. Let's check for actual U+FFFD char codepoint.
for p in root.rglob('*.kt'):
    t=p.read_text(encoding='utf-8',errors='replace')
    if chr(0xFFFD) in t:
        print('FFFD',p)
# Also check xml/md
for p in root.rglob('*'):
    if p.suffix in {'.xml','.md','.kts','.properties','.pro','.toml'}:
        t=p.read_text(encoding='utf-8',errors='replace')
        if chr(0xFFFD) in t:
            print('FFFD',p)
