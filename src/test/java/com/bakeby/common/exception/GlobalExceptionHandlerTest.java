package com.bakeby.common.exception;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

class GlobalExceptionHandlerTest {

  record CreateThingRequest(@NotBlank String name, @Positive int quantity) {}

  @RestController
  static class ThingController {

    @PostMapping("/things")
    CreateThingRequest create(@Valid @RequestBody CreateThingRequest request) {
      return request;
    }

    @GetMapping("/things/{id}")
    String get(@PathVariable @Positive Long id) {
      return switch (id.intValue()) {
        case 1 -> "found";
        case 2 -> throw new BusinessRuleException("Thing is not available at this store");
        case 3 -> throw new ConflictException("Thing already exists");
        case 4 -> throw new IllegalStateException("database password is hunter2");
        default -> throw new ResourceNotFoundException("Thing", id);
      };
    }
  }

  private MockMvc mvc;

  @BeforeEach
  void setUp() {
    mvc =
        MockMvcBuilders.standaloneSetup(new ThingController())
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();
  }

  @Test
  void validRequestPassesThrough() throws Exception {
    mvc.perform(
            post("/things")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Brownie\",\"quantity\":2}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("Brownie"));
  }

  @Test
  void invalidRequestBodyReturnsFieldErrors() throws Exception {
    mvc.perform(
            post("/things")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"\",\"quantity\":0}"))
        .andExpect(status().isBadRequest())
        .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
        .andExpect(jsonPath("$.errors.length()").value(2))
        .andExpect(jsonPath("$.errors[?(@.field == 'name')]").exists())
        .andExpect(jsonPath("$.errors[?(@.field == 'quantity')]").exists());
  }

  @Test
  void malformedJsonReturnsBadRequest() throws Exception {
    mvc.perform(post("/things").contentType(MediaType.APPLICATION_JSON).content("{not json"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));
  }

  @Test
  void invalidPathVariableReturnsValidationError() throws Exception {
    mvc.perform(get("/things/-5"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
        .andExpect(jsonPath("$.errors[0].field").value("id"));
  }

  @Test
  void notFoundIs404() throws Exception {
    mvc.perform(get("/things/99"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"))
        .andExpect(jsonPath("$.detail").value("Thing with id 99 was not found"));
  }

  @Test
  void businessRuleIs422() throws Exception {
    mvc.perform(get("/things/2"))
        .andExpect(status().isUnprocessableContent())
        .andExpect(jsonPath("$.code").value("BUSINESS_RULE_VIOLATION"));
  }

  @Test
  void conflictIs409() throws Exception {
    mvc.perform(get("/things/3"))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.code").value("CONFLICT"));
  }

  @Test
  void unexpectedErrorIs500WithoutLeakingDetails() throws Exception {
    mvc.perform(get("/things/4"))
        .andExpect(status().isInternalServerError())
        .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
        .andExpect(jsonPath("$.detail").value("Something went wrong. Please try again later."));
  }
}
