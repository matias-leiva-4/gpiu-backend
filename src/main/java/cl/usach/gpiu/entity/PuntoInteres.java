package cl.usach.gpiu.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad que representa un punto de interés navegable dentro del campus.
 * Un punto de interés puede ser: una sala, entrada, patio, pasillo, escalera,
 * ascensor, servicio (baño, cafetería), etc.
 * Se utiliza para el cálculo de rutas de navegación.
 */
@Entity
@Table(name = "puntos_interes", indexes = {
        @Index(name = "idx_punto_codigo", columnList = "codigo"),
        @Index(name = "idx_punto_campus", columnList = "campus_id"),
        @Index(name = "idx_punto_tipo", columnList = "tipo"),
        @Index(name = "idx_punto_coordenadas", columnList = "latitud, longitud")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PuntoInteres {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Código único del punto de interés (ej: "ENTRADA-NORTE", "PATIO-A", "BAÑO-H-1")
     */
    @NotBlank(message = "El código del punto de interés es obligatorio")
    @Column(unique = true, nullable = false, length = 50)
    private String codigo;

    /**
     * Nombre descriptivo del punto de interés
     */
    @NotBlank(message = "El nombre del punto de interés es obligatorio")
    @Column(nullable = false, length = 150)
    private String nombre;

    /**
     * Descripción adicional del punto de interés
     */
    @Column(length = 500)
    private String descripcion;

    /**
     * Tipo de punto de interés
     * Ejemplos: SALA, ENTRADA, SALIDA, PATIO, PASILLO, ESCALERA, ASCENSOR,
     * BAÑO, CAFETERIA, BIBLIOTECA, ESTACIONAMIENTO, PARADERO, etc.
     */
    @NotBlank(message = "El tipo de punto de interés es obligatorio")
    @Column(nullable = false, length = 50)
    private String tipo;

    /**
     * Latitud geográfica del punto (coordenada GPS)
     */
    @Column(precision = 10, scale = 7)
    private BigDecimal latitud;

    /**
     * Longitud geográfica del punto (coordenada GPS)
     */
    @Column(precision = 10, scale = 7)
    private BigDecimal longitud;

    /**
     * Piso donde se encuentra el punto (-1 = subterráneo, 0 = planta baja, 1+ = pisos superiores)
     */
    @Column
    private Integer piso;

    /**
     * Indica si el punto es accesible para personas con movilidad reducida
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean accesible = false;

    /**
     * Indica si el punto es navegable (se puede usar en rutas)
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean navegable = true;

    /**
     * Indica si el punto es un destino final (no solo un punto intermedio)
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean esDestino = true;

    /**
     * Campus al que pertenece este punto de interés
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campus_id", nullable = false)
    @NotNull(message = "El campus es obligatorio")
    private Campus campus;

    /**
     * Sala asociada a este punto de interés (opcional)
     * Un punto de interés puede corresponder a una sala específica
     */
    @OneToOne
    @JoinColumn(name = "sala_id")
    private Sala sala;

    /**
     * Lista de rutas que tienen este punto como origen
     */
    @OneToMany(mappedBy = "origen", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Ruta> rutasOrigen = new ArrayList<>();

    /**
     * Lista de rutas que tienen este punto como destino
     */
    @OneToMany(mappedBy = "destino", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Ruta> rutasDestino = new ArrayList<>();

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
     * Verifica si el punto tiene coordenadas GPS válidas.
     *
     * @return true si tiene latitud y longitud, false en caso contrario
     */
    public boolean tieneCoordenadas() {
        return latitud != null && longitud != null;
    }

    /**
     * Verifica si el punto está asociado a una sala.
     *
     * @return true si tiene sala asociada, false en caso contrario
     */
    public boolean tieneSala() {
        return sala != null;
    }

    /**
     * Verifica si el punto es de tipo entrada.
     *
     * @return true si es entrada, false en caso contrario
     */
    public boolean esEntrada() {
        return tipo != null && tipo.toUpperCase().contains("ENTRADA");
    }

    /**
     * Verifica si el punto es de tipo salida.
     *
     * @return true si es salida, false en caso contrario
     */
    public boolean esSalida() {
        return tipo != null && tipo.toUpperCase().contains("SALIDA");
    }

    /**
     * Verifica si el punto es de tipo servicio (baño, cafetería, etc).
     *
     * @return true si es servicio, false en caso contrario
     */
    public boolean esServicio() {
        return tipo != null && (
                tipo.toUpperCase().contains("BAÑO") ||
                        tipo.toUpperCase().contains("CAFETERIA") ||
                        tipo.toUpperCase().contains("BIBLIOTECA") ||
                        tipo.toUpperCase().contains("CASINO")
        );
    }

    /**
     * Verifica si el punto es de tipo circulación (pasillo, escalera, ascensor).
     *
     * @return true si es circulación, false en caso contrario
     */
    public boolean esCirculacion() {
        return tipo != null && (
                tipo.toUpperCase().contains("PASILLO") ||
                        tipo.toUpperCase().contains("ESCALERA") ||
                        tipo.toUpperCase().contains("ASCENSOR")
        );
    }

    /**
     * Obtiene el nombre completo del punto incluyendo el campus.
     *
     * @return Nombre completo del punto
     */
    public String getNombreCompleto() {
        if (campus != null) {
            return campus.getNombre() + " - " + nombre;
        }
        return nombre;
    }

    /**
     * Calcula la distancia euclidiana aproximada entre este punto y otro.
     * Nota: Esta es una aproximación simple, no considera rutas reales ni obstáculos.
     *
     * @param otro Otro punto de interés
     * @return Distancia aproximada en grados (para GPS), null si no hay coordenadas
     */
    public BigDecimal calcularDistanciaAproximada(PuntoInteres otro) {
        if (!this.tieneCoordenadas() || !otro.tieneCoordenadas()) {
            return null;
        }

        // Diferencias en latitud y longitud
        BigDecimal difLat = this.latitud.subtract(otro.latitud);
        BigDecimal difLon = this.longitud.subtract(otro.longitud);

        // Distancia euclidiana simple (teorema de Pitágoras)
        BigDecimal cuadradoLat = difLat.multiply(difLat);
        BigDecimal cuadradoLon = difLon.multiply(difLon);
        BigDecimal suma = cuadradoLat.add(cuadradoLon);

        // Raíz cuadrada aproximada
        return BigDecimal.valueOf(Math.sqrt(suma.doubleValue()));
    }

    /**
     * Verifica si este punto está en el mismo piso que otro.
     *
     * @param otro Otro punto de interés
     * @return true si están en el mismo piso, false en caso contrario
     */
    public boolean estaMismoPiso(PuntoInteres otro) {
        if (this.piso == null || otro.piso == null) {
            return false;
        }
        return this.piso.equals(otro.piso);
    }

    @Override
    public String toString() {
        return "PuntoInteres{" +
                "id=" + id +
                ", codigo='" + codigo + '\'' +
                ", nombre='" + nombre + '\'' +
                ", tipo='" + tipo + '\'' +
                ", piso=" + piso +
                ", accesible=" + accesible +
                ", navegable=" + navegable +
                ", campus=" + (campus != null ? campus.getNombre() : "null") +
                ", sala=" + (sala != null ? sala.getCodigo() : "null") +
                '}';
    }
}