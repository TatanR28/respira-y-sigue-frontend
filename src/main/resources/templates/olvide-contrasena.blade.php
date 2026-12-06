<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>¿Olvidaste tu contraseña? · Respira y Sigue</title>
  <link rel="stylesheet" href="{{ asset('css/login.css') }}">
</head>
<body class="auth">
  <main class="auth-card">
    <h1>¿Olvidaste tu contraseña?</h1>

    @if (session('status'))
      <p class="alerta alerta-exito">{{ session('status') }}</p>
    @endif

    @error('email')
      <p class="alerta alerta-error">{{ $message }}</p>
    @enderror

    <form method="POST" action="{{ route('password.email') }}">
      @csrf
      <label for="email">Correo</label>
      <input type="email" id="email" name="email" value="{{ old('email') }}" required autocomplete="email">
      <button type="submit">Enviar enlace</button>
    </form>

    <p class="enlaces">
      <a href="{{ route('login') }}">Volver</a>
    </p>
  </main>
</body>
</html>