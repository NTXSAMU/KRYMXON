package com.ignis.modelo.utilidades;

import com.ignis.modelo.datos.GestorConexiones;
import com.ignis.modelo.enumeraciones.Rol;
import com.ignis.modelo.seguridad.HashContrasena;

import java.sql.Connection;
import java.sql.PreparedStatement;

/**
 * Utilidad de configuracion inicial.
 *
 * Genera hashes BCrypt correctos para cada usuario de demo
 * y los aplica directamente en la base de datos.
 *
 * EJECUTAR UNA SOLA VEZ tras importar el script SQL:
 *   ./gradlew run -PmainClass=com.ignis.modelo.utilidades.SetupContrasenas
 *
 * Credenciales resultantes:
 *   admin     → Admin#2024!
 *   sreyes    → RRHH#2024!
 *   mdelgado  → Empleado#2024!
 *   lmoreno   → Cliente#2024!
 */
public class SetupContrasenas {

    // Par (username, contrasena en texto plano)
    private static final String[][] USUARIOS = {
        {"admin",    "Admin#2024!"},
        {"sreyes",   "RRHH#2024!"},
        {"mdelgado", "Empleado#2024!"},
        {"lmoreno",  "Cliente#2024!"}
    };

    public static void main(String[] args) {
        System.out.println("=== Setup de Contrasenas - IGNIS Gestor ===\n");

        if (!GestorConexiones.testConexion()) {
            System.err.println("✗ No se pudo conectar a la base de datos.");
            System.err.println("  Verifica que MySQL esta activo y que el script SQL fue importado.");
            System.exit(1);
        }

        int ok = 0, errores = 0;

        for (String[] par : USUARIOS) {
            String username = par[0];
            String contrasena = par[1];
            try {
                String hash = HashContrasena.hashear(contrasena);
                aplicarHash(username, hash);
                // Verificar que funciona
                boolean verif = HashContrasena.verificar(contrasena, hash);
                System.out.printf("✓  %-12s | %-18s | hash: %s | verificado: %s%n",
                    username, contrasena, hash.substring(0, 29) + "…", verif ? "OK" : "FALLO");
                ok++;
            } catch (Exception e) {
                System.err.printf("✗  %-12s | Error: %s%n", username, e.getMessage());
                errores++;
            }
        }

        GestorConexiones.cerrarPool();
        System.out.println("\n" + (errores == 0
            ? "✓ Contrasenas actualizadas correctamente (" + ok + "/" + USUARIOS.length + ")"
            : "⚠ Completado con " + errores + " error(es). Revisa la salida anterior."));
        System.out.println("\nYa puedes iniciar sesion con:");
        System.out.println("  admin / Admin#2024!   → Administrador");
        System.out.println("  sreyes / RRHH#2024!   → Empleado");
    }

    private static void aplicarHash(String username, String hash) throws Exception {
        String sql = "UPDATE Usuarios SET password_hash=? WHERE username=?";
        Connection con = GestorConexiones.getConexion(Rol.ADMIN);
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, hash);
            ps.setString(2, username);
            int filas = ps.executeUpdate();
            if (filas == 0)
                throw new Exception("Usuario '" + username + "' no encontrado en la BD.");
        } finally {
            GestorConexiones.liberarConexion(Rol.ADMIN, con);
        }
    }
}
