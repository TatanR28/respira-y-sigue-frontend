use Illuminate\Support\Facades\Route;

Route::view('/', 'index');
Route::view('/login', 'login')->name('login');
Route::view('/registro', 'registro')->name('registro');
Route::view('/olvide-contrasena', 'olvide-contrasena')->name('password.request');

Route::get('/restablecer/{token}', fn ($token) => view('restablecer', ['token' => $token]))
    ->name('password.reset');