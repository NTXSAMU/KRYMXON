package com.ignis.modelo.utilidades;

import com.ignis.modelo.seguridad.HashContrasena;

/**
 * Utilidad de linea de comandos que genera hashes BCrypt y los imprime
 * como sentencias SQL UPDATE listas para pegar en MySQL.
 *
 * Ejecutar:
 *   ./gradlew run -PmainClass=com.ignis.modelo.utilidades.GeneradorHashes
 *
 * Copiar la salida a la consola de MySQL para actualizar los hashes de demo.
 */
public class GeneradorHashes {

    public static void main(String[] args) {
        System.out.println("=================================================");
        System.out.println("  IGNIS Gestor - Generador de Hashes BCrypt");
        System.out.println("=================================================");
        System.out.println();

        // Par usuario → contrasena en texto plano
        String[][] usuarios = {
            {"admin",    "Admin#2024!"},
            {"sreyes",   "RRHH#2024!"},
            {"mdelgado", "Empleado#2024!"},
            {"lmoreno",  "Cliente#2024!"}
        };

        System.out.println("-- Ejecuta estas sentencias en MySQL para actualizar los hashes:");
        System.out.println("USE ignis_gestor;");
        System.out.println();

        for (String[] par : usuarios) {
            String username = par[0];
            String password = par[1];

            System.out.printf("-- Usuario: %-10s | Contrasena: %s%n", username, password);
            String hash = HashContrasena.hashear(password);
            System.out.printf(
                "UPDATE Usuarios SET password_hash='%s' WHERE username='%s';%n%n",
                hash, username
            );

            // Verificacion local
            boolean ok = HashContrasena.verificar(password, hash);
            System.out.printf("-- Verificacion: %s%n%n", ok ? "✓ OK" : "✗ FALLO");
        }

        System.out.println("-- Fin del script");
        System.out.println();
        System.out.println("NOTA: Los hashes PLAINTEXT: del script.sql se convierten");
        System.out.println("      automaticamente en BCrypt en el primer login.");
        System.out.println("      Usa este script solo si quieres pre-hashear manualmente.");
    }
}
