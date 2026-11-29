from pathlib import Path
root = Path(r"D:\mama\android")
repls = {
"Estimaci��n de apoyo e investigaci��n; no sustituye el juicio cl��nico.":"Estimación de apoyo e investigación; no sustituye el juicio clínico.",
"Estimaci��n":"Estimación","investigaci��n":"investigación","cl��nico":"clínico","cl��nica":"clínica","cl��nicos":"clínicos",
"Sesi��n expirada. Inicie sesi��n nuevamente.":"Sesión expirada. Inicie sesión nuevamente.","Sesi��n expirada":"Sesión expirada","Sesi��n":"Sesión",
"contrase��a":"contraseña","Contrase��a":"Contraseña","conexi��n":"conexión","mǸdica":"médica","MǸdico":"Médico","mǸdico":"médico",
"Vigilancia Oncol��gica":"Vigilancia Oncológica","Aplicaci��n":"Aplicación","Configuraci��n":"Configuración","Ejecuci��n":"Ejecución",
"Generaci��n":"Generación","Depuraci��n":"Depuración","depuraci��n":"depuración","Gesti��n":"Gestión","compilaci��n":"compilación","automǭtica":"automática",
"quedarǭ":"quedará","Ademǭs":"Además","parǭmetro":"parámetro","informaci��n":"información","navegaci��n":"navegación",
"secci��n":"sección","Secci��n":"Sección","Descripci��n":"Descripción","descripci��n":"descripción",
"Tama��o":"Tamaño","tama��o":"tamaño","patol��gico":"patológico","Patol��gico":"Patológico","diǭmetros":"diámetros",
"infiltraci��n":"infiltración","Infiltraci��n":"Infiltración","�?ndice":"Índice","ǭndice":"Índice","mit��tico":"mitótico","diferenciaci��n":"diferenciación",
"cirug��a":"cirugía","Cirug��a":"Cirugía","Mǭrgenes":"Márgenes","quirǧrgicos":"quirúrgicos","a��os":"años","limit��":"limitó","mǭximo":"máximo","Mǭximo":"Máximo",
"Extensi��n":"Extensión","Invasi��n":"Invasión","linfǭtica":"linfática","Permeaci��n":"Permeación","menǧ":"menú","bǭsicos":"básicos","jamǭs":"jamás",
"f��sico":"físico","biomǸtrico":"biométrico","BiomǸtrico":"Biométrico","C��lculo":"Cálculo","c��lculo":"cálculo","Anǭlisis":"Análisis","estadǭstico":"estadístico",
"categor��a":"categoría","Categor��a":"Categoría","nǧmero":"número","Nǧmero":"Número","Evaluaci��n":"Evaluación","evaluaci��n":"evaluación",
"Diagn��stico":"Diagnóstico","diagn��stico":"diagnóstico","TǸcnico":"Técnico","tǸcnico":"técnico","Mǭnimo":"Mínimo","mǭnimo":"mínimo","Mǭxima":"Máxima","mǭxima":"máxima",
"carǭcter":"carácter","carǭcteres":"caracteres","t��tulo":"título","T��tulo":"Título","pǭgina":"página","Pǭgina":"Página","bǧsqueda":"búsqueda","Bǧsqueda":"Búsqueda",
"despuǸs":"después","DespuǸs":"Después","protecci��n":"protección","prevenci��n":"prevención","atenci��n":"atención","Atenci��n":"Atención","Acci��n":"Acción","acci��n":"acción",
"notificaci��n":"notificación","Notificaci��n":"Notificación","versi��n":"versión","Versi��n":"Versión","poblaci��n":"población","revisi��n":"revisión","decisi��n":"decisión",
"Combinaci��n":"Combinación","combinaci��n":"combinación","estad��stica":"estadística","proporci��n":"proporción","observaci��n":"observación","intervenci��n":"intervención",
"mǭs":"más","Mǭs":"Más","dǭa":"día","Dǭa":"Día","segǧn":"según","Segǧn":"Según","reciǸn":"recién","tambiǸn":"también","TambiǸn":"También","ningǧn":"ningún","Ningǧn":"Ningún",
"automǭtico":"automático","genǸrico":"genérico","especǭfico":"específico","Especǭfico":"Específico","prǭximo":"próximo","lǭnea":"línea","Lǭnea":"Línea","lǭmite":"límite","Lǭmite":"Límite",
"rǭpido":"rápido","grǭfico":"gráfico","Grǭfico":"Gráfico","selecci��n":"selección","opci��n":"opción","Opci��n":"Opción","bot��n":"botón","Bot��n":"Botón","men��":"menú","Men��":"Menú",
"d��as":"días","despu��s":"después","f��cil":"fácil","m��nimo":"mínimo","M��nimo":"Mínimo","m��ximo":"máximo","M��ximo":"Máximo","mǸtodo":"método","MǸtodo":"Método","lǭquida":"líquida",
"Posmenopǭusica":"Posmenopáusica","Premenopǭusica":"Premenopáusica","MulticǸntrico":"Multicéntrico","Pez��n":"Pezón","torǭcica":"torácica","Mastectom��a":"Mastectomía",
"Macrometǭstasis":"Macrometástasis","Micrometǭstasis":"Micrometástasis","CǸlulas":"Células","Linfadenectom��a":"Linfadenectomía","Patolog��a":"Patología",
"Inmunohistoqu��mica":"Inmunohistoquímica",
"S��":"Sí",
"35�?"39":"35-39",
}
count=0
for p in root.rglob("*"):
    if p.suffix.lower() not in {".kt",".xml",".kts",".md",".pro",".toml",".properties",".txt"}: continue
    s=p.read_text(encoding="utf-8", errors="replace")
    n=s
    for k,v in repls.items():
        n=n.replace(k,v)
    # generic cleanup for remaining replacement chars in common patterns
    n=n.replace("35�?39","35-39").replace("35–39","35-39")
    if n!=s:
        p.write_text(n,encoding="utf-8",newline="\n")
        count+=1
print("TOTAL",count)
