package hiragi.innovatracker.config;

import hiragi.innovatracker.model.*;
import hiragi.innovatracker.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final TdCategoriaSementeRepository categoriaRepository;
    private final TbVariedadeSementeRepository variedadeRepository;
    private final TbGuardiaoRepository guardiaoRepository;
    private final TbComunidadeRepository comunidadeRepository;
    private final TaGuardiaoComunidadeRepository guardiaoComunidadeRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (categoriaRepository.count() == 0) {
            TdCategoriaSemente graos = categoriaRepository.save(TdCategoriaSemente.builder()
                    .sglCategoriaSemente("GRAO")
                    .nmeCategoriaSemente("Grãos")
                    .dscCategoriaSemente("Cereais e leguminosas crioulas como milho, feijão e arroz.")
                    .build());

            TdCategoriaSemente hortalicas = categoriaRepository.save(TdCategoriaSemente.builder()
                    .sglCategoriaSemente("HORT")
                    .nmeCategoriaSemente("Hortaliças")
                    .dscCategoriaSemente("Sementes de olerícolas, abóboras, tomates e folhosas tradicionais.")
                    .build());

            categoriaRepository.save(TdCategoriaSemente.builder()
                    .sglCategoriaSemente("FORR")
                    .nmeCategoriaSemente("Forrageiras")
                    .dscCategoriaSemente("Espécies voltadas à cobertura de solo, adubação verde e alimentação animal.")
                    .build());

            variedadeRepository.save(TbVariedadeSemente.builder()
                    .tdCategoriaSemente(graos)
                    .nmePopularVariedadeSemente("Milho Crioulo Asteca")
                    .nmeCientificoVariedadeSemente("Zea mays L.")
                    .dscAdaptabilidadeSolo("Latossolo Vermelho-Amarelo bem drenado")
                    .dscAdaptabilidadeClima("Tropical Semiúmido / Cerrado")
                    .qtdCicloDias(115)
                    .obsVariedadeSemente("Variedade rústica tradicional com boa resistência ao veranico.")
                    .flgAtivaVariedadeSemente(true)
                    .build());

            variedadeRepository.save(TbVariedadeSemente.builder()
                    .tdCategoriaSemente(hortalicas)
                    .nmePopularVariedadeSemente("Abóbora Menina Brasileira")
                    .nmeCientificoVariedadeSemente("Cucurbita moschata")
                    .dscAdaptabilidadeSolo("Solo franco-argiloso rico em matéria orgânica")
                    .dscAdaptabilidadeClima("Tropical e Subtropical")
                    .qtdCicloDias(130)
                    .obsVariedadeSemente("Alta durabilidade pós-colheita em paiol comunitário.")
                    .flgAtivaVariedadeSemente(true)
                    .build());

            log.info("Dados iniciais de categorias e variedades de sementes carregados.");
        }

        if (guardiaoRepository.count() == 0 && comunidadeRepository.count() == 0) {
            TbGuardiao g1 = guardiaoRepository.save(TbGuardiao.builder()
                    .nmeGuardiao("Maria das Dores Silva")
                    .cpfGuardiao("52998224725")
                    .emlGuardiao("maria.silva@sementescrioulas.org.br")
                    .dtaNascimentoGuardiao(LocalDate.of(1972, 5, 14))
                    .dscPropriedadeGuardiao("Sítio Boa Esperança - Gleba 04")
                    .flgAtivoGuardiao(true)
                    .build());

            TbGuardiao g2 = guardiaoRepository.save(TbGuardiao.builder()
                    .nmeGuardiao("José Antônio Pereira")
                    .cpfGuardiao("98765432100")
                    .emlGuardiao("jose.pereira@sementescrioulas.org.br")
                    .dtaNascimentoGuardiao(LocalDate.of(1968, 9, 22))
                    .dscPropriedadeGuardiao("Chácara Água Limpa - Núcleo Rural")
                    .flgAtivoGuardiao(true)
                    .build());

            TbComunidade c1 = comunidadeRepository.save(TbComunidade.builder()
                    .nmeComunidade("Assentamento Chapadinha")
                    .nmeMunicipioComunidade("Brazlândia")
                    .sglUfComunidade("DF")
                    .dscBiomaComunidade("Cerrado")
                    .vlrLatitudeComunidade(new BigDecimal("-15.670000"))
                    .vlrLongitudeComunidade(new BigDecimal("-48.200000"))
                    .build());

            TbComunidade c2 = comunidadeRepository.save(TbComunidade.builder()
                    .nmeComunidade("Comunidade Quilombola Kalunga Engenho II")
                    .nmeMunicipioComunidade("Cavalcante")
                    .sglUfComunidade("GO")
                    .dscBiomaComunidade("Cerrado")
                    .vlrLatitudeComunidade(new BigDecimal("-13.800000"))
                    .vlrLongitudeComunidade(new BigDecimal("-47.460000"))
                    .build());

            guardiaoComunidadeRepository.save(TaGuardiaoComunidade.builder()
                    .tbGuardiao(g1)
                    .tbComunidade(c1)
                    .dscPapelComunidade("Coordenadora do Banco Comunitário")
                    .dtaVinculoComunidade(LocalDate.of(2022, 8, 10))
                    .flgAtivoVinculo(true)
                    .obsVinculoComunidade("Responsável pelo inventário anual de sementes.")
                    .build());

            guardiaoComunidadeRepository.save(TaGuardiaoComunidade.builder()
                    .tbGuardiao(g2)
                    .tbComunidade(c2)
                    .dscPapelComunidade("Guardião Multiplicador")
                    .dtaVinculoComunidade(LocalDate.of(2023, 2, 18))
                    .flgAtivoVinculo(true)
                    .obsVinculoComunidade("Especialista em multiplicação de milho e feijão crioulo.")
                    .build());

            log.info("Dados iniciais de guardiões, comunidades e vínculos carregados.");
        }
    }
}
