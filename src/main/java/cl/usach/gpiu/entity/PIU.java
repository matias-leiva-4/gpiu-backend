package cl.usach.gpiu.entity;

import cl.usach.gpiu.enums.EstadoPIU;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad que representa un dispositivo PIU (Punto de Información Universitaria)
 * instalado físicamente en el campus.
 * Un PIU es un dispositivo con pantalla táctil que permite a los usuarios
 * consultar información institucional, eventos, rutas, etc.
 */
@Entity
@Table(name = "pius", indexes = {
        @Index(name = "idx_piu_codigo", columnList = "codigo"),
        @Index(name = "idx_piu_estado", columnList = "estado"),
        @Index(name = "idx_piu_sala", columnList = "sala_id"),
        @Index(name = "idx_piu_ip", columnList = "direccion_ip")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PIU {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Código único del PIU (ej: "PIU-001", "PIU-BIBLIOTECA", "PIU-ENTRADA-A")
     */
    @NotBlank(message = "El código del PIU es obligatorio")
    @Column(unique = true, nullable = false, length = 30)
    private String codigo;

    /**
     * Nombre descriptivo del PIU
     */
    @NotBlank(message = "El nombre del PIU es obligatorio")
    @Column(nullable = false, length = 150)
    private String nombre;

    /**
     * Descripción adicional del PIU (ubicación exacta, características)
     */
    @Column(length = 500)
    private String descripcion;

    /**
     * Dirección IP del dispositivo PIU en la red institucional
     */
    @Column(name = "direccion_ip", length = 45) // IPv4: 15 chars, IPv6: 45 chars
    private String direccionIp;

    /**
     * Dirección MAC del dispositivo PIU
     */
    @Column(name = "direccion_mac", length = 17) // Formato: XX:XX:XX:XX:XX:XX
    private String direccionMac;

    /**
     * Marca del dispositivo (ej: "Dell", "HP", "Lenovo", "Samsung")
     */
    @Column(length = 50)
    private String marca;

    /**
     * Modelo del dispositivo
     */
    @Column(length = 100)
    private String modelo;

    /**
     * Tamaño de pantalla en pulgadas
     */
    @Column(name = "tamano_pantalla")
    private Double tamanoPantalla;

    /**
     * Resolución de la pantalla (ej: "1920x1080", "3840x2160")
     */
    @Column(length = 20)
    private String resolucion;

    /**
     * Indica si la pantalla es táctil
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean tactil = true;

    /**
     * Estado operacional del PIU
     */
    @NotNull(message = "El estado del PIU es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private EstadoPIU estado = EstadoPIU.ACTIVO;

    /**
     * Fecha de instalación del PIU
     */
    @Column(name = "fecha_instalacion")
    private LocalDateTime fechaInstalacion;

    /**
     * Fecha del último mantenimiento realizado
     */
    @Column(name = "fecha_ultimo_mantenimiento")
    private LocalDateTime fechaUltimoMantenimiento;

    /**
     * Observaciones o notas adicionales sobre el PIU
     */
    @Column(length = 1000)
    private String observaciones;

    /**
     * Sala donde está instalado el PIU
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sala_id", nullable = false)
    @NotNull(message = "La sala es obligatoria")
    private Sala sala;

    /**
     * Usuario administrador responsable del PIU
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsable_id")
    private Usuario responsable;

    /**
     * Lista de rutas que tienen este PIU como origen
     */
    @OneToMany(mappedBy = "piuOrigen", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Ruta> rutasDesdeEstePIU = new ArrayList<>();

    /**
     * Fecha y hora de creación del registro
     */
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    /**
     * Fecha y hora de última actualización del registro
     */
    @UpdateTimestamp
    @Column
    private LocalDateTime fechaActualizacion;

    // ==================== MÉTODOS AUXILIARES ====================

    /**
     * Verifica si el PIU está operativo (ACTIVO).
     *
     * @return true si está activo, false en caso contrario
     */
    public boolean estaOperativo() {
        return EstadoPIU.ACTIVO.equals(estado);
    }

    /**
     * Verifica si el PIU está en mantenimiento.
     *
     * @return true si está en mantenimiento, false en caso contrario
     */
    public boolean estaEnMantenimiento() {
        return EstadoPIU.EN_MANTENIMIENTO.equals(estado);
    }

    /**
     * Verifica si el PIU tiene alguna falla.
     *
     * @return true si tiene falla, false en caso contrario
     */
    public boolean tieneFalla() {
        return EstadoPIU.EN_FALLA.equals(estado);
    }

    /**
     * Verifica si el PIU está desconectado.
     *
     * @return true si está desconectado, false en caso contrario
     */
    public boolean estaDesconectado() {
        return EstadoPIU.DESCONECTADO.equals(estado);
    }

    /**
     * Obtiene el código completo del PIU incluyendo la ubicación.
     * Ejemplo: "PIU-001 (Sala B-201, Edificio A)"
     *
     * @return Código completo del PIU
     */
    public String getCodigoCompleto() {
        if (sala != null) {
            return codigo + " (" + sala.getCodigoCompleto() + ")";
        }
        return codigo;
    }

    /**
     * Obtiene el nombre del campus donde está instalado el PIU.
     *
     * @return Nombre del campus o null si no está disponible
     */
    public String getNombreCampus() {
        if (sala != null && sala.getEdificio() != null && sala.getEdificio().getCampus() != null) {
            return sala.getEdificio().getCampus().getNombre();
        }
        return null;
    }

    /**
     * Obtiene el nombre del edificio donde está instalado el PIU.
     *
     * @return Nombre del edificio o null si no está disponible
     */
    public String getNombreEdificio() {
        if (sala != null && sala.getEdificio() != null) {
            return sala.getEdificio().getNombre();
        }
        return null;
    }

    /**
     * Verifica si el PIU necesita mantenimiento (más de X días sin mantenimiento).
     *
     * @param diasMaximosSinMantenimiento Días máximos sin mantenimiento
     * @return true si necesita mantenimiento, false en caso contrario
     */
    public boolean necesitaMantenimiento(int diasMaximosSinMantenimiento) {
        if (fechaUltimoMantenimiento == null) {
            return true; // Nunca ha tenido mantenimiento
        }

        LocalDateTime fechaLimite = LocalDateTime.now().minusDays(diasMaximosSinMantenimiento);
        return fechaUltimoMantenimiento.isBefore(fechaLimite);
    }

    /**
     * Registra un mantenimiento realizado en el PIU.
     * Actualiza la fecha de último mantenimiento y el estado a ACTIVO.
     */
    public void registrarMantenimiento() {
        this.fechaUltimoMantenimiento = LocalDateTime.now();
        this.estado = EstadoPIU.ACTIVO;
    }

    /**
     * Marca el PIU como en mantenimiento.
     *
     * @param observacion Observación del mantenimiento
     */
    public void marcarEnMantenimiento(String observacion) {
        this.estado = EstadoPIU.EN_MANTENIMIENTO;
        if (observacion != null && !observacion.isBlank()) {
            this.observaciones = observacion;
        }
    }

    /**
     * Marca el PIU con falla.
     *
     * @param descripcionFalla Descripción de la falla
     */
    public void marcarConFalla(String descripcionFalla) {
        this.estado = EstadoPIU.EN_FALLA;
        if (descripcionFalla != null && !descripcionFalla.isBlank()) {
            this.observaciones = descripcionFalla;
        }
    }

    /**
     * Activa el PIU (lo pone operativo).
     */
    public void activar() {
        this.estado = EstadoPIU.ACTIVO;
    }

    /**
     * Desconecta el PIU.
     *
     * @param motivo Motivo de la desconexión
     */
    public void desconectar(String motivo) {
        this.estado = EstadoPIU.DESCONECTADO;
        if (motivo != null && !motivo.isBlank()) {
            this.observaciones = motivo;
        }
    }

    /**
     * Verifica si tiene información de red (IP y MAC).
     *
     * @return true si tiene dirección IP y MAC, false en caso contrario
     */
    public boolean tieneInformacionRed() {
        return direccionIp != null && !direccionIp.isBlank() &&
                direccionMac != null && !direccionMac.isBlank();
    }

    @Override
    public String toString() {
        return "PIU{" +
                "id=" + id +
                ", codigo='" + codigo + '\'' +
                ", nombre='" + nombre + '\'' +
                ", estado=" + estado +
                ", direccionIp='" + direccionIp + '\'' +
                ", sala=" + (sala != null ? sala.getCodigo() : "null") +
                ", responsable=" + (responsable != null ? responsable.getNombreCompleto() : "null") +
                '}';
    }
}