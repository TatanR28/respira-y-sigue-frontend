<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Entrar · Respira y Sigue</title>
  <link rel="stylesheet" href="{{ asset('css/login.css') }}">
</head>
<body class="auth">
  <main class="auth-card">
    <h1>Entrar</h1>

    @if ($errors->any())
      <p class="alerta alerta-error">El correo o la contraseña son incorrectos.</p>
    @endif

    @if (session('status'))
      <p class="alerta alerta-exito">{{ session('status') }}</p>
    @endif

    <form method="POST" action="{{ route('login') }}">
      @csrf
      <label for="email">Correo</label>
      <input type="email" id="email" name="email" value="{{ old('email') }}" required autocomplete="email">

      <label for="password">Contraseña</label>
      <input type="password" id="password" name="password" required autocomplete="current-password">

      <button type="submit">Entrar</button>
    </form>

    <p class="enlaces">
      <a href="{{ route('password.request') }}">¿Olvidaste tu contraseña?</a><br>
      <a href="{{ route('registro') }}">Crear una cuenta</a>
    </p>
  </main>
</body>
</html>