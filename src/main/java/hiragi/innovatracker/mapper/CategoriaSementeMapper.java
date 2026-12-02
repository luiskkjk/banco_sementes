package hiragi.innovatracker.mapper;

import hiragi.innovatracker.dto.CategoriaSementeRequestDTO;
import hiragi.innovatracker.dto.CategoriaSementeResponseDTO;
import hiragi.innovatracker.model.TdCategoriaSemente;
import hiragi.innovatracker.util.Texto;
import org.springframework.stereotype.Component;

@Component
public class CategoriaSementeMapper {

    public TdCategoriaSemente paraEntidade(CategoriaSementeRequestDTO dto) {
        TdCategoriaSemente entidade = new TdCategoriaSemente();
        atualizar(entidade, dto);
        return entidade;
    }

    /** Copia os dados da requisição (já normalizados) para a entidade. */
    public void atualizar(TdCategoriaSemente entidade, CategoriaSementeRequestDTO dto) {
        entidade.setSglCategoriaSemente(Texto.maiusculas(dto.sglCategoriaSemente()));
        entidade.setNmeCategoriaSemente(Texto.limpar(dto.nmeCategoriaSemente()));
        entidade.setDscCategoriaSemente(Texto.limpar(dto.dscCategoriaSemente()));
    }

    public CategoriaSementeResponseDTO paraResposta(TdCategoriaSemente entidade) {
        return new CategoriaSementeResponseDTO(
                entidade.getIdtCategoriaSemente(),
                entidade.getSglCategoriaSemente(),
                entidade.getNmeCategoriaSemente(),
                entidade.getDscCategoriaSemente());
    }
}
