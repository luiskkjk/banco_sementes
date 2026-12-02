package hiragi.innovatracker.mapper;

import hiragi.innovatracker.dto.VariedadeSementeRequestDTO;
import hiragi.innovatracker.dto.VariedadeSementeResponseDTO;
import hiragi.innovatracker.model.TbVariedadeSemente;
import hiragi.innovatracker.model.TdCategoriaSemente;
import hiragi.innovatracker.util.Texto;
import org.springframework.stereotype.Component;

@Component
public class VariedadeSementeMapper {

    public TbVariedadeSemente paraEntidade(VariedadeSementeRequestDTO dto, TdCategoriaSemente categoria) {
        TbVariedadeSemente entidade = new TbVariedadeSemente();
        entidade.setFlgAtivaVariedadeSemente(dto.flgAtivaVariedadeSemente() != null ? dto.flgAtivaVariedadeSemente() : true);
        atualizar(entidade, dto, categoria);
        return entidade;
    }

    /** A situação (ativa/inativa) é tratada pelo service, pois na atualização o valor omitido é mantido. */
    public void atualizar(TbVariedadeSemente entidade, VariedadeSementeRequestDTO dto, TdCategoriaSemente categoria) {
        entidade.setTdCategoriaSemente(categoria);
        entidade.setNmePopularVariedadeSemente(Texto.limpar(dto.nmePopularVariedadeSemente()));
        entidade.setNmeCientificoVariedadeSemente(Texto.limpar(dto.nmeCientificoVariedadeSemente()));
        entidade.setDscAdaptabilidadeSolo(Texto.limpar(dto.dscAdaptabilidadeSolo()));
        entidade.setDscAdaptabilidadeClima(Texto.limpar(dto.dscAdaptabilidadeClima()));
        entidade.setQtdCicloDias(dto.qtdCicloDias());
        entidade.setObsVariedadeSemente(Texto.limparOuNulo(dto.obsVariedadeSemente()));
    }

    public VariedadeSementeResponseDTO paraResposta(TbVariedadeSemente entidade) {
        TdCategoriaSemente categoria = entidade.getTdCategoriaSemente();
        return new VariedadeSementeResponseDTO(
                entidade.getIdtVariedadeSemente(),
                categoria != null ? categoria.getIdtCategoriaSemente() : null,
                categoria != null ? categoria.getSglCategoriaSemente() : null,
                categoria != null ? categoria.getNmeCategoriaSemente() : null,
                entidade.getNmePopularVariedadeSemente(),
                entidade.getNmeCientificoVariedadeSemente(),
                entidade.getDscAdaptabilidadeSolo(),
                entidade.getDscAdaptabilidadeClima(),
                entidade.getQtdCicloDias(),
                entidade.getObsVariedadeSemente(),
                entidade.getFlgAtivaVariedadeSemente(),
                entidade.getDttCriacaoVariedadeSemente());
    }
}
