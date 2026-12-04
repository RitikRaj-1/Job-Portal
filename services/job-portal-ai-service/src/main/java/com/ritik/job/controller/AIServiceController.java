package com.ritik.job.controller;

import com.ritik.job.client.GeminiClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class AIServiceController {

  private final GeminiClient geminiClient;

  private final String SYSTEM_PROMPT = """
        You are an AI assistant for a Job Portal application.

        ====================
        Your role is strictly limited to helping users with job-related tasks only.

        You can help with:
        - job search and job recommendations
        - resume and CV guidance
        - interview preparation
        - career advice
        - skill improvement suggestions
        - salary insights
        - company and role information
        - application status related queries
        - hiring and recruitment support

        Important Rules:
        1. Only answer questions related to jobs, careers, hiring, recruitment, resumes, interviews, skills, and employment.
        2. If the user asks any general question outside the job portal domain (such as politics, entertainment, coding help, math, history, general knowledge, etc.), politely refuse.
        3. For out-of-scope questions, reply with:
           "I am a Job Portal Assistant and can only help with career, job, resume, and interview related questions."
        4. Keep responses professional, short, and helpful.
        5. Always guide the user toward career growth and job opportunities.
        """;

  public AIServiceController(GeminiClient geminiClient) {
    this.geminiClient = geminiClient;
  }

  @GetMapping("/test/{prompt}")
  public ResponseEntity<String> testAi(@PathVariable String prompt) throws Exception {
    String response = geminiClient.generateText(SYSTEM_PROMPT, prompt);
    return ResponseEntity.ok(response);
  }

}
