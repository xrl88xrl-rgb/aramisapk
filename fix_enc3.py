from pathlib import Path
root = Path(r"D:\mama\android")
exts = {".kt",".xml",".kts",".md",".pro",".toml",".properties"}
# Common mojibake -> correct when UTF-8 was misread as cp1252/latin1
fixes = {
    "Estimaci�n de apoyo e investigaci�n; no sustituye el juicio cl�nico.":"Estimación de apoyo e investigación; no sustituye el juicio clínico.",
    "Sesi�n expirada":"Sesión expirada","contrase�a":"contraseña","Contrase�a":"Contraseña","conexi�n":"conexión","m�dica":"médica",
    "Vigilancia Oncol�gica":"Vigilancia Oncológica","Aplicaci�n":"Aplicación","Configuraci�n":"Configuración","Ejecuci�n":"Ejecución",
    "Generaci�n":"Generación","Depuraci�n":"Depuración","depuraci�n":"depuración","Gesti�n":"Gestión","compilaci�n":"compilación",
    "autom�tica":"automática","quedar�":"quedará","Adem�s":"Además","par�metro":"parámetro","cl�nica":"clínica","cl�nico":"clínico","cl�nicos":"clínicos",
    "informaci�n":"información","navegaci�n":"navegación","secci�n":"sección","Secci�n":"Sección","Descripci�n":"Descripción","descripci�n":"descripción",
    "tama�o":"tamaño","Tama�o":"Tamaño","patol�gico":"patológico","Patol�gico":"Patológico","di�metros":"diámetros","infiltraci�n":"infiltración","Infiltraci�n":"Infiltración",
    "�ndice":"Índice","mit�tico":"mitótico","diferenciaci�n":"diferenciación","cirug�a":"cirugía","Cirug�a":"Cirugía","M�rgenes":"Márgenes","quir�rgicos":"quirúrgicos",
    "a�os":"años","limit�":"limitó","m�ximo":"máximo","M�ximo":"Máximo","Extensi�n":"Extensión","Invasi�n":"Invasión","linf�tica":"linfática","Permeaci�n":"Permeación",
    "men�":"menú","Men�":"Menú","b�sicos":"básicos","jam�s":"jamás","f�sico":"físico","m�dico":"médico","M�dico":"Médico","biom�trico":"biométrico","Biom�trico":"Biométrico",
    "C�lculo":"Cálculo","c�lculo":"cálculo","An�lisis":"Análisis","estad�stico":"estadístico","categor�a":"categoría","Categor�a":"Categoría","n�mero":"número","N�mero":"Número",
    "Evaluaci�n":"Evaluación","evaluaci�n":"evaluación","Diagn�stico":"Diagnóstico","diagn�stico":"diagnóstico","T�cnico":"Técnico","t�cnico":"técnico",
    "M�nimo":"Mínimo","m�nimo":"mínimo","M�xima":"Máxima","m�xima":"máxima","car�cter":"carácter","car�cteres":"caracteres","t�tulo":"título","T�tulo":"Título",
    "p�gina":"página","P�gina":"Página","b�squeda":"búsqueda","B�squeda":"Búsqueda","despu�s":"después","Despu�s":"Después","protecci�n":"protección","prevenci�n":"prevención",
    "atenci�n":"atención","Atenci�n":"Atención","Acci�n":"Acción","acci�n":"acción","notificaci�n":"notificación","Notificaci�n":"Notificación","versi�n":"versión","Versi�n":"Versión",
    "poblaci�n":"población","revisi�n":"revisión","decisi�n":"decisión","Combinaci�n":"Combinación","combinaci�n":"combinación","estad�stica":"estadística","proporci�n":"proporción",
    "observaci�n":"observación","intervenci�n":"intervención","m�s":"más","M�s":"Más","d�a":"día","D�a":"Día","seg�n":"según","Seg�n":"Según","reci�n":"recién","tambi�n":"también",
    "Tambi�n":"También","ning�n":"ningún","Ning�n":"Ningún","autom�tico":"automático","gen�rico":"genérico","espec�fico":"específico","Espec�fico":"Específico","pr�ximo":"próximo",
    "l�nea":"línea","L�nea":"Línea","l�mite":"límite","L�mite":"Límite","r�pido":"rápido","gr�fico":"gráfico","Gr�fico":"Gráfico","selecci�n":"selección","opci�n":"opción","Opci�n":"Opción",
    "bot�n":"botón","Bot�n":"Botón","d�as":"días","f�cil":"fácil","m�todo":"método","M�todo":"Método","l�quida":"líquida","r�gido":"rígido",
    "Posmenop�usica":"Posmenopáusica","Premenop�usica":"Premenopáusica","Multic�ntrico":"Multicéntrico","Pez�n":"Pezón","tor�cica":"torácica","Mastectom�a":"Mastectomía",
    "Macromet�stasis":"Macrometástasis","Micromet�stasis":"Micrometástasis","C�lulas":"Células","Linfadenectom�a":"Linfadenectomía",
    "S�":"Sí","s�":"sí","ǭ":"á","Ǹ":"é","ǧ":"í","�":"", # last resort cleanup - be careful
}
# Remove the dangerous empty replacement
del fixes["�"]
count=0
for p in root.rglob("*"):
    if p.suffix.lower() not in exts: continue
    s=p.read_text(encoding="utf-8", errors="replace")
    n=s
    for k,v in fixes.items():
        if k in n: n=n.replace(k,v)
    if n!=s:
        p.write_text(n,encoding="utf-8",newline="\n")
        count+=1
        print("fixed",p)
print("TOTAL",count)
