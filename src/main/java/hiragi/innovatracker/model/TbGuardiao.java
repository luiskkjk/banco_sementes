package hiragi.innovatracker.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(
        name = "tb_guardiao",
        schema = "bs",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_guardiao_cpf_guardiao", columnNames = {"cpf_guardiao"}),
                @UniqueConstraint(name = "uk_guardiao_eml_guardiao", columnNames = {"eml_guardiao"})
        }
)
public class TbGuardiao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idt_guardiao", nullable = false)
    @EqualsAndHashCode.Include
    private Long idtGuardiao;

    @Column(name = "nme_guardiao", nullable = false, length = 100)
    private String nmeGuardiao;

    @Column(name = "cpf_guardiao", nullable = false, length = 11)
    private String cpfGuardiao;

    @Column(name = "eml_guardiao", nullable = false, length = 100)
    private String emlGuardiao;

    @Column(name = "dta_nascimento_guardiao", nullable = false)
    private LocalDate dtaNascimentoGuardiao;

    @Column(name = "dsc_propriedade_guardiao", nullable = false, length = 150)
    private String dscPropriedadeGuardiao;

    @Builder.Default
    @Column(name = "flg_ativo_guardiao", nullable = false)
    private Boolean flgAtivoGuardiao = true;

    @Builder.Default
    @Column(name = "dtt_criacao_guardiao", nullable = false, insertable = false, updatable = false)
    private LocalDateTime dttCriacaoGuardiao = LocalDateTime.now();

    @PrePersist
    public void prePersist() {
        if (this.dttCriacaoGuardiao == null) {
            this.dttCriacaoGuardiao = java.time.LocalDateTime.now();
        }
    }
}
