<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Respira y Sigue · Bienestar emocional</title>
  <link rel="stylesheet" href="{{ asset('css/style.css') }}">
</head>
<body>

  <header class="encabezado">
    <a class="logo" href="{{ url('/') }}">Respira y Sigue</a>
    <nav class="acceso">
      <a href="{{ route('login') }}">Entrar</a>
      <a class="boton-link" href="{{ route('registro') }}">Registrarme</a>
    </nav>
  </header>

  <main class="contenido">

    <section class="portada">
      <img src="{{ asset('imagenes/home.png') }}" alt="Bienestar emocional" class="portada-img">
      <p class="frase">Respira. Estás exactamente donde necesitas estar.</p>
    </section>

    <section class="tarjetas">
      <a class="tarjeta" href="{{ route('ejercicios') }}">
        <span class="tarjeta-icono">🌬️</span>
        <h2>Respiración</h2>
      </a>
      <a class="tarjeta" href="{{ route('recursos') }}">
        <span class="tarjeta-icono">📖</span>
        <h2>Lecturas</h2>
      </a>
      <a class="tarjeta" href="{{ route('recordatorios') }}">
        <span class="tarjeta-icono">⏰</span>
        <h2>Recordatorios</h2>
      </a>
      <a class="tarjeta" href="{{ route('test-emocional') }}">
        <span class="tarjeta-icono">📝</span>
        <h2>Test emocional</h2>
      </a>
    </section>

    <section class="animo">
      <h2>¿Cómo te sientes hoy?</h2>

      <form method="POST" action="{{ route('estado-animo') }}">
        @csrf
        <div class="caritas">
          <input type="radio" id="animo1" name="estado" value="1" required>
          <label for="animo1">😔<br><small>Muy mal</small></label>

          <input type="radio" id="animo2" name="estado" value="2">
          <label for="animo2">😕<br><small>Mal</small></label>

          <input type="radio" id="animo3" name="estado" value="3">
          <label for="animo3">😐<br><small>Normal</small></label>

          <input type="radio" id="animo4" name="estado" value="4">
          <label for="animo4">🙂<br><small>Bien</small></label>

          <input type="radio" id="animo5" name="estado" value="5">
          <label for="animo5">😁<br><small>Muy bien</small></label>
        </div>

        <textarea name="nota" placeholder="¿Quieres contarnos por qué? (opcional)">{{ old('nota') }}</textarea>
        <button type="submit">Guardar</button>
      </form>

      @if (session('status'))
        <p class="gracias">Gracias por contarnos.</p>
      @endif
    </section>

    <section class="ahora">
      <p>Hacer ahora:</p>
      <a class="boton-link" href="{{ route('ejercicios') }}">Respiración 4-7-8</a>
    </section>

  </main>
</body>
</html>