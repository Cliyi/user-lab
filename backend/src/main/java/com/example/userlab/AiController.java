package com.example.userlab;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/ai")
public class AiController {
  private final LlmService llm;
  public AiController(LlmService llm) { this.llm = llm; }

  public static class AskRequest {
    @NotBlank
    @Size(max = 500)
    private String question;
    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
  }

  @PostMapping("/ask")
  @PreAuthorize("hasAuthority('ai:ask')")
  public LlmService.Answer ask(@Valid @RequestBody AskRequest request) {
    try {
      return llm.ask(request.getQuestion());
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "问答服务暂不可用");
    } catch (Exception e) {
      throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "问答服务暂不可用");
    }
  }
}
