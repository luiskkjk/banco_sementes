package hiragi.innovatracker.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(
        name = "tb_variedade_semente",
        schema = "bs",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_variedade_semente_nme_popular", columnNames = {"nme_popular_variedade_semente"})
        }
)
public class TbVariedadeSemente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idt_variedade_semente", nullable = false)
    @EqualsAndHashCode.Include
    private Long idtVariedadeSemente;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(
            name = "cod_categoria_semente",
            referencedColumnName = "idt_categoria_semente",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_categoria_semente_variedade_semente")
    )
    private TdCategoriaSemente tdCategoriaSemente;

    @Column(name = "nme_popular_variedade_semente", nullable = false, length = 100)
    private String nmePopularVariedadeSemente;

    @Column(name = "nme_cientifico_variedade_semente", nullable = false, length = 120)
    private String nmeCientificoVariedadeSemente;

    @Column(name = "dsc_adaptabilidade_solo", nullable = false, length = 120)
    private String dscAdaptabilidadeSolo;

    @Column(name = "dsc_adaptabilidade_clima", nullable = false, length = 120)
    private String dscAdaptabilidadeClima;

    @Column(name = "qtd_ciclo_dias", nullable = false)
    private Integer qtdCicloDias;

    @Column(name = "obs_variedade_semente", columnDefinition = "TEXT")
    private String obsVariedadeSemente;

    @Builder.Default
    @Column(name = "flg_ativa_variedade_semente", nullable = false)
    private Boolean flgAtivaVariedadeSemente = true;

    @Builder.Default
    @Column(name = "dtt_criacao_variedade_semente", nullable = false, insertable = false, updatable = false)
    private LocalDateTime dttCriacaoVariedadeSemente = LocalDateTime.now();

    @PrePersist
    public void prePersist() {
        if (this.dttCriacaoVariedadeSemente == null) {
            this.dttCriacaoVariedadeSemente = java.time.LocalDateTime.now();
        }
    }
}
