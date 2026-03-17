package br.com.gabrielmartins.gestao_vagas.exceptions;

import lombok.Data;

@Data
public class ErrorMessageDTO {
    public ErrorMessageDTO(String message, String field) {
        this.message = message;
        this.field = field;
    }

    private String message;
    private String field;

}
