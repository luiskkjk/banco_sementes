package hiragi.innovatracker.mapper;

import hiragi.innovatracker.dto.GuardiaoRequestDTO;
import hiragi.innovatracker.dto.GuardiaoResponseDTO;
import hiragi.innovatracker.model.TbGuardiao;
import hiragi.innovatracker.util.Texto;
import hiragi.innovatracker.validation.CpfValidator;
import org.springframework.stereotype.Component;

@Component
public class GuardiaoMapper {

    public TbGuardiao paraEntidade(GuardiaoRequestDTO dto) {
        TbGuardiao entidade = new TbGuardiao();
        entidade.setFlgAtivoGuardiao(dto.flgAtivoGuardiao() != null ? dto.flgAtivoGuardiao() : true);
        atualizar(entidade, dto);
        return entidade;
    }

    /** CPF fica só com dígitos e o e-mail em minúsculas. A situação é tratada pelo service. */
    public void atualizar(TbGuardiao entidade, GuardiaoRequestDTO dto) {
        entidade.setNmeGuardiao(Texto.limpar(dto.nmeGuardiao()));
        entidade.setCpfGuardiao(CpfValidator.somenteDigitos(dto.cpfGuardiao()));
        entidade.setEmlGuardiao(Texto.email(dto.emlGuardiao()));
        entidade.setDtaNascimentoGuardiao(dto.dtaNascimentoGuardiao());
        entidade.setDscPropriedadeGuardiao(Texto.limpar(dto.dscPropriedadeGuardiao()));
    }

    public GuardiaoResponseDTO paraResposta(TbGuardiao entidade) {
        return new GuardiaoResponseDTO(
                entidade.getIdtGuardiao(),
                entidade.getNmeGuardiao(),
                entidade.getCpfGuardiao(),
                entidade.getEmlGuardiao(),
                entidade.getDtaNascimentoGuardiao(),
                entidade.getDscPropriedadeGuardiao(),
                entidade.getFlgAtivoGuardiao(),
                entidade.getDttCriacaoGuardiao());
    }
}
