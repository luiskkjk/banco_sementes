package hiragi.innovatracker.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(
        name = "ta_guardiao_comunidade",
        schema = "bs",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_guardiao_comunidade_cod_guardiao_cod_comunidade",
                        columnNames = {"cod_guardiao", "cod_comunidade"}
                )
        }
)
public class TaGuardiaoComunidade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idt_guardiao_comunidade", nullable = false)
    @EqualsAndHashCode.Include
    private Long idtGuardiaoComunidade;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(
            name = "cod_guardiao",
            referencedColumnName = "idt_guardiao",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_guardiao_guardiao_comunidade")
    )
    private TbGuardiao tbGuardiao;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(
            name = "cod_comunidade",
            referencedColumnName = "idt_comunidade",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_comunidade_guardiao_comunidade")
    )
    private TbComunidade tbComunidade;

    @Column(name = "dsc_papel_comunidade", nullable = false, length = 100)
    private String dscPapelComunidade;

    @Column(name = "dta_vinculo_comunidade", nullable = false)
    private LocalDate dtaVinculoComunidade;

    @Builder.Default
    @Column(name = "flg_ativo_vinculo", nullable = false)
    private Boolean flgAtivoVinculo = true;

    @Column(name = "obs_vinculo_comunidade", length = 250)
    private String obsVinculoComunidade;
}
