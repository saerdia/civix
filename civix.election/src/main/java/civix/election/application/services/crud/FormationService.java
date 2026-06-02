package civix.election.application.services.crud;

import civix.core.constantes.ErrorCodes;
import civix.core.exception.BusinessException;
import civix.election.application.dto.FormationDto;
import civix.election.application.mappers.FormationMapper;
import civix.election.infrastructure.repository.FormationRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FormationService {

    private final FormationRepository formationRepository;
    private final FormationMapper formationMapper;

    public FormationService(
            FormationRepository formationRepository,
            FormationMapper formationMapper) {
        this.formationRepository = formationRepository;
        this.formationMapper = formationMapper;
    }

    public FormationDto.FormationRB get(Integer formationId) {
        var formation = formationRepository.findById(formationId).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : formation inexistante.")
        );

        return formationMapper.toDto(formation);
    }

    public List<FormationDto.FormationRB> list() {
        return formationRepository.findAll()
                .stream()
                .map(formationMapper::toDto)
                .toList();
    }

    @Transactional
    public FormationDto.FormationRB create(FormationDto.FormationCreatePB formationCreatePB) {
        validateType(formationCreatePB.type());

        if (formationRepository.findByNomAndPays(formationCreatePB.nom(), formationCreatePB.pays()).isPresent()) {
            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
                    "Une formation avec ce nom existe déjà pour ce pays.");
        }

        var formation = formationMapper.toEntity(formationCreatePB);
        formation = formationRepository.save(formation);

        return formationMapper.toDto(formation);
    }

    @Transactional
    public FormationDto.FormationRB update(FormationDto.FormationUpdatePB formationUpdatePB, Integer formationId) {
        var formation = formationRepository.findById(formationId).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : formation inexistante.")
        );

        validateType(formationUpdatePB.type());

        if (formationRepository.findByNomAndPaysAndIdNot(
                formationUpdatePB.nom(),
                formationUpdatePB.pays(),
                formation.getId()
        ).isPresent()) {
            throw new BusinessException(409, ErrorCodes.DATA_CONFLICT,
                    "Une formation avec ce nom existe déjà pour ce pays.");
        }

        formation = formationMapper.toEntity(formationUpdatePB, formation);
        formation = formationRepository.save(formation);

        return formationMapper.toDto(formation);
    }

    @Transactional
    public void delete(Integer formationId) {
        var formation = formationRepository.findById(formationId).orElseThrow(() ->
                new BusinessException(400, ErrorCodes.INVALID_REFERENCE, "Référence invalide : formation inexistante.")
        );

        formationRepository.delete(formation);
    }

    private void validateType(String type) {
        if (type == null || type.isBlank()) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "Le type de la formation est obligatoire.");
        }

        if (!"SYNDICAT".equals(type)
                && !"PARTI".equals(type)
                && !"ASSOCIATION".equals(type)
                && !"COLLECTIF".equals(type)
                && !"ENTREPRISE".equals(type)
                && !"AUTRE".equals(type)) {
            throw new BusinessException(400, ErrorCodes.INVALID_REQUEST,
                    "Le type de la formation est invalide.");
        }
    }
}