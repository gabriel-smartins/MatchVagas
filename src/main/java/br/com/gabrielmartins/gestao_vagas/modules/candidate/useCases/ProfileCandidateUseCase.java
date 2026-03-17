package br.com.gabrielmartins.gestao_vagas.modules.candidate.useCases;

import br.com.gabrielmartins.gestao_vagas.exceptions.UserNotFoundException;
import br.com.gabrielmartins.gestao_vagas.modules.candidate.CandidateRepository;
import br.com.gabrielmartins.gestao_vagas.modules.candidate.dto.ProfileCandidateResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ProfileCandidateUseCase {

    @Autowired
    CandidateRepository candidateRepository;

    public ProfileCandidateResponseDTO execute(UUID candidateId) {
      var candidate = this.candidateRepository.findById(candidateId)
              .orElseThrow(
                      () -> {
                          throw new UserNotFoundException();
                      });

        var candidateDTO = ProfileCandidateResponseDTO.builder()
                .description(candidate.getDescription())
                .username(candidate.getUsername())
                .email(candidate.getEmail())
                .name(candidate.getName())
                .id(candidate.getId())
                .build();
        
        return candidateDTO;

    }
}
