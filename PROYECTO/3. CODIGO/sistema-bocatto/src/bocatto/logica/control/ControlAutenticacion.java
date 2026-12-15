package bocatto.logica.control;

import bocatto.datos.RepositorioUsuario;
import bocatto.logica.BitacoraPatrones;
import bocatto.modelo.Resultado;
import bocatto.modelo.Rol;
import bocatto.modelo.Usuario;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** CU 0-0 / RF-01: Autenticación de usuarios en el sistema. */
public class ControlAutenticacion {
    private final RepositorioUsuario repositorio = new RepositorioUsuario();

    public Resultado autenticar(String nombreUsuario, String contrasena) {
        List<String> faltan = new ArrayList<>();
        if (nombreUsuario == null || nombreUsuario.trim().isEmpty()) faltan.add("usuario");
        if (contrasena == null || contrasena.isEmpty()) faltan.add("contrasena");
        if (!faltan.isEmpty()) {
            return Resultado.faltanCampos("Completa todos los campos para ingresar.", faltan);
        }
        Usuario usuario = repositorio.buscarPorNombre(nombreUsuario.trim());
        if (usuario == null || !usuario.validarContrasena(contrasena)) {
            return Resultado.error("Usuario o contraseña incorrectos.");
        }
        BitacoraPatrones.sistema(usuario.getNombreUsuario() + " inició sesión como " + usuario.getRol().getNombre());
        return Resultado.exito("Bienvenido, " + usuario.getNombreCompleto(), usuario);
    }

    /** Funciones del menú que puede ver cada rol. */
    public List<String> obtenerPermisos(Rol rol) {
        switch (rol) {
            case MESERO: return Arrays.asList("mesa", "estado");
            case OPERADOR: return Arrays.asList("telefono", "estado");
            case COCINERO: return Arrays.asList("cocina");
            case CAJERO: return Arrays.asList("caja", "estado");
            default: return Arrays.asList("mesa", "telefono", "cocina", "caja", "estado", "admin", "monitor");
        }
    }
}
