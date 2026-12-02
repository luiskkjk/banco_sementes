package hiragi.innovatracker.model;

import jakarta.persistence.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(
        name = "td_categoria_semente",
        schema = "bs",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_categoria_semente_sgl_categoria_semente", columnNames = {"sgl_categoria_semente"}),
                @UniqueConstraint(name = "uk_categoria_semente_nme_categoria_semente", columnNames = {"nme_categoria_semente"})
        }
)
public class TdCategoriaSemente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idt_categoria_semente", nullable = false)
    @EqualsAndHashCode.Include
    private Long idtCategoriaSemente;

    @Column(name = "sgl_categoria_semente", nullable = false, length = 10)
    private String sglCategoriaSemente;

    @Column(name = "nme_categoria_semente", nullable = false, length = 80)
    private String nmeCategoriaSemente;

    @Column(name = "dsc_categoria_semente", nullable = false, length = 200)
    private String dscCategoriaSemente;
}
