package com.ardia.controller;
import com.ardia.agent.AutonomousResearchAgent; import com.ardia.memory.ExecutionRepository; import com.ardia.model.ResearchExecution;
import jakarta.validation.constraints.Size; import org.springframework.stereotype.Controller; import org.springframework.ui.Model; import org.springframework.validation.annotation.Validated; import org.springframework.web.bind.annotation.*;
@Controller @Validated public class WebController {
 private final AutonomousResearchAgent agent; private final ExecutionRepository repo;
 public WebController(AutonomousResearchAgent a,ExecutionRepository r){agent=a;repo=r;}
 @GetMapping("/") public String home(Model m){m.addAttribute("recent",repo.recent());return "index";}
 @PostMapping("/run") public String run(@RequestParam @Size(min=1,max=4000) String objective){ResearchExecution e=agent.run(objective);return "redirect:/execution/"+e.id;}
 @GetMapping("/execution/{id}") public String execution(@PathVariable String id,Model m){ResearchExecution e=repo.find(id).orElseThrow();m.addAttribute("execution",e);return "execution";}
 @GetMapping("/history") public String history(Model m){m.addAttribute("recent",repo.recent());return "history";}
}
