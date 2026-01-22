package cl.usach.gpiu.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidad que representa una ruta de navegación entre dos puntos dentro del campus.
 * Una ruta define el camino desde un punto de origen hasta un punto de destino,
 * incluyendo información sobre distancia, tiempo estimado y accesibilidad.
 */
@Entity
@Table(name = "rutas", indexes = {
        @Index(name = "idx_ruta_origen", columnList = "origen_id"),
        @Index(name = "idx_ruta_destino", columnList = "destino_id"),
        @Index(name = "idx_ruta_piu_origen", columnList = "piu_origen_id"),
        @Index(name = "idx_ruta_origen_destino", columnList = "origen_id, destino_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ruta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Punto de interés de origen de la ruta
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "origen_id", nullable = false)
    @NotNull(message = "El origen de la ruta es obligatorio")
    private PuntoInteres origen;

    /**
     * Punto de interés de destino de la ruta
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destino_id", nullable = false)
    @NotNull(message = "El destino de la ruta es obligatorio")
    private PuntoInteres destino;

    /**
     * PIU desde el cual se solicitó esta ruta (opcional)
     * Se usa para estadísticas y análisis de uso
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "piu_origen_id")
    private PIU piuOrigen;

    /**
     * Distancia estimada de la ruta en metros
     */
    @PositiveOrZero(message = "La distancia debe ser positiva o cero")
    @Column(precision = 10, scale = 2)
    private BigDecimal distanciaMetros;

    /**
     * Tiempo estimado de recorrido en minutos
     */
    @PositiveOrZero(message = "El tiempo debe ser positivo o cero")
    @Column(name = "tiempo_minutos")
    private Integer tiempoMinutos;

    /**
     * Indica si la ruta es accesible para personas con movilidad reducida
     * (no tiene escaleras, tiene rampas, ascensores, etc.)
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean accesible = false;

    /**
     * Indica si la ruta pasa por el interior de edificios
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean interior = true;

    /**
     * Indica si la ruta está activa (disponible para uso)
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean activa = true;

    /**
     * Instrucciones detalladas de la ruta en formato JSON
     * Ejemplo: [{"paso": 1, "instruccion": "Salir de la sala B-201", "punto": "..."}, ...]
     */
    @Column(columnDefinition = "TEXT")
    private String instruccionesJson;

    /**
     * Descripción textual de la ruta
     * Ejemplo: "Desde sala B-201, salir al pasillo, girar a la derecha..."
     */
    @Column(length = 2000)
    private String descripcion;

    /**
     * Nivel de dificultad de la ruta (1=fácil, 2=moderado, 3=difícil)
     */
    @Column
    private Integer nivelDificultad;

    /**
     * Número de pisos que atraviesa la ruta
     * (positivo = subir, negativo = bajar, 0 = mismo piso)
     */
    @Column
    private Integer cambiosPiso;

    /**
     * Usuario que solicitó esta ruta (opcional, para estadísticas)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    /**
     * Fecha y hora de creación/solicitud de la ruta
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
     * Obtiene el nombre completo de la ruta.
     * Ejemplo: "Desde Entrada Norte hasta Sala B-201"
     *
     * @return Nombre completo de la ruta
     */
    public String getNombreRuta() {
        String nombreOrigen = (origen != null) ? origen.getNombre() : "Origen desconocido";
        String nombreDestino = (destino != null) ? destino.getNombre() : "Destino desconocido";
        return "Desde " + nombreOrigen + " hasta " + nombreDestino;
    }

    /**
     * Verifica si la ruta es corta (menos de X metros).
     *
     * @param metrosMaximos Distancia máxima para considerar corta
     * @return true si es corta, false en caso contrario
     */
    public boolean esRutaCorta(double metrosMaximos) {
        return distanciaMetros != null &&
                distanciaMetros.doubleValue() <= metrosMaximos;
    }

    /**
     * Verifica si la ruta es rápida (menos de X minutos).
     *
     * @param minutosMaximos Tiempo máximo para considerar rápida
     * @return true si es rápida, false en caso contrario
     */
    public boolean esRutaRapida(int minutosMaximos) {
        return tiempoMinutos != null && tiempoMinutos <= minutosMaximos;
    }

    /**
     * Verifica si la ruta requiere cambio de piso.
     *
     * @return true si requiere cambio de piso, false en caso contrario
     */
    public boolean requiereCambioPiso() {
        return cambiosPiso != null && cambiosPiso != 0;
    }

    /**
     * Verifica si la ruta sube pisos.
     *
     * @return true si sube pisos, false en caso contrario
     */
    public boolean subePisos() {
        return cambiosPiso != null && cambiosPiso > 0;
    }

    /**
     * Verifica si la ruta baja pisos.
     *
     * @return true si baja pisos, false en caso contrario
     */
    public boolean bajaPisos() {
        return cambiosPiso != null && cambiosPiso < 0;
    }

    /**
     * Verifica si la ruta es en el mismo piso.
     *
     * @return true si es en el mismo piso, false en caso contrario
     */
    public boolean esMismoPiso() {
        return cambiosPiso != null && cambiosPiso == 0;
    }

    /**
     * Obtiene la clasificación de dificultad como texto.
     *
     * @return "Fácil", "Moderada", "Difícil" o "No especificada"
     */
    public String getDificultadTexto() {
        if (nivelDificultad == null) {
            return "No especificada";
        }
        return switch (nivelDificultad) {
            case 1 -> "Fácil";
            case 2 -> "Moderada";
            case 3 -> "Difícil";
            default -> "No especificada";
        };
    }

    /**
     * Calcula la velocidad promedio de la ruta en metros por minuto.
     *
     * @return Velocidad en m/min o null si no hay datos
     */
    public BigDecimal getVelocidadPromedio() {
        if (distanciaMetros == null || tiempoMinutos == null || tiempoMinutos == 0) {
            return null;
        }
        return distanciaMetros.divide(
                BigDecimal.valueOf(tiempoMinutos),
                2,
                java.math.RoundingMode.HALF_UP
        );
    }

    /**
     * Verifica si la ruta tiene instrucciones detalladas.
     *
     * @return true si tiene instrucciones, false en caso contrario
     */
    public boolean tieneInstrucciones() {
        return (instruccionesJson != null && !instruccionesJson.isBlank()) ||
                (descripcion != null && !descripcion.isBlank());
    }

    /**
     * Verifica si origen y destino están en el mismo campus.
     *
     * @return true si están en el mismo campus, false en caso contrario
     */
    public boolean esMismoCampus() {
        if (origen == null || destino == null ||
                origen.getCampus() == null || destino.getCampus() == null) {
            return false;
        }
        return origen.getCampus().getId().equals(destino.getCampus().getId());
    }

    /**
     * Obtiene el tiempo estimado en formato legible.
     * Ejemplo: "2 min", "15 min", "1h 5min"
     *
     * @return Tiempo formateado
     */
    public String getTiempoFormateado() {
        if (tiempoMinutos == null) {
            return "Tiempo no estimado";
        }

        if (tiempoMinutos < 60) {
            return tiempoMinutos + " min";
        }

        int horas = tiempoMinutos / 60;
        int minutos = tiempoMinutos % 60;

        if (minutos == 0) {
            return horas + "h";
        }

        return horas + "h " + minutos + "min";
    }

    /**
     * Obtiene la distancia en formato legible.
     * Ejemplo: "50 m", "250 m", "1.2 km"
     *
     * @return Distancia formateada
     */
    public String getDistanciaFormateada() {
        if (distanciaMetros == null) {
            return "Distancia no estimada";
        }

        double metros = distanciaMetros.doubleValue();

        if (metros < 1000) {
            return String.format("%.0f m", metros);
        }

        double kilometros = metros / 1000.0;
        return String.format("%.1f km", kilometros);
    }

    @Override
    public String toString() {
        return "Ruta{" +
                "id=" + id +
                ", origen=" + (origen != null ? origen.getCodigo() : "null") +
                ", destino=" + (destino != null ? destino.getCodigo() : "null") +
                ", distancia=" + getDistanciaFormateada() +
                ", tiempo=" + getTiempoFormateado() +
                ", accesible=" + accesible +
                ", activa=" + activa +
                '}';
    }
}