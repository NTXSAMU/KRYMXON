package com.ignis.modelo.servicio;

import com.ignis.modelo.entidades.Usuario;
import com.ignis.modelo.enumeraciones.Rol;
import com.ignis.modelo.repositorio.contratos.IRepositorioUsuario;
import com.ignis.modelo.repositorio.implementacion.RepositorioUsuario;
import com.ignis.modelo.seguridad.HashContrasena;
import com.ignis.modelo.utilidades.GestorSesion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

/**
 * Logica de autenticacion.
 * - Lectura con rol CLIENTE (minimos privilegios).
 * - Escritura (hash, intentos, bloqueo) con rol ADMIN (permisos completos).
 * - Solo ADMIN y EMPLEADO pueden acceder al panel de escritorio.
 */
public class ServicioAutenticacion {

    private static final Logger log = LoggerFactory.getLogger(ServicioAutenticacion.class);

    // Lectura: usuario con SELECT sobre Usuarios
    private final IRepositorioUsuario repoLectura  = new RepositorioUsuario(Rol.CLIENTE);
    // Escritura: admin con UPDATE completo sobre Usuarios
    private final IRepositorioUsuario repoEscritura = new RepositorioUsuario(Rol.ADMIN);

    public ResultadoLogin login(String username, String contrasena) {
        if (username == null || username.isBlank() || contrasena == null || contrasena.isBlank()) {
            return ResultadoLogin.CREDENCIALES_INCORRECTAS;
        }

        String usernameLower = username.trim().toLowerCase();

        try {
            // 1. Buscar usuario
            Optional<Usuario> opt = repoLectura.findByUsername(usernameLower);
            if (opt.isEmpty()) {
                log.warn("Login fallido - usuario no encontrado: '{}'", username);
                return ResultadoLogin.CREDENCIALES_INCORRECTAS;
            }

            Usuario usuario = opt.get();

            // 2. Cuenta activa
            if (!usuario.isActivo()) {
                log.warn("Login denegado - cuenta inactiva: '{}'", username);
                return ResultadoLogin.CUENTA_INACTIVA;
            }

            // 3. Cuenta no bloqueada
            if (usuario.isBloqueado()) {
                log.warn("Login denegado - cuenta bloqueada: '{}'", username);
                return ResultadoLogin.CUENTA_BLOQUEADA;
            }

            // 4. Solo ADMIN y EMPLEADO pueden entrar al gestor de escritorio
            if (Rol.CLIENTE.equals(usuario.getRol())) {
                log.warn("Login denegado - rol Cliente no tiene acceso al panel: '{}'", username);
                return ResultadoLogin.ACCESO_NO_AUTORIZADO;
            }

            // 5. Verificar contrasena (soporta PLAINTEXT: para primer arranque)
            if (!HashContrasena.verificar(contrasena, usuario.getPasswordHash())) {
                repoEscritura.registrarIntentoFallido(usernameLower);
                log.warn("Login fallido - contrasena incorrecta: '{}' (intento: {})",
                         username, usuario.getIntentosFallidos() + 1);
                return ResultadoLogin.CREDENCIALES_INCORRECTAS;
            }

            // 6. Si la contrasena era texto plano, hashearla ahora (primer arranque)
            if (HashContrasena.esPlaintext(usuario.getPasswordHash())) {
                String nuevoHash = HashContrasena.hashear(contrasena);
                repoEscritura.actualizarHash(usernameLower, nuevoHash);
                log.info("Contrasena de '{}' convertida a BCrypt en primer login", username);
            }

            // 7. Registrar login exitoso y abrir sesion
            repoEscritura.registrarLoginExitoso(usernameLower);
            GestorSesion.iniciarSesion(usuario);
            log.info("Login exitoso - usuario: '{}', rol: {}", username, usuario.getRol());
            return ResultadoLogin.EXITO;

        } catch (Exception e) {
            log.error("Error inesperado en login de '{}': {}", username, e.getMessage(), e);
            return ResultadoLogin.ERROR_SISTEMA;
        }
    }

    public void logout() {
        if (GestorSesion.haySesionActiva()) {
            log.info("Logout - usuario: '{}'", GestorSesion.getUsuario().getUsername());
        }
        GestorSesion.cerrarSesion();
    }

    public String getMensajeError(ResultadoLogin resultado) {
        return switch (resultado) {
            case CREDENCIALES_INCORRECTAS -> "Usuario o contrasena incorrectos. Maximo 3 intentos.";
            case CUENTA_BLOQUEADA         -> "⛔ Cuenta bloqueada. Contacta con el administrador.";
            case CUENTA_INACTIVA          -> "Esta cuenta no esta activa.";
            case ACCESO_NO_AUTORIZADO     -> "Acceso solo para empleados y administradores.";
            case ERROR_SISTEMA            -> "Error del sistema. Intentalo de nuevo.";
            case EXITO                    -> "";
        };
    }

    public enum ResultadoLogin {
        EXITO, CREDENCIALES_INCORRECTAS, CUENTA_BLOQUEADA, CUENTA_INACTIVA,
        ACCESO_NO_AUTORIZADO, ERROR_SISTEMA
    }
}
