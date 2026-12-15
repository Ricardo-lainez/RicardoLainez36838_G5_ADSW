package bocatto.presentacion;

import bocatto.modelo.Usuario;

import java.security.SecureRandom;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Sesiones del personal: un token en una cookie que apunta al usuario que ingresó. */
public final class Sesiones {
    private static final Map<String, Usuario> activas = new ConcurrentHashMap<>();
    private static final SecureRandom azar = new SecureRandom();

    private Sesiones() { }

    public static String crear(Usuario usuario) {
        byte[] bytes = new byte[18];
        azar.nextBytes(bytes);
        StringBuilder token = new StringBuilder();
        for (byte b : bytes) token.append(String.format("%02x", b));
        activas.put(token.toString(), usuario);
        return token.toString();
    }

    public static Usuario buscar(String token) {
        return token == null ? null : activas.get(token);
    }

    public static void cerrar(String token) {
        if (token != null) activas.remove(token);
    }
}
