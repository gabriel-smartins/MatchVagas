package br.com.gabrielmartins.gestao_vagas.modules.candidate.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProfileCandidateResponseDTO {

    @Schema(example = "Desenvolvedor Java")
    private String description;

    @Schema(example = "fulano_d_tal")
    private String username;

    @Schema(example = "fulanoD@gmail.com")
    private String email;

    @Schema(example = "Fulano de Tal")
    private String name;

    private UUID id;
}
