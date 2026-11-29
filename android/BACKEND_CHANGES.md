# Cambios Necesarios en el Backend PHP Existente

Para que la aplicación Android nativa consuma el backend PHP + MariaDB (`tumor`) de forma segura y eficiente sin reescribir la lógica actual:

## 1. Nuevo endpoint JSON `login_api.php`
El archivo `login.php` actual responde HTML con redirecciones `302`. Crear `login_api.php` reutilizando la misma verificación `password_verify` y validación de `rol` (`Administrador` | `Usuario`):

```php
<?php
header('Content-Type: application/json; charset=utf-8');
require_once 'session_config.php'; // cookie Secure, HttpOnly, SameSite=Lax

$usuario = trim($_POST['usuario'] ?? '');
$password = $_POST['password'] ?? '';
$rol = trim($_POST['rol'] ?? '');

// Validar contra tabla usuarios en MariaDB (PDO)
$stmt = $pdo->prepare('SELECT id, usuario, nombre, password, rol FROM usuarios WHERE usuario = ? LIMIT 1');
$stmt->execute([$usuario]);
$user = $stmt->fetch(PDO::FETCH_ASSOC);

if (!$user || !password_verify($password, $user['password']) || $user['rol'] !== $rol) {
    http_response_code(401);
    echo json_encode(['ok' => false, 'mensaje' => 'Usuario, contraseña o rol incorrectos.']);
    exit;
}

session_regenerate_id(true);
$_SESSION['usuario_id'] = $user['id'];
$_SESSION['usuario'] = $user['usuario'];
$_SESSION['nombre'] = $user['nombre'];
$_SESSION['rol'] = $user['rol'];

echo json_encode([
    'ok' => true,
    'nombre' => $user['nombre'],
    'rol' => $user['rol']
]);
```

## 2. Seguridad de la cookie `PHPSESSID` sobre HTTPS
En el bootstrap de sesión PHP (`session_start()`), configurar explícitamente:
```php
session_set_cookie_params([
    'lifetime' => 0,
    'path' => '/',
    'secure' => true,
    'httponly' => true,
    'samesite' => 'Lax'
]);
```
Además, cuando la sesión expire en endpoints protegidos (`obtener.php`, `guardar.php`, `eliminar.php`, `usuarios_*.php`), responder con código HTTP `401`:
```php
http_response_code(401);
echo json_encode(['ok' => false, 'error' => 'Sesión expirada']);
exit;
```

## 3. (Recomendado) Endpoint consolidado para Riesgo de Recidiva
Actualmente `obtener.php` devuelve columnas resumidas y la app debe consultar `obtener.php?id=N` por cada paciente para calcular el riesgo NPI + HR. Se recomienda agregar un parámetro opcional `obtener.php?completo=1` que devuelva `{ "data": [ { ...todas las columnas... } ] }` para calcular toda la cohorte en una sola llamada HTTP.
