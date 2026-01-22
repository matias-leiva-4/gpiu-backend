package cl.usach.gpiu.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entidad BitacoraAcceso (VL16)
 *
 * Registro de operaciones relevantes del sistema, tales como consultas
 * de información privada, generación de rutas, administración de contenidos
 * y reportes de incidencias.
 *
 * Permite trazabilidad, auditoría y análisis de uso, asociando cada
 * registro a usuarios, PIU, contenidos o rutas según corresponda.
 *
 * Cumple con los requisitos de seguridad y trazabilidad establecidos
 * en RNF-09 (Registro de actividades) y RNF-04 (Protección de datos).
 */
@Entity
@Table(name = "bitacora_acceso", indexes = {
        @Index(name = "idx_bitacora_fecha", columnList = "fecha_hora"),
        @Index(name = "idx_bitacora_usuario", columnList = "id_usuario"),
        @Index(name = "idx_bitacora_tipo", columnList = "tipo_accion"),
        @Index(name = "idx_bitacora_resultado", columnList = "resultado")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BitacoraAcceso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_bitacora")
    private Long idBitacora;

    // Relación R18 - BitacoraAcceso puede referenciar a Usuario
    // Quién realizó la acción
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", referencedColumnName = "id_usuario")
    private Usuario usuario;

    // Relación R18 - BitacoraAcceso puede referenciar a PIU
    // Desde qué PIU se realizó la acción (opcional)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_piu", referencedColumnName = "id_piu")
    private PIU piu;

    // Relación R18 - BitacoraAcceso puede referenciar a Contenido
    // Qué contenido fue consultado o modificado (opcional)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_contenido", referencedColumnName = "id_contenido")
    private Contenido contenido;

    // Relación R18 - BitacoraAcceso puede referenciar a Ruta
    // Qué ruta fue generada (opcional)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_ruta", referencedColumnName = "id_ruta")
    private Ruta ruta;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    @Column(name = "tipo_accion", nullable = false, length = 100)
    private String tipoAccion;
    // Valores posibles:
    // - "Consulta Privada", "Consulta Pública", "Consulta Evento"
    // - "Generación Ruta", "Cálculo Ruta"
    // - "Crear Contenido", "Editar Contenido", "Validar Contenido", "Rechazar Contenido"
    // - "Reportar Incidencia", "Solicitar Desconexión"
    // - "Login", "Logout", "Intento Acceso Fallido"

    @Column(name = "descripcion_accion", length = 500)
    private String descripcionAccion;

    @Column(name = "resultado", nullable = false, length = 50)
    private String resultado;
    // Valores posibles: "Éxito", "Error", "Fallo", "Cancelado", "No autorizado"

    @Column(name = "codigo_error", length = 50)
    private String codigoError;

    @Column(name = "mensaje_error", length = 500)
    private String mensajeError;

    @Column(name = "ip_origen", length = 45)
    private String ipOrigen; // IPv4 o IPv6

    @Column(name = "dispositivo", length = 100)
    private String dispositivo; // Web, PIU, Móvil, Tablet

    @Column(name = "navegador", length = 100)
    private String navegador;

    @Column(name = "tiempo_respuesta")
    private Long tiempoRespuesta; // en milisegundos

    @Column(name = "metodo_http", length = 10)
    private String metodoHttp; // GET, POST, PUT, DELETE

    @Column(name = "endpoint", length = 255)
    private String endpoint; // URL del endpoint accedido

    @Column(name = "datos_adicionales", columnDefinition = "TEXT")
    private String datosAdicionales; // JSON con información extra si es necesario

    @Column(name = "nivel_severidad", length = 20)
    private String nivelSeveridad; // INFO, WARNING, ERROR, CRITICAL

    // Constructor para registros exitosos básicos
    public BitacoraAcceso(Usuario usuario, String tipoAccion, String resultado) {
        this.usuario = usuario;
        this.tipoAccion = tipoAccion;
        this.resultado = resultado;
        this.fechaHora = LocalDateTime.now();
        this.nivelSeveridad = "INFO";
    }

    // Constructor para registros con PIU
    public BitacoraAcceso(Usuario usuario, PIU piu, String tipoAccion,
                          String descripcionAccion, String resultado) {
        this.usuario = usuario;
        this.piu = piu;
        this.tipoAccion = tipoAccion;
        this.descripcionAccion = descripcionAccion;
        this.resultado = resultado;
        this.fechaHora = LocalDateTime.now();
        this.nivelSeveridad = "INFO";
    }

    // Constructor para registros con contenido
    public BitacoraAcceso(Usuario usuario, Contenido contenido, String tipoAccion,
                          String resultado) {
        this.usuario = usuario;
        this.contenido = contenido;
        this.tipoAccion = tipoAccion;
        this.resultado = resultado;
        this.fechaHora = LocalDateTime.now();
        this.nivelSeveridad = "INFO";
    }

    // Constructor para registros con error
    public BitacoraAcceso(Usuario usuario, String tipoAccion, String resultado,
                          String codigoError, String mensajeError) {
        this.usuario = usuario;
        this.tipoAccion = tipoAccion;
        this.resultado = resultado;
        this.codigoError = codigoError;
        this.mensajeError = mensajeError;
        this.fechaHora = LocalDateTime.now();
        this.nivelSeveridad = "ERROR";
    }

    // Constructor para registros de seguridad (intentos fallidos)
    public BitacoraAcceso(String tipoAccion, String resultado, String ipOrigen,
                          String codigoError, String mensajeError) {
        this.tipoAccion = tipoAccion;
        this.resultado = resultado;
        this.ipOrigen = ipOrigen;
        this.codigoError = codigoError;
        this.mensajeError = mensajeError;
        this.fechaHora = LocalDateTime.now();
        this.nivelSeveridad = "WARNING";
    }

    /**
     * Método de utilidad para registrar antes de guardar
     */
    @PrePersist
    public void prePersist() {
        if (this.fechaHora == null) {
            this.fechaHora = LocalDateTime.now();
        }
        if (this.nivelSeveridad == null) {
            this.nivelSeveridad = determinarSeveridad();
        }
    }

    /**
     * Determina automáticamente el nivel de severidad según el resultado
     */
    private String determinarSeveridad() {
        if (this.resultado == null) {
            return "INFO";
        }

        switch (this.resultado.toUpperCase()) {
            case "ÉXITO":
            case "EXITO":
                return "INFO";
            case "CANCELADO":
                return "WARNING";
            case "ERROR":
            case "FALLO":
                return "ERROR";
            case "NO AUTORIZADO":
            case "ACCESO DENEGADO":
                return "CRITICAL";
            default:
                return "INFO";
        }
    }

    /**
     * Verifica si la operación fue exitosa
     */
    public boolean fueExitosa() {
        return "Éxito".equalsIgnoreCase(this.resultado) ||
                "Exito".equalsIgnoreCase(this.resultado);
    }

    /**
     * Verifica si hubo un error
     */
    public boolean tieneError() {
        return this.codigoError != null && !this.codigoError.isEmpty();
    }

    /**
     * Verifica si es un evento de seguridad crítico
     */
    public boolean esCritico() {
        return "CRITICAL".equalsIgnoreCase(this.nivelSeveridad);
    }

    /**
     * Verifica si es un intento de acceso no autorizado
     */
    public boolean esIntentoNoAutorizado() {
        return "No autorizado".equalsIgnoreCase(this.resultado) ||
                "Acceso denegado".equalsIgnoreCase(this.resultado) ||
                (this.tipoAccion != null && this.tipoAccion.contains("Intento Acceso Fallido"));
    }

    /**
     * Obtiene un resumen corto del registro para logs
     */
    public String getResumenLog() {
        StringBuilder sb = new StringBuilder();
        sb.append("[").append(this.nivelSeveridad).append("] ");
        sb.append(this.tipoAccion).append(" - ");
        sb.append(this.resultado);
        if (this.usuario != null) {
            sb.append(" (Usuario: ").append(this.usuario.getIdUsuario()).append(")");
        }
        if (this.piu != null) {
            sb.append(" (PIU: ").append(this.piu.getIdPiu()).append(")");
        }
        return sb.toString();
    }
}