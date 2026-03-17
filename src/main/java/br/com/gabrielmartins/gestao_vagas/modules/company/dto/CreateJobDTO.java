package br.com.gabrielmartins.gestao_vagas.modules.company.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateJobDTO {

   @Schema(example = "Vaga para pessoa desenvolvedora Junior" , requiredMode = Schema.RequiredMode.REQUIRED)
   private String description;

   @Schema(example = "JUNIOR" , requiredMode = Schema.RequiredMode.REQUIRED)
   private String level;

   @Schema(example = "GymPass, plano de saúde, DayOff no dia do aniversario" , requiredMode = Schema.RequiredMode.REQUIRED)
   private  String benefits;
}
