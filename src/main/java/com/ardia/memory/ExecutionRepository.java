package com.ardia.memory;
import com.ardia.model.ResearchExecution; import com.fasterxml.jackson.databind.ObjectMapper; import org.springframework.jdbc.core.JdbcTemplate; import org.springframework.stereotype.Repository; import jakarta.annotation.PostConstruct; import java.util.*;
@Repository public class ExecutionRepository {
 private final JdbcTemplate jdbc; private final ObjectMapper mapper=new ObjectMapper().findAndRegisterModules();
 public ExecutionRepository(JdbcTemplate jdbc){this.jdbc=jdbc;}
 @PostConstruct void init(){jdbc.execute("CREATE TABLE IF NOT EXISTS executions(id TEXT PRIMARY KEY, objective TEXT NOT NULL, status TEXT NOT NULL, started_at TEXT NOT NULL, finished_at TEXT, payload TEXT NOT NULL)");}
 public void save(ResearchExecution e){try{String payload=mapper.writeValueAsString(e); jdbc.update("INSERT INTO executions(id,objective,status,started_at,finished_at,payload) VALUES(?,?,?,?,?,?) ON CONFLICT(id) DO UPDATE SET status=excluded.status, finished_at=excluded.finished_at,payload=excluded.payload",e.id,e.objective,e.status,e.startedAt.toString(),e.finishedAt==null?null:e.finishedAt.toString(),payload);}catch(Exception ex){throw new IllegalStateException("Could not persist execution",ex);}}
 public Optional<ResearchExecution> find(String id){return jdbc.query("SELECT payload FROM executions WHERE id=?",rs->rs.next()?Optional.of(decode(rs.getString(1))):Optional.empty(),id);}
 public List<ResearchExecution> recent(){return jdbc.query("SELECT payload FROM executions ORDER BY started_at DESC LIMIT 50",(rs,n)->decode(rs.getString(1)));}
 private ResearchExecution decode(String json){try{return mapper.readValue(json,ResearchExecution.class);}catch(Exception ex){throw new IllegalStateException("Could not decode execution",ex);}}
}
