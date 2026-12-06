<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Restablecer contraseña · Respira y Sigue</title>
  <link rel="stylesheet" href="{{ asset('css/login.css') }}">
</head>
<body class="auth">
  <main class="auth-card">
    <h1>Restablecer contraseña</h1>

    @if ($errors->any())
      <ul class="alerta alerta-error">
        @foreach ($errors->all() as $error)
          <li>{{ $error }}</li>
        @endforeach
      </ul>
    @endif

    <form method="POST" action="{{ route('password.update') }}">
      @csrf
      <!-- Campos ocultos: no pueden faltar -->
      <input type="hidden" name="token" value="{{ $token }}">
      <input type="hidden" name="email" value="{{ request('email') }}">

      <label for="password">Nueva contraseña</label>
      <input type="password" id="password" name="password" minlength="8" required autocomplete="new-password">

      <label for="password_confirmation">Confirmar contraseña</label>
      <input type="password" id="password_confirmation" name="password_confirmation" minlength="8" required autocomplete="new-password">

      <button type="submit">Cambiar contraseña</button>
    </form>

    <p class="enlaces">
      <a href="{{ route('login') }}">Volver</a>
    </p>
  </main>
</body>
</html>