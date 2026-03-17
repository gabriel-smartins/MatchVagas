package br.com.gabrielmartins.gestao_vagas.modules.candidate.controllers;

import br.com.gabrielmartins.gestao_vagas.modules.candidate.CandidateEntity;
import br.com.gabrielmartins.gestao_vagas.modules.candidate.dto.ProfileCandidateResponseDTO;
import br.com.gabrielmartins.gestao_vagas.modules.candidate.useCases.ApplyJobCandidateUseCase;
import br.com.gabrielmartins.gestao_vagas.modules.candidate.useCases.CreateCandidateUseCase;
import br.com.gabrielmartins.gestao_vagas.modules.candidate.useCases.ListAllJobsByFilterUseCase;
import br.com.gabrielmartins.gestao_vagas.modules.candidate.useCases.ProfileCandidateUseCase;
import br.com.gabrielmartins.gestao_vagas.modules.company.entities.JobEntity;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/candidate")
@Tag(name = "Candidato" , description = "Informações do candidato")
public class CandidateController {

    @Autowired
    private CreateCandidateUseCase createCandidateUseCase;

    @Autowired
    private ProfileCandidateUseCase profileCandidateUseCase;

    @Autowired
    private ListAllJobsByFilterUseCase listAllJobsByFilterUseCase;

    @Autowired
    private ApplyJobCandidateUseCase applyJobCandidateUseCase;

    @PostMapping("/")
    @Operation(summary = "Cadastro de candidato",
            description = "Essa função é responsavel por cadastrar um candidato")
    @ApiResponses({
            @ApiResponse(responseCode = "200" , content = {
                    @Content(schema = @Schema(implementation = CandidateEntity.class))
            }),
            @ApiResponse(responseCode = "400" , description = "User already exists")
    })
    public ResponseEntity<Object> create(@Valid @RequestBody CandidateEntity candidateEntity) {
      try {
         var result = this.createCandidateUseCase.execute(candidateEntity);
         return ResponseEntity.ok().body(result);

      } catch (Exception e) {
          return ResponseEntity.badRequest().body(e.getMessage());
      }
    }

    @GetMapping("/")
    @PreAuthorize("hasRole('CANDIDATE')")

    @Operation(summary = "Perfil do candidato",
            description = "Essa função é responsavel por buscar as informações do perfil privado do candidato")
    @ApiResponses({
            @ApiResponse(responseCode = "200" , content = {
                    @Content(schema = @Schema(implementation = ProfileCandidateResponseDTO.class))
            }),
            @ApiResponse(responseCode = "400" , description = "User not found.")
    })
    @SecurityRequirement(name = "jwt_auth")
    public ResponseEntity<Object> get(HttpServletRequest request) {
       var candidateId = request.getAttribute("candidate_id");

       try {
           var profile = profileCandidateUseCase.execute(UUID.fromString(candidateId.toString()));

           return ResponseEntity.ok().body(profile);

       }catch (Exception e) {
           return ResponseEntity.badRequest().body(e.getMessage());
       }
    }

    @GetMapping("/jobs")
    @PreAuthorize("hasRole('CANDIDATE')")
    @Operation(summary = "Listagem de vagas disponiveis para o candidato",
            description = "Essa função é responsavel por listar todas as vagas disponiveis com base em um filtro")
    @ApiResponses({
            @ApiResponse(responseCode = "200" , content = {
                    @Content(array = @ArraySchema(schema = @Schema(implementation = JobEntity.class)))
            })
    })
    @SecurityRequirement(name = "jwt_auth")
    public List<JobEntity> findJobByFilter(@RequestParam String filter) {

        return listAllJobsByFilterUseCase.execute(filter);

    }

    @PostMapping("/job/apply")
    @PreAuthorize("hasRole('CANDIDATE')")
    @Operation(summary = "Inscrição de um candidato para uma vaga",
            description = "Essa função é responsavel por inscrever um candidato em uma vaga")
    @SecurityRequirement(name = "jwt_auth")
    public ResponseEntity<Object> applyJob(HttpServletRequest request, @RequestBody UUID jobId) {

        try {
            var candidateId = request.getAttribute("candidate_id");

            var result = this.applyJobCandidateUseCase.execute(UUID.fromString(candidateId.toString()) , jobId);

            return ResponseEntity.ok().body(result);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }

    }
}
