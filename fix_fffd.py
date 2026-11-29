import pathlib
root=pathlib.Path(r"D:\mama\android")
exts={'.kt','.xml','.kts','.md','.pro','.toml','.properties','.txt'}
# Map corrupted sequences (U+FFFD pairs) to correct chars
m={
'Cl\uFFFD\uFFFDnica':'Clínica','cl\uFFFD\uFFFDnica':'clínica','Cl\uFFFD\uFFFDnico':'Clínico','cl\uFFFD\uFFFDnico':'clínico','cl\uFFFD\uFFFDnicos':'clínicos',
'Oncol\uFFFD\uFFFDgica':'Oncológica','Oncol\uFFFD\uFFFDgico':'Oncológico','oncol\uFFFD\uFFFDgico':'oncológico',
'Estimaci\uFFFD\uFFFDn':'Estimación','estimaci\uFFFD\uFFFDn':'estimación','investigaci\uFFFD\uFFFDn':'investigación',
'Sesi\uFFFD\uFFFDn':'Sesión','sesi\uFFFD\uFFFDn':'sesión','contrase\uFFFD\uFFFDa':'contraseña','Contrase\uFFFD\uFFFDa':'Contraseña',
'conexi\uFFFD\uFFFDn':'conexión','Conexi\uFFFD\uFFFDn':'Conexión','informaci\uFFFD\uFFFDn':'información','navegaci\uFFFD\uFFFDn':'navegación',
'secci\uFFFD\uFFFDn':'sección','Secci\uFFFD\uFFFDn':'Sección','Descripci\uFFFD\uFFFDn':'Descripción','descripci\uFFFD\uFFFDn':'descripción',
'Configuraci\uFFFD\uFFFDn':'Configuración','configuraci\uFFFD\uFFFDn':'configuración','Ejecuci\uFFFD\uFFFDn':'Ejecución','Generaci\uFFFD\uFFFDn':'Generación',
'Depuraci\uFFFD\uFFFDn':'Depuración','depuraci\uFFFD\uFFFDn':'depuración','Gesti\uFFFD\uFFFDn':'Gestión','compilaci\uFFFD\uFFFDn':'compilación',
'Aplicaci\uFFFD\uFFFDn':'Aplicación','aplicaci\uFFFD\uFFFDn':'aplicación','autenticaci\uFFFD\uFFFDn':'autenticación','validaci\uFFFD\uFFFDn':'validación',
'edici\uFFFD\uFFFDn':'edición','eliminaci\uFFFD\uFFFDn':'eliminación','acci\uFFFD\uFFFDn':'acción','Acci\uFFFD\uFFFDn':'Acción','selecci\uFFFD\uFFFDn':'selección',
'opci\uFFFD\uFFFDn':'opción','Opci\uFFFD\uFFFDn':'Opción','notificaci\uFFFD\uFFFDn':'notificación','versi\uFFFD\uFFFDn':'versión','Versi\uFFFD\uFFFDn':'Versión',
'revisi\uFFFD\uFFFDn':'revisión','decisi\uFFFD\uFFFDn':'decisión','combinaci\uFFFD\uFFFDn':'combinación','Combinaci\uFFFD\uFFFDn':'Combinación',
'observaci\uFFFD\uFFFDn':'observación','intervenci\uFFFD\uFFFDn':'intervención','poblaci\uFFFD\uFFFDn':'población','atenci\uFFFD\uFFFDn':'atención','Atenci\uFFFD\uFFFDn':'Atención',
'prevenci\uFFFD\uFFFDn':'prevención','protecci\uFFFD\uFFFDn':'protección','Protecci\uFFFD\uFFFDn':'Protección','Evaluaci\uFFFD\uFFFDn':'Evaluación','evaluaci\uFFFD\uFFFDn':'evaluación',
'Diagn\uFFFD\uFFFDstico':'Diagnóstico','diagn\uFFFD\uFFFDstico':'diagnóstico','C\uFFFD\uFFFDlculo':'Cálculo','c\uFFFD\uFFFDlculo':'cálculo','t\uFFFD\uFFFDtulo':'título','T\uFFFD\uFFFDtulo':'Título',
'm\uFFFD\uFFFDdulo':'módulo','M\uFFFD\uFFFDdulo':'Módulo','m\uFFFD\uFFFDtodo':'método','M\uFFFD\uFFFDtodo':'Método','m\uFFFD\uFFFDximo':'máximo','M\uFFFD\uFFFDximo':'Máximo','m\uFFFD\uFFFDnimo':'mínimo','M\uFFFD\uFFFDnimo':'Mínimo',
'd\uFFFD\uFFFDas':'días','despu\uFFFD\uFFFDs':'después','Despu\uFFFD\uFFFDs':'Después','f\uFFFD\uFFFDcil':'fácil','f\uFFFD\uFFFDsico':'físico','r\uFFFD\uFFFDpido':'rápido','espec\uFFFD\uFFFDFico':'específico','Espec\uFFFD\uFFFDFico':'Específico',
'autom\uFFFD\uFFFDtico':'automático','car\uFFFD\uFFFDcter':'carácter','car\uFFFD\uFFFDcteres':'caracteres','p\uFFFD\uFFFDgina':'página','P\uFFFD\uFFFDgina':'Página','l\uFFFD\uFFFDnea':'línea','L\uFFFD\uFFFDnea':'Línea',
'l\uFFFD\uFFFDmite':'límite','L\uFFFD\uFFFDmite':'Límite','gr\uFFFD\uFFFDFico':'gráfico','Gr\uFFFD\uFFFDFico':'Gráfico','n\uFFFD\uFFFDmero':'número','N\uFFFD\uFFFDmero':'Número','t\uFFFD\uFFFDcnico':'técnico','T\uFFFD\uFFFDcnico':'Técnico',
'b\uFFFD\uFFFDsqueda':'búsqueda','B\uFFFD\uFFFDsqueda':'Búsqueda','bot\uFFFD\uFFFDn':'botón','Bot\uFFFD\uFFFDn':'Botón','men\uFFFD\uFFFD':'menú','Men\uFFFD\uFFFD':'Menú',
'a\uFFFD\uFFFDos':'años','A\uFFFD\uFFFDos':'Años','tama\uFFFD\uFFFDo':'tamaño','Tama\uFFFD\uFFFDo':'Tamaño','patol\uFFFD\uFFFDgico':'patológico','Patol\uFFFD\uFFFDgico':'Patológico','Patolog\uFFFD\uFFFDa':'Patología',
'infiltraci\uFFFD\uFFFDn':'infiltración','Infiltraci\uFFFD\uFFFDn':'Infiltración','mit\uFFFD\uFFFDtico':'mitótico','diferenciaci\uFFFD\uFFFDn':'diferenciación','cirug\uFFFD\uFFFDa':'cirugía','Cirug\uFFFD\uFFFDa':'Cirugía',
'Permeaci\uFFFD\uFFFDn':'Permeación','Extensi\uFFFD\uFFFDn':'Extensión','Invasi\uFFFD\uFFFDn':'Invasión','Inflamaci\uFFFD\uFFFDn':'Inflamación','confirmaci\uFFFD\uFFFDn':'confirmación','extracci\uFFFD\uFFFDn':'extracción',
'Pez\uFFFD\uFFFDn':'Pezón','Mastectom\uFFFD\uFFFDa':'Mastectomía','Linfadenectom\uFFFD\uFFFDa':'Linfadenectomía','Inmunohistoqu\uFFFD\uFFFDmica':'Inmunohistoquímica',
'S\uFFFD\uFFFD':'Sí','\u00BF\u00BFDesea':'¿Desea','kg/m\uFFFD\uFFFD':'kg/m²','35\uFFFD?39':'35-39',
}
count=0
for p in root.rglob('*'):
    if p.suffix.lower() not in exts: continue
    s=p.read_text(encoding='utf-8',errors='replace')
    n=s
    for k,v in m.items():
        n=n.replace(k,v)
    if n!=s:
        p.write_text(n,encoding='utf-8',newline='\n'); count+=1
print(count)
