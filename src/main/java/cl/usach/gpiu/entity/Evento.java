package cl.usach.gpiu.entity;

import cl.usach.gpiu.enums.EstadoContenido;
import cl.usach.gpiu.enums.TipoContenido;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

/**
 * Entidad Evento (VL03)
 *
 * Especialización de Contenido que representa una actividad académica,
 * cultural o institucional relevante para la comunidad universitaria
 * (charlas, ceremonias, talleres, actividades deportivas, entre otras).
 *
 * Hereda los atributos y el ciclo editorial de Contenido y agrega
 * información específica como fecha, horario y tipo de evento.
 *
 * Puede estar asociado a una sala donde se realiza y servir como
 * destino para el cálculo de rutas.
 */
@Entity
@Table(name = "evento")
@DiscriminatorValue("EVENTO")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Evento extends Contenido {

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "horario_inicio")
    private LocalTime horarioInicio;

    @Column(name = "horario_fin")
    private LocalTime horarioFin;

    @Column(name = "tipo_evento", length = 100)
    private String tipoEvento; // Charla, Ceremonia, Taller, Deportivo, Cultural, Académico

    @Column(name = "duracion_estimada")
    private Integer duracionEstimada; // en minutos

    @Column(name = "cupo_maximo")
    private Integer cupoMaximo;

    @Column(name = "requiere_inscripcion")
    private Boolean requiereInscripcion = false;

    @Column(name = "publico_objetivo", length = 255)
    private String publicoObjetivo; // Estudiantes, Profesores, Funcionarios, Público general

    @Column(name = "organizador", length = 255)
    private String organizador;

    @Column(name = "contacto", length = 255)
    private String contacto;

    @Column(name = "url_inscripcion", length = 500)
    private String urlInscripcion;

    // Relación R5 - Evento se realiza en Sala (0..1)
    // Un evento puede tener una sala asociada donde se realiza presencialmente
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_sala", referencedColumnName = "id")
    private Sala sala;

    // Constructor personalizado para facilitar la creación
    public Evento(String titulo, String cuerpo, String categoria,
                  LocalDate fecha, String tipoEvento, UnidadOrganizacional unidadResponsable) {
        super();
        this.setTitulo(titulo);
        this.setCuerpo(cuerpo);
        this.setTipo(TipoContenido.EVENTO);
        this.setEstado(EstadoContenido.BORRADOR);
        this.setUnidadOrganizacional(unidadResponsable);
        this.fecha = fecha;
        this.tipoEvento = tipoEvento;
        this.requiereInscripcion = false;
    }

    /**
     * Verifica si el evento está vigente (aún no ha pasado)
     */
    public boolean esVigente() {
        LocalDate hoy = LocalDate.now();
        return this.fecha.isAfter(hoy) || this.fecha.isEqual(hoy);
    }

    /**
     * Verifica si el evento está en curso (es hoy y está entre hora inicio y fin)
     */
    public boolean estaEnCurso() {
        LocalDate hoy = LocalDate.now();
        LocalTime ahora = LocalTime.now();

        if (!this.fecha.isEqual(hoy)) {
            return false;
        }

        if (this.horarioInicio == null || this.horarioFin == null) {
            return true; // Si no tiene horarios definidos, se considera en curso todo el día
        }

        return ahora.isAfter(this.horarioInicio) && ahora.isBefore(this.horarioFin);
    }

    /**
     * Verifica si el evento ya finalizó
     */
    public boolean haFinalizado() {
        LocalDate hoy = LocalDate.now();
        LocalTime ahora = LocalTime.now();

        if (this.fecha.isBefore(hoy)) {
            return true;
        }

        if (this.fecha.isEqual(hoy) && this.horarioFin != null) {
            return ahora.isAfter(this.horarioFin);
        }

        return false;
    }

    /**
     * Obtiene el timestamp completo del inicio del evento
     */
    public LocalDateTime getFechaHoraInicio() {
        if (this.horarioInicio != null) {
            return LocalDateTime.of(this.fecha, this.horarioInicio);
        }
        return this.fecha.atStartOfDay();
    }

    /**
     * Obtiene el timestamp completo del fin del evento
     */
    public LocalDateTime getFechaHoraFin() {
        if (this.horarioFin != null) {
            return LocalDateTime.of(this.fecha, this.horarioFin);
        }
        if (this.horarioInicio != null && this.duracionEstimada != null) {
            return LocalDateTime.of(this.fecha, this.horarioInicio).plusMinutes(this.duracionEstimada);
        }
        return this.fecha.atTime(23, 59);
    }

    /**
     * Verifica si el evento tiene cupos disponibles
     */
    public boolean tieneCuposDisponibles(int inscritos) {
        if (this.cupoMaximo == null) {
            return true; // Sin límite de cupos
        }
        return inscritos < this.cupoMaximo;
    }

    /**
     * Obtiene la ubicación como string (para mostrar en la UI)
     */
    public String getUbicacionCompleta() {
        if (this.sala != null) {
            StringBuilder ubicacion = new StringBuilder();

            // Agregar código de la sala
            ubicacion.append(sala.getCodigoCompleto());

            // Agregar dirección del edificio si existe
            if (sala.getEdificio() != null && sala.getEdificio().getDireccion() != null) {
                ubicacion.append(", ").append(sala.getEdificio().getDireccion());
            }

            return ubicacion.toString();
        }
        return "Ubicación no especificada";
    }
}