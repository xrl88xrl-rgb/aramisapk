from pathlib import Path
p=Path(r"D:\mama\android\app\src\main\java\com\oncologia\tumormama\ui\screens\LoginScreen.kt")
b=p.read_bytes()
# find Acceso
idx=b.find(b'Acceso Cl')
chunk=b[idx:idx+40]
print(chunk)
print(list(chunk))
