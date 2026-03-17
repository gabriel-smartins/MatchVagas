package br.com.gabrielmartins.gestao_vagas.modules.candidate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.validator.constraints.Length;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity(name = "candidate")
public class CandidateEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Schema(example = "Fulano de tal" , requiredMode = Schema.RequiredMode.REQUIRED, description = "nome do candidato")
    private String name;

    @Pattern(regexp = "\\S+" , message = "O campo [username] não deve conter espaços")
    @Schema(example = "fulano_d_tal" , requiredMode = Schema.RequiredMode.REQUIRED, description = "username do candidato")
    private String username;

    @Email(message = "O campo [email] deve possuir um email válido.")
    @Schema(example = "fulanod@gmail.com" , requiredMode = Schema.RequiredMode.REQUIRED, description = "email do candidato")
    private String email;

    @Length(min = 10, max = 100, message = "A senha deve conter no mínimo 10 caracteres e no máximo 100")
    @Schema(example = "fulano@123" , minLength = 10 , maxLength = 100 , requiredMode = Schema.RequiredMode.REQUIRED, description = "senha do candidato")
    private String password;

    @Schema(example = "Desenvolvedor Java" , requiredMode = Schema.RequiredMode.REQUIRED, description = "breve descrição candidato")
    private String description;

    private String curriculum;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
