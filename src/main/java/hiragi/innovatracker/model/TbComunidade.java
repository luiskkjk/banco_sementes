package hiragi.innovatracker.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(
        name = "tb_comunidade",
        schema = "bs",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_comunidade_nme_comunidade", columnNames = {"nme_comunidade"})
        }
)
public class TbComunidade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idt_comunidade", nullable = false)
    @EqualsAndHashCode.Include
    private Long idtComunidade;

    @Column(name = "nme_comunidade", nullable = false, length = 100)
    private String nmeComunidade;

    @Column(name = "nme_municipio_comunidade", nullable = false, length = 80)
    private String nmeMunicipioComunidade;

    @Column(name = "sgl_uf_comunidade", nullable = false, length = 2)
    private String sglUfComunidade;

    @Column(name = "dsc_bioma_comunidade", nullable = false, length = 60)
    private String dscBiomaComunidade;

    @Column(name = "vlr_latitude_comunidade", precision = 9, scale = 6)
    private BigDecimal vlrLatitudeComunidade;

    @Column(name = "vlr_longitude_comunidade", precision = 9, scale = 6)
    private BigDecimal vlrLongitudeComunidade;
}
