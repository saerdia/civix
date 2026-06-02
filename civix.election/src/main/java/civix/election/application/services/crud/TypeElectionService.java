/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/springframework/Service.java to edit this template
 */
package civix.election.application.services.crud;

import civix.core.model.entities.TypeElection;
import civix.election.application.dto.TypeElectionDto;
import civix.election.application.mappers.TypeElectionMapper;
import civix.election.infrastructure.repository.TypeElectionRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author A1047782
 */
@Service
public class TypeElectionService {

    @Autowired
    private TypeElectionMapper typeElectionMapper;

    @Autowired
    private TypeElectionRepository typeElectionRepository;

    public TypeElectionDto.TypeElectionRB typeElectionCreate(TypeElectionDto.TypeElectionCreatePB typeElectionCreatePB) {
        TypeElection typeElection = typeElectionMapper.toEntity(typeElectionCreatePB);
        typeElection = typeElectionRepository.save(typeElection);
        return typeElectionMapper.toDto(typeElection);
    }

    public List<TypeElectionDto.TypeElectionRB> typeElectionList() {
        return typeElectionRepository.findAll().stream().map(tp -> typeElectionMapper.toDto(tp)).toList();
    }
}
