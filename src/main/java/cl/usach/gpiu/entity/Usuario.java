package cl.usach.gpiu.entity;

import cl.usach.gpiu.enums.Rol;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Entidad que representa un usuario del sistema GPIU.
 * Puede ser estudiante, profesor, funcionario, visitante o rol administrativo.
 *
 * @author Equipo GPIU
 * @version 1.0
 */
@Entity
@Table(name = "usuarios", indexes = {
        @Index(name = "idx_usuario_email", columnList = "email"),
        @Index(name = "idx_usuario_rut", columnList = "rut")
})
@Data
@SuppressWarnings("JpaDataSourceORMInspection")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El RUT es obligatorio")
    @Pattern(
            regexp = "^\\d{1,2}\\.?\\d{3}\\.?\\d{3}-[0-9kK]$",
            message = "El RUT debe tener el formato 12345678-9 o 12.345.678-9"
    )
    @Column(unique = true, nullable = false, length = 12)  //rut puede ser 1.234.567-8
    private String rut;

    @NotBlank(message = "El nombre es obligatorio")
    @Column(nullable = false, length = 100)
    private String nombre;

    @NotBlank(message = "El apellido es obligatorio")
    @Column(nullable = false, length = 100)
    private String apellido;

    @Email(message = "El email debe ser válido")
    @NotBlank(message = "El email es obligatorio")
    @Column(unique = true, nullable = false, length = 100)
    private String email;

    @Column(length = 15)
    private String telefono;

    @NotNull(message = "El rol es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Rol rol;

    @Column(nullable = false)
    private Boolean activo = true;

    @CreationTimestamp
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @UpdateTimestamp
    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    /**
     * Obtiene el nombre completo del usuario.
     *
     * @return Nombre completo (nombre + apellido)
     */
    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }

    /**
     * Verifica si el usuario tiene permisos administrativos.
     *
     * @return true si es admin, gestor u operador PIU
     */
    public boolean esAdministrativo() {
        return rol != null && rol.esRolAdministrativo();
    }

    /**
     * Verifica si el usuario puede acceder a información privada.
     *
     * @return true si puede acceder (todos excepto visitante)
     */
    public boolean puedeAccederInformacionPrivada() {
        return rol != null && rol.puedeAccederInformacionPrivada();
    }
}