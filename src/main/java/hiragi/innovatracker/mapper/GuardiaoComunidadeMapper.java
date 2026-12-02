package hiragi.innovatracker.mapper;

import hiragi.innovatracker.dto.GuardiaoComunidadeRequestDTO;
import hiragi.innovatracker.dto.GuardiaoComunidadeResponseDTO;
import hiragi.innovatracker.model.TaGuardiaoComunidade;
import hiragi.innovatracker.model.TbComunidade;
import hiragi.innovatracker.model.TbGuardiao;
import hiragi.innovatracker.util.Texto;
import org.springframework.stereotype.Component;

@Component
public class GuardiaoComunidadeMapper {

    public TaGuardiaoComunidade paraEntidade(GuardiaoComunidadeRequestDTO dto, TbGuardiao guardiao, TbComunidade comunidade) {
        TaGuardiaoComunidade entidade = new TaGuardiaoComunidade();
        entidade.setFlgAtivoVinculo(dto.flgAtivoVinculo() != null ? dto.flgAtivoVinculo() : true);
        atualizar(entidade, dto, guardiao, comunidade);
        return entidade;
    }

    /** A situação (ativo/inativo) é tratada pelo service, pois na atualização o valor omitido é mantido. */
    public void atualizar(TaGuardiaoComunidade entidade, GuardiaoComunidadeRequestDTO dto,
                          TbGuardiao guardiao, TbComunidade comunidade) {
        entidade.setTbGuardiao(guardiao);
        entidade.setTbComunidade(comunidade);
        entidade.setDscPapelComunidade(Texto.limpar(dto.dscPapelComunidade()));
        entidade.setDtaVinculoComunidade(dto.dtaVinculoComunidade());
        entidade.setObsVinculoComunidade(Texto.limparOuNulo(dto.obsVinculoComunidade()));
    }

    public GuardiaoComunidadeResponseDTO paraResposta(TaGuardiaoComunidade entidade) {
        TbGuardiao guardiao = entidade.getTbGuardiao();
        TbComunidade comunidade = entidade.getTbComunidade();
        return new GuardiaoComunidadeResponseDTO(
                entidade.getIdtGuardiaoComunidade(),
                guardiao != null ? guardiao.getIdtGuardiao() : null,
                guardiao != null ? guardiao.getNmeGuardiao() : null,
                guardiao != null ? guardiao.getCpfGuardiao() : null,
                comunidade != null ? comunidade.getIdtComunidade() : null,
                comunidade != null ? comunidade.getNmeComunidade() : null,
                comunidade != null ? comunidade.getNmeMunicipioComunidade() : null,
                comunidade != null ? comunidade.getSglUfComunidade() : null,
                entidade.getDscPapelComunidade(),
                entidade.getDtaVinculoComunidade(),
                entidade.getFlgAtivoVinculo(),
                entidade.getObsVinculoComunidade());
    }
}
