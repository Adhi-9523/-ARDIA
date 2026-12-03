package com.ardia.model;
import java.time.Instant; import java.util.*;
public class ResearchExecution {
 public String id, objective, status="RUNNING", report=""; public Instant startedAt=Instant.now(), finishedAt;
 public List<String> plan=new ArrayList<>(), completed=new ArrayList<>(), observations=new ArrayList<>(), errors=new ArrayList<>(), history=new ArrayList<>();
 public int replans = 0;
 public int toolCalls = 0;
 public int successfulSearchCalls = 0;
 public int calculatorCalls = 0;
 public boolean successful = false;
}
