package com.ignis.modelo.datos;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Configuracion centralizada de la base de datos.
 * Los parametros se cargan desde {@code db.properties} en el classpath.
 * Permite cambiar host/credenciales sin recompilar.
 */
public final class ConfiguracionBD {

    public static final String HOST;
    public static final String PORT;
    public static final String DATABASE;
    public static final String URL;

    public static final String ADMIN_USER;
    public static final String ADMIN_PASS;
    public static final String EMPLEADO_USER;
    public static final String EMPLEADO_PASS;
    public static final String CLIENTE_USER;
    public static final String CLIENTE_PASS;

    public static final int POOL_SIZE_MIN;
    public static final int POOL_SIZE_MAX;
    public static final int TIMEOUT_SEGUNDOS;

    private static final Logger log = LoggerFactory.getLogger(ConfiguracionBD.class);
    private static final String FICHERO = "db.properties";

    static {
        Properties props = cargarPropiedades();

        HOST     = props.getProperty("db.host", "127.0.0.1");
        PORT     = props.getProperty("db.port", "3306");
        DATABASE = props.getProperty("db.name", "ignis_gestor");

        String ssl      = props.getProperty("db.useSSL",               "false");
        String tz       = props.getProperty("db.serverTimezone",        "Europe/Madrid");
        String enc      = props.getProperty("db.characterEncoding",     "UTF-8");
        String pubKey   = props.getProperty("db.allowPublicKeyRetrieval","true");

        URL = String.format(
            "jdbc:mysql://%s:%s/%s?useSSL=%s&serverTimezone=%s&characterEncoding=%s&allowPublicKeyRetrieval=%s",
            HOST, PORT, DATABASE, ssl, tz, enc, pubKey
        );

        ADMIN_USER    = props.getProperty("db.admin.user",    "ignis_admin");
        ADMIN_PASS    = props.getProperty("db.admin.pass",    "");
        EMPLEADO_USER = props.getProperty("db.empleado.user", "ignis_empleado");
        EMPLEADO_PASS = props.getProperty("db.empleado.pass", "");
        CLIENTE_USER  = props.getProperty("db.cliente.user",  "ignis_cliente");
        CLIENTE_PASS  = props.getProperty("db.cliente.pass",  "");

        POOL_SIZE_MIN     = Integer.parseInt(props.getProperty("db.pool.min",            "2"));
        POOL_SIZE_MAX     = Integer.parseInt(props.getProperty("db.pool.max",            "10"));
        TIMEOUT_SEGUNDOS  = Integer.parseInt(props.getProperty("db.pool.timeoutSegundos","30"));

        log.info("Configuracion BD cargada: {}:{}/{}", HOST, PORT, DATABASE);
    }

    private static Properties cargarPropiedades() {
        Properties props = new Properties();
        try (InputStream is = ConfiguracionBD.class.getClassLoader().getResourceAsStream(FICHERO)) {
            if (is == null) {
                log.warn("No se encontro '{}' en el classpath. Se usaran valores por defecto.", FICHERO);
                return props;
            }
            props.load(is);
        } catch (IOException e) {
            log.error("Error leyendo '{}': {}. Se usaran valores por defecto.", FICHERO, e.getMessage());
        }
        return props;
    }
}
