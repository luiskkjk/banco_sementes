package hiragi.innovatracker.mapper;

import hiragi.innovatracker.dto.ComunidadeRequestDTO;
import hiragi.innovatracker.dto.ComunidadeResponseDTO;
import hiragi.innovatracker.model.TbComunidade;
import hiragi.innovatracker.util.Texto;
import org.springframework.stereotype.Component;

@Component
public class ComunidadeMapper {

    public TbComunidade paraEntidade(ComunidadeRequestDTO dto) {
        TbComunidade entidade = new TbComunidade();
        atualizar(entidade, dto);
        return entidade;
    }

    public void atualizar(TbComunidade entidade, ComunidadeRequestDTO dto) {
        entidade.setNmeComunidade(Texto.limpar(dto.nmeComunidade()));
        entidade.setNmeMunicipioComunidade(Texto.limpar(dto.nmeMunicipioComunidade()));
        entidade.setSglUfComunidade(Texto.maiusculas(dto.sglUfComunidade()));
        entidade.setDscBiomaComunidade(Texto.limpar(dto.dscBiomaComunidade()));
        entidade.setVlrLatitudeComunidade(dto.vlrLatitudeComunidade());
        entidade.setVlrLongitudeComunidade(dto.vlrLongitudeComunidade());
    }

    public ComunidadeResponseDTO paraResposta(TbComunidade entidade) {
        return new ComunidadeResponseDTO(
                entidade.getIdtComunidade(),
                entidade.getNmeComunidade(),
                entidade.getNmeMunicipioComunidade(),
                entidade.getSglUfComunidade(),
                entidade.getDscBiomaComunidade(),
                entidade.getVlrLatitudeComunidade(),
                entidade.getVlrLongitudeComunidade());
    }
}
