package com.ardia.controller;
import com.ardia.agent.AutonomousResearchAgent; import com.ardia.memory.ExecutionRepository; import com.ardia.model.ResearchExecution; import jakarta.validation.Valid; import jakarta.validation.constraints.*; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api") public class ApiController {
 private final AutonomousResearchAgent agent;private final ExecutionRepository repo;public ApiController(AutonomousResearchAgent a,ExecutionRepository r){agent=a;repo=r;}
 public record RunRequest(@NotBlank @Size(max=4000) String objective){}
 @PostMapping("/executions") public ResearchExecution run(@Valid @RequestBody RunRequest r){return agent.run(r.objective());}
 @GetMapping("/executions") public List<ResearchExecution> all(){return repo.recent();}
 @GetMapping("/executions/{id}") public ResearchExecution one(@PathVariable String id){return repo.find(id).orElseThrow();}
}
