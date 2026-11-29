import pathlib
root = pathlib.Path(r"D:\mama\android")
exts = {'.kt','.xml','.kts','.md','.pro','.toml','.properties','.txt'}
# Direct replacements for observed mojibake (UTF-8 bytes mis-decoded as cp1252 then saved with replacement chars)
# We'll match by common broken tokens seen in files.
repls = {
'Cl��nica':'Clínica','cl��nica':'clínica','Cl��nico':'Clínico','cl��nico':'clínico','cl��nicos':'clínicos',
'Oncol��gica':'Oncológica','Oncol��gico':'Oncológico','oncol��gico':'oncológico',
'Estimaci��n':'Estimación','estimaci��n':'estimación','investigaci��n':'investigación',
'Sesi��n':'Sesión','sesi��n':'sesión','contrase��a':'contraseña','Contrase��a':'Contraseña',
'conexi��n':'conexión','Conexi��n':'Conexión','informaci��n':'información','navegaci��n':'navegación',
'secci��n':'sección','Secci��n':'Sección','Descripci��n':'Descripción','descripci��n':'descripción',
'Configuraci��n':'Configuración','configuraci��n':'configuración','Ejecuci��n':'Ejecución','Generaci��n':'Generación',
'Depuraci��n':'Depuración','depuraci��n':'depuración','Gesti��n':'Gestión','compilaci��n':'compilación',
'Aplicaci��n':'Aplicación','aplicaci��n':'aplicación','autenticaci��n':'autenticación','validaci��n':'validación',
'edici��n':'edición','eliminaci��n':'eliminación','acci��n':'acción','Acci��n':'Acción','selecci��n':'selección',
'opci��n':'opción','Opci��n':'Opción','notificaci��n':'notificación','versi��n':'versión','Versi��n':'Versión',
'revisi��n':'revisión','decisi��n':'decisión','combinaci��n':'combinación','Combinaci��n':'Combinación',
'observaci��n':'observación','intervenci��n':'intervención','poblaci��n':'población','atenci��n':'atención','Atenci��n':'Atención',
'prevenci��n':'prevención','protecci��n':'protección','Protecci��n':'Protección','Evaluaci��n':'Evaluación','evaluaci��n':'evaluación',
'Diagn��stico':'Diagnóstico','diagn��stico':'diagnóstico','C��lculo':'Cálculo','c��lculo':'cálculo','t��tulo':'título','T��tulo':'Título',
'm��dulo':'módulo','M��dulo':'Módulo','m��todo':'método','M��todo':'Método','m��ximo':'máximo','M��ximo':'Máximo','m��nimo':'mínimo','M��nimo':'Mínimo',
'd��as':'días','despu��s':'después','Despu��s':'Después','f��cil':'fácil','f��sico':'físico','r��pido':'rápido','espec��fico':'específico','Espec��fico':'Específico',
'autom��tico':'automático','car��cter':'carácter','car��cteres':'caracteres','p��gina':'página','P��gina':'Página','l��nea':'línea','L��nea':'Línea',
'l��mite':'límite','L��mite':'Límite','gr��fico':'gráfico','Gr��fico':'Gráfico','n��mero':'número','N��mero':'Número','t��cnico':'técnico','T��cnico':'Técnico',
'b��squeda':'búsqueda','B��squeda':'Búsqueda','bot��n':'botón','Bot��n':'Botón','men��':'menú','Men��':'Menú',
'a��os':'años','A��os':'Años','tama��o':'tamaño','Tama��o':'Tamaño','patol��gico':'patológico','Patol��gico':'Patológico','Patolog��a':'Patología',
'infiltraci��n':'infiltración','Infiltraci��n':'Infiltración','mit��tico':'mitótico','diferenciaci��n':'diferenciación','cirug��a':'cirugía','Cirug��a':'Cirugía',
'Permeaci��n':'Permeación','Extensi��n':'Extensión','Invasi��n':'Invasión','Inflamaci��n':'Inflamación','confirmaci��n':'confirmación','extracci��n':'extracción',
'Pez��n':'Pezón','Mastectom��a':'Mastectomía','Linfadenectom��a':'Linfadenectomía','Inmunohistoqu��mica':'Inmunohistoquímica',
'S��':'Sí',
# ǭ/Ǹ/ǧ family (misdecoded)
'cǭncer':'cáncer','Posmenopǭusica':'Posmenopáusica','Premenopǭusica':'Premenopáusica','MulticǸntrico':'Multicéntrico','torǭcica':'torácica',
'Macrometǭstasis':'Macrometástasis','Micrometǭstasis':'Micrometástasis','metǭstasis':'metástasis','CǸlulas':'Células',
'diǭmetros':'diámetros','Diǭmetro':'Diámetro','diǭmetro':'diámetro','ǭndice':'Índice','�?ndice':'Índice',
'Mǭrgenes':'Márgenes','quirǧrgicos':'quirúrgicos','mǭximo':'máximo','Mǭximo':'Máximo','mǭs':'más','Mǭs':'Más','dǭa':'día','Dǭa':'Día',
'segǧn':'según','Segǧn':'Según','reciǸn':'recién','tambiǸn':'también','TambiǸn':'También','ningǧn':'ningún','Ningǧn':'Ningún',
'automǭtica':'automática','automǭtico':'automático','genǸrico':'genérico','especǭfico':'específico','prǭximo':'próximo','lǭnea':'línea','Lǭnea':'Línea',
'lǭmite':'límite','Lǭmite':'Límite','rǭpido':'rápido','grǭfico':'gráfico','Grǭfico':'Gráfico','parǭmetro':'parámetro','quedarǭ':'quedará','Ademǭs':'Además',
'bǭsicos':'básicos','jamǭs':'jamás','mǸdica':'médica','MǸdico':'Médico','mǸdico':'médico','biomǸtrico':'biométrico','BiomǸtrico':'Biométrico',
'TǸcnica':'Técnica','TǸcnico':'Técnico','tǸcnico':'técnico','MǸtodo':'Método','mǸtodo':'método','menǧ':'menú',
'bǧsqueda':'búsqueda','Bǧsqueda':'Búsqueda','despuǸs':'después','DespuǸs':'Después','Anǭlisis':'Análisis','estadǭstico':'estadístico',
# specific artifacts
'��Desea':'¿Desea','kg/m��':'kg/m²','35�?"39':'35-39','35�?39':'35-39','��':'í',
}
count=0
for p in root.rglob('*'):
    if p.suffix.lower() not in exts: continue
    s=p.read_text(encoding='utf-8',errors='replace')
    n=s
    for k,v in repls.items():
        if k in n: n=n.replace(k,v)
    if n!=s:
        p.write_text(n,encoding='utf-8',newline='\n')
        count+=1
        print('fixed',p.name)
print('TOTAL',count)
