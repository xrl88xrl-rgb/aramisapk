$root='D:\mama\android'
$files=Get-ChildItem -LiteralPath $root -Recurse -File | Where-Object { $_.Extension -in '.kt','.xml','.kts','.md','.pro','.toml','.properties' }
$replacements = [ordered]@{
  'Estimaci��n'='Estimación'; 'investigaci��n'='investigación'; 'cl��nico'='clínico'; 'Sesi��n'='Sesión'; 'contrase��a'='contraseña';
  'conexi��n'='conexión'; 'mǸdica'='médica'; 'Protecci��n'='Protección'; 'seg��n'='según'; 'Estad��sticas'='Estadísticas'; 'cǭncer'='cáncer';
  'Patolog��a'='Patología'; 'Cirug��a'='Cirugía'; 'Inmunohistoqu��mica'='Inmunohistoquímica'; 'evoluci��n'='evolución'; 'S��'='Sí'; 's��'='sí';
  'Posmenopǭusica'='Posmenopáusica'; 'Premenopǭusica'='Premenopáusica'; 'MulticǸntrico'='Multicéntrico'; 'Pez��n'='Pezón'; 'torǭcica'='torácica';
  'Patol��gico'='Patológico'; 'Mastectom��a'='Mastectomía'; 'Macrometǭstasis'='Macrometástasis'; 'Micrometǭstasis'='Micrometástasis'; 'CǸlulas'='Células';
  'Linfadenectom��a'='Linfadenectomía'; 'estimaci��n'='estimación'; 'tama��o'='tamaño'; 'patol��gico'='patológico'; 'diǭmetros'='diámetros';
  'infiltraci��n'='infiltración'; 'Infiltraci��n'='Infiltración'; 'ǭndice'='Índice'; '�?ndice'='Índice'; 'mit��tico'='mitótico'; 'diferenciaci��n'='diferenciación';
  'cirug��a'='cirugía'; 'Mǭrgenes'='Márgenes'; 'quirǧrgicos'='quirúrgicos'; 'a��os'='años'; 'limit��'='limitó'; 'mǭximo'='máximo'; 'Extensi��n'='Extensión';
  'Invasi��n'='Invasión'; 'linfǭtica'='linfática'; 'Permeaci��n'='Permeación'; 'informaci��n'='información'; 'secci��n'='sección'; 'Secci��n'='Sección';
  'navegaci��n'='navegación'; 'menǧ'='menú'; 'Contrase��a'='Contraseña'; 'BiomǸtrico'='Biométrico'; 'biomǸtrico'='biométrico'; 'Depuraci��n'='Depuración';
  'depuraci��n'='depuración'; 'bǭsicos'='básicos'; 'jamǭs'='jamás'; 'Gesti��n'='Gestión'; 'compilaci��n'='compilación'; 'automǭtica'='automática';
  'Configuraci��n'='Configuración'; 'Ejecuci��n'='Ejecución'; 'Generaci��n'='Generación'; 'cl��nica'='clínica'; 'f��sico'='físico'; 'quedarǭ'='quedará';
  'parǭmetro'='parámetro'; 'Ademǭs'='Además'; 'Vigilancia Oncol��gica'='Vigilancia Oncológica'; 'Aplicaci��n'='Aplicación'; 'Cǭlculo'='Cálculo';
  'C��lculo'='Cálculo'; 'Anǭlisis'='Análisis'; 'estadǭstico'='estadístico'; 'mǸdico'='médico'; 'MǸdico'='Médico'; 'categor��a'='categoría';
  'Categor��a'='Categoría'; 'Nǧmero'='Número'; 'nǧmero'='número'; 'cl��nicos'='clínicos'; 'descripci��n'='descripción'; 'Descripci��n'='Descripción';
  'Evaluaci��n'='Evaluación'; 'evaluaci��n'='evaluación'; 'Diagn��stico'='Diagnóstico'; 'diagn��stico'='diagnóstico'; 'TǸcnico'='Técnico'; 'tǸcnico'='técnico';
  'Mǭnimo'='Mínimo'; 'mǭnimo'='mínimo'; 'Mǭxima'='Máxima'; 'mǭxima'='máxima'; 'carǭcter'='carácter'; 'carǭcteres'='caracteres'; 't��tulo'='título';
  'T��tulo'='Título'; 'pǭgina'='página'; 'Pǭgina'='Página'; 'bǧsqueda'='búsqueda'; 'Bǧsqueda'='Búsqueda'; 'despuǸs'='después'; 'DespuǸs'='Después';
  'protecci��n'='protección'; 'prevenci��n'='prevención'; 'atenci��n'='atención'; 'Atenci��n'='Atención'; 'Acci��n'='Acción'; 'acci��n'='acción';
  'notificaci��n'='notificación'; 'Notificaci��n'='Notificación'; 'versi��n'='versión'; 'Versi��n'='Versión'; 'poblaci��n'='población'; 'revisi��n'='revisión';
  'decisi��n'='decisión'; 'Combinaci��n'='Combinación'; 'combinaci��n'='combinación'; 'estad��stica'='estadística'; 'proporci��n'='proporción';
  'observaci��n'='observación'; 'intervenci��n'='intervención'; 'mǭs'='más'; 'Mǭs'='Más'; 'dǭa'='día'; 'Dǭa'='Día'; 'segǧn'='según'; 'Segǧn'='Según';
  'reciǸn'='recién'; 'tambiǸn'='también'; 'TambiǸn'='También'; 'ningǧn'='ningún'; 'Ningǧn'='Ningún'; 'automǭtico'='automático'; 'genǸrico'='genérico';
  'especǭfico'='específico'; 'prǭximo'='próximo'; 'lǭnea'='línea'; 'Lǭnea'='Línea'; 'lǭmite'='límite'; 'Lǭmite'='Límite'; 'rǭpido'='rápido';
  'grǭfico'='gráfico'; 'Grǭfico'='Gráfico'; 'selecci��n'='selección'; 'opci��n'='opción'; 'Opci��n'='Opción'; 'bot��n'='botón'; 'Bot��n'='Botón';
  'men��'='menú'; 'Men��'='Menú'; 'd��as'='días'; 'despu��s'='después'; 'f��cil'='fácil'; 'm��nimo'='mínimo'; 'M��nimo'='Mínimo'; 'm��ximo'='máximo';
  'M��ximo'='Máximo'; 'rǭgido'='rígido'; 'espec��fico'='específico'; 'Sesi��n expirada. Inicie sesi��n nuevamente.'='Sesión expirada. Inicie sesión nuevamente.'
}
foreach($f in $files){
  $c=[System.IO.File]::ReadAllText($f.FullName)
  $n=$c
  foreach($k in $replacements.Keys){ $n=$n.Replace($k,$replacements[$k]) }
  if($n -ne $c){ [System.IO.File]::WriteAllText($f.FullName,$n,[System.Text.UTF8Encoding]::new($false)); Write-Output "fixed: $($f.FullName)" }
}
