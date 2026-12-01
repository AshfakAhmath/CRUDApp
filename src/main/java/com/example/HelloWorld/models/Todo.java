package com.example.HelloWorld.models;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Entity
@Data
public class Todo {
    @Id
    @GeneratedValue
    long id;
    @NotBlank
    @Schema(name = "title", example = "Completed Spring Boot")
    String title;
    @NotBlank
    String description;
    boolean complete;
}
