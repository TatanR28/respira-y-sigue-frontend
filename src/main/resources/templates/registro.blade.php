<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Crear cuenta · Respira y Sigue</title>
  <link rel="stylesheet" href="{{ asset('css/registro.css') }}">
</head>
<body class="auth">
  <main class="auth-card">
    <h1>Crear cuenta</h1>

    @if ($errors->any())
      <ul class="alerta alerta-error">
        @foreach ($errors->all() as $error)
          <li>{{ $error }}</li>
        @endforeach
      </ul>
    @endif

    <form method="POST" action="{{ route('registro') }}">
      @csrf
      <label for="name">Nombre</label>
      <input type="text" id="name" name="name" value="{{ old('name') }}" required autocomplete="name">

      <label for="email">Correo</label>
      <input type="email" id="email" name="email" value="{{ old('email') }}" required autocomplete="email">

      <label for="password">Contraseña</label>
      <input type="password" id="password" name="password" minlength="8" required autocomplete="new-password">

      <label for="password_confirmation">Confirmar contraseña</label>
      <input type="password" id="password_confirmation" name="password_confirmation" minlength="8" required autocomplete="new-password">

      <button type="submit">Registrarme</button>
    </form>

    <p class="enlaces">
      ¿Ya tienes cuenta? <a href="{{ route('login') }}">Entrar</a>
    </p>
  </main>
</body>
</html>